type AiTask =
  | "GENERAL_CHAT"
  | "DATA_ANALYSIS"
  | "MARKETING_COPY"
  | "DOCUMENT_SUMMARY";

type GatewayInput = {
  task: AiTask;
  prompt: string;
  idempotencyKey: string;
  organizationId: string;
  branchId: string;
  conversationId?: string;
};

type AuthenticatedUser = { id: string };

type Dependencies = {
  authenticate: (
    request: Request,
    signal: AbortSignal,
  ) => Promise<AuthenticatedUser | null>;
  authorize: (
    user: AuthenticatedUser,
    input: GatewayInput,
    signal: AbortSignal,
  ) => Promise<boolean>;
  execute: (
    user: AuthenticatedUser,
    input: GatewayInput,
    signal: AbortSignal,
  ) => Promise<Response>;
  allowedOrigins: Set<string>;
};

const TASKS = new Set<AiTask>([
  "GENERAL_CHAT",
  "DATA_ANALYSIS",
  "MARKETING_COPY",
  "DOCUMENT_SUMMARY",
]);
const MAX_BODY_BYTES = 32 * 1024;
const MAX_PROMPT_CHARS = 12_000;
const IDEMPOTENCY_PATTERN = /^[A-Za-z0-9._:-]{8,128}$/;
const UUID_PATTERN =
  /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;
const AUTH_TIMEOUT_MS = 6_000;
const AUTHORIZATION_TIMEOUT_MS = 5_000;
const EXECUTION_TIMEOUT_MS = 20_000;
const BODY_READ_TIMEOUT_MS = 10_000;

function json(
  body: Record<string, unknown>,
  status: number,
  origin?: string,
): Response {
  const headers = new Headers({
    "content-type": "application/json; charset=utf-8",
    "cache-control": "no-store",
    "x-content-type-options": "nosniff",
    "vary": "Origin",
  });
  if (origin) {
    headers.set("access-control-allow-origin", origin);
    headers.set(
      "access-control-allow-headers",
      "authorization, apikey, content-type, x-client-info",
    );
    headers.set("access-control-allow-methods", "POST, OPTIONS");
    headers.set("access-control-max-age", "600");
  }
  return new Response(status === 204 ? null : JSON.stringify(body), {
    status,
    headers,
  });
}

function secureResponse(response: Response, origin?: string): Response {
  const headers = new Headers(response.headers);
  headers.set("cache-control", "no-store");
  headers.set("x-content-type-options", "nosniff");
  headers.set("vary", "Origin");
  if (origin) {
    headers.set("access-control-allow-origin", origin);
    headers.set(
      "access-control-allow-headers",
      "authorization, apikey, content-type, x-client-info",
    );
    headers.set("access-control-allow-methods", "POST, OPTIONS");
  }
  return new Response(response.body, {
    status: response.status,
    statusText: response.statusText,
    headers,
  });
}

class GatewayTimeoutError extends Error {
  constructor() {
    super("Gateway operation timed out");
    this.name = "GatewayTimeoutError";
  }
}

class GatewayAbortError extends Error {
  constructor() {
    super("Gateway operation was aborted");
    this.name = "GatewayAbortError";
  }
}

/**
 * Cooperative cancellation: the dependency MUST pass this signal to every
 * cancellable operation (especially fetch/body reads). A timeout cannot
 * forcibly stop code that ignores AbortSignal.
 */
export async function withTimeout<T>(
  operation: (signal: AbortSignal) => Promise<T>,
  timeoutMs: number,
  parentSignal?: AbortSignal,
): Promise<T> {
  const controller = new AbortController();
  return await new Promise<T>((resolve, reject) => {
    let settled = false;
    let timer: ReturnType<typeof setTimeout> | undefined;

    const cleanup = () => {
      if (timer !== undefined) clearTimeout(timer);
      parentSignal?.removeEventListener("abort", onParentAbort);
    };
    const finish = (callback: () => void) => {
      if (settled) return;
      settled = true;
      cleanup();
      callback();
    };
    const onParentAbort = () => {
      controller.abort(parentSignal?.reason);
      finish(() => reject(new GatewayAbortError()));
    };

    if (parentSignal?.aborted) {
      onParentAbort();
      return;
    }
    parentSignal?.addEventListener("abort", onParentAbort, { once: true });
    timer = setTimeout(() => {
      controller.abort(new GatewayTimeoutError());
      finish(() => reject(new GatewayTimeoutError()));
    }, timeoutMs);

    // Attach both handlers immediately so a late rejection after timeout is
    // observed and cannot become an unhandled rejection.
    Promise.resolve()
      .then(() => operation(controller.signal))
      .then(
        (value) => finish(() => resolve(value)),
        (error) => finish(() => reject(error)),
      );
  });
}

export async function readBodyLimited(
  request: Request,
  maxBytes: number,
  signal?: AbortSignal,
): Promise<
  { kind: "ok"; text: string } | { kind: "too_large" } | { kind: "invalid" }
> {
  const reader = request.body?.getReader();
  if (!reader) return { kind: "ok", text: "" };
  const cancelReader = () => {
    // Do not await cancellation from the abort event; it must unblock read().
    void reader.cancel(signal?.reason).catch(() => {});
  };
  if (signal?.aborted) {
    cancelReader();
    return { kind: "invalid" };
  }
  signal?.addEventListener("abort", cancelReader, { once: true });
  const chunks: Uint8Array[] = [];
  let total = 0;
  try {
    while (true) {
      if (signal?.aborted) return { kind: "invalid" };
      const { done, value } = await reader.read();
      if (signal?.aborted) return { kind: "invalid" };
      if (done) break;
      total += value.byteLength;
      if (total > maxBytes) {
        await reader.cancel();
        return { kind: "too_large" };
      }
      chunks.push(value);
    }
  } catch {
    return { kind: "invalid" };
  } finally {
    signal?.removeEventListener("abort", cancelReader);
  }
  const bytes = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    bytes.set(chunk, offset);
    offset += chunk.byteLength;
  }
  try {
    return {
      kind: "ok",
      text: new TextDecoder("utf-8", { fatal: true }).decode(bytes),
    };
  } catch {
    return { kind: "invalid" };
  }
}

function parseInput(value: unknown): GatewayInput | null {
  if (!value || typeof value !== "object" || Array.isArray(value)) return null;
  const body = value as Record<string, unknown>;
  const allowedKeys = new Set([
    "task",
    "prompt",
    "idempotencyKey",
    "organizationId",
    "branchId",
    "conversationId",
  ]);
  if (Object.keys(body).some((key) => !allowedKeys.has(key))) return null;
  if (typeof body.task !== "string" || !TASKS.has(body.task as AiTask)) {
    return null;
  }
  if (
    typeof body.prompt !== "string" || body.prompt.trim().length === 0 ||
    body.prompt.length > MAX_PROMPT_CHARS
  ) {
    return null;
  }
  if (
    typeof body.idempotencyKey !== "string" ||
    !IDEMPOTENCY_PATTERN.test(body.idempotencyKey)
  ) {
    return null;
  }
  if (
    typeof body.organizationId !== "string" ||
    !UUID_PATTERN.test(body.organizationId) ||
    typeof body.branchId !== "string" || !UUID_PATTERN.test(body.branchId)
  ) {
    return null;
  }
  if (
    body.conversationId !== undefined &&
    (typeof body.conversationId !== "string" ||
      body.conversationId.length > 128)
  ) {
    return null;
  }

  return {
    task: body.task as AiTask,
    prompt: body.prompt,
    idempotencyKey: body.idempotencyKey,
    organizationId: body.organizationId,
    branchId: body.branchId,
    ...(typeof body.conversationId === "string"
      ? { conversationId: body.conversationId }
      : {}),
  };
}

export function createHandler(deps: Dependencies) {
  return async (request: Request): Promise<Response> => {
    const origin = request.headers.get("origin") ?? undefined;
    if (origin && !deps.allowedOrigins.has(origin)) {
      return json({ error: "ORIGIN_NOT_ALLOWED" }, 403);
    }

    if (request.method === "OPTIONS") {
      return origin
        ? json({ ok: true }, 204, origin)
        : json({ error: "ORIGIN_REQUIRED" }, 400);
    }
    if (request.method !== "POST") {
      return json({ error: "METHOD_NOT_ALLOWED" }, 405, origin);
    }
    const contentType = request.headers.get("content-type") ?? "";
    const mediaType = contentType.split(";", 1)[0].trim().toLowerCase();
    if (mediaType !== "application/json") {
      return json({ error: "UNSUPPORTED_MEDIA_TYPE" }, 415, origin);
    }

    // Reject malformed or oversized declared lengths before making an auth request.
    const rawLength = request.headers.get("content-length");
    if (rawLength !== null) {
      if (!/^\d+$/.test(rawLength)) {
        return json({ error: "INVALID_CONTENT_LENGTH" }, 400, origin);
      }
      const declaredLength = Number(rawLength);
      if (
        !Number.isSafeInteger(declaredLength) || declaredLength > MAX_BODY_BYTES
      ) {
        return json({ error: "PAYLOAD_TOO_LARGE" }, 413, origin);
      }
    }

    let user: AuthenticatedUser | null;
    try {
      user = await withTimeout(
        (signal) => deps.authenticate(request, signal),
        AUTH_TIMEOUT_MS,
        request.signal,
      );
    } catch {
      return json({ error: "AUTH_SERVICE_UNAVAILABLE" }, 503, origin);
    }
    if (!user) return json({ error: "UNAUTHORIZED" }, 401, origin);

    let bodyRead: Awaited<ReturnType<typeof readBodyLimited>>;
    try {
      bodyRead = await withTimeout(
        (signal) => readBodyLimited(request, MAX_BODY_BYTES, signal),
        BODY_READ_TIMEOUT_MS,
        request.signal,
      );
    } catch {
      return json({ error: "REQUEST_BODY_TIMEOUT" }, 408, origin);
    }
    if (bodyRead.kind === "too_large") {
      return json({ error: "PAYLOAD_TOO_LARGE" }, 413, origin);
    }
    if (bodyRead.kind === "invalid") {
      return json({ error: "INVALID_BODY" }, 400, origin);
    }

    let parsed: unknown;
    try {
      parsed = JSON.parse(bodyRead.text);
    } catch {
      return json({ error: "INVALID_JSON" }, 400, origin);
    }
    const input = parseInput(parsed);
    if (!input) return json({ error: "INVALID_REQUEST" }, 400, origin);

    // IDs select a context only; the trusted authorization dependency must verify membership and branch scope.
    // Authorization failures must deny execution, including dependency errors.
    // Never let an authorization backend exception become an implicit allow.
    try {
      if (
        !await withTimeout(
          (signal) => deps.authorize(user, input, signal),
          AUTHORIZATION_TIMEOUT_MS,
          request.signal,
        )
      ) {
        return json({ error: "GATEWAY_POLICY_NOT_CONFIGURED" }, 503, origin);
      }
    } catch {
      return json({ error: "GATEWAY_POLICY_NOT_CONFIGURED" }, 503, origin);
    }

    try {
      return secureResponse(
        await withTimeout(
          (signal) => deps.execute(user, input, signal),
          EXECUTION_TIMEOUT_MS,
          request.signal,
        ),
        origin,
      );
    } catch {
      // Do not leak provider errors, prompt contents, tokens, or stack traces.
      return json({ error: "GATEWAY_TEMPORARILY_UNAVAILABLE" }, 503, origin);
    }
  };
}

async function authenticateWithSupabase(
  request: Request,
  signal: AbortSignal,
): Promise<AuthenticatedUser | null> {
  const authorization = request.headers.get("authorization");
  const match = authorization?.match(/^Bearer\s+(.+)$/i);
  if (!match) return null;

  const supabaseUrl = Deno.env.get("SUPABASE_URL");
  const publishableKeys = Deno.env.get("SUPABASE_PUBLISHABLE_KEYS");
  const legacyAnonKey = Deno.env.get("SUPABASE_ANON_KEY");
  let publishableKey = legacyAnonKey;

  if (publishableKeys) {
    try {
      const keys = JSON.parse(publishableKeys) as Record<string, string>;
      publishableKey = keys.default;
    } catch {
      throw new Error("Authentication key configuration is invalid");
    }
  }
  if (!supabaseUrl || !publishableKey) {
    throw new Error("Authentication service is not configured");
  }

  const response = await fetch(new URL("/auth/v1/user", supabaseUrl), {
    method: "GET",
    headers: {
      apikey: publishableKey,
      authorization: `Bearer ${match[1]}`,
    },
    signal,
  });
  if (response.status === 401 || response.status === 403) return null;
  if (!response.ok) {
    throw new Error("Authentication service returned an unavailable response");
  }
  const user = await response.json() as { id?: unknown };
  return typeof user.id === "string" ? { id: user.id } : null;
}

const allowedOrigins = new Set(
  (Deno.env.get("TARHAL_AI_ALLOWED_ORIGINS") ?? "")
    .split(",")
    .map((value) => value.trim())
    .filter(Boolean),
);

if (import.meta.main) {
  Deno.serve(createHandler({
    authenticate: authenticateWithSupabase,
    // Organization/branch role resolution is intentionally deny-by-default.
    // It will be connected after the approved membership schema is available.
    authorize: async () => false,
    // No provider adapter is enabled in this foundation. This prevents
    // accidental external processing or unexpected paid usage.
    execute: async () =>
      new Response(
        JSON.stringify({ error: "NO_PROVIDER_ENABLED" }),
        {
          status: 503,
          headers: {
            "content-type": "application/json",
            "cache-control": "no-store",
          },
        },
      ),
    allowedOrigins,
  }));
}
