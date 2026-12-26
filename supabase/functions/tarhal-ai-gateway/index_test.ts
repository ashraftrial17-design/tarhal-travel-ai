import { createHandler, readBodyLimited, withTimeout } from "./index.ts";

const validBody = {
  task: "GENERAL_CHAT",
  prompt: "مرحبا",
  idempotencyKey: "request-123456",
  organizationId: "11111111-1111-4111-8111-111111111111",
  branchId: "22222222-2222-4222-8222-222222222222",
};

function makeHandler(
  overrides: Partial<Parameters<typeof createHandler>[0]> = {},
) {
  return createHandler({
    authenticate: async () => ({ id: "user-1" }),
    authorize: async () => true,
    execute: async () => Response.json({ result: "ok" }),
    allowedOrigins: new Set(["https://app.example.test"]),
    ...overrides,
  });
}

Deno.test("rejects requests without a user session", async () => {
  const handler = makeHandler({ authenticate: async () => null });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  if (response.status !== 401) {
    throw new Error(`Expected 401, received ${response.status}`);
  }
});

Deno.test("returns unavailable when the authentication dependency throws", async () => {
  let authorized = false;
  let executed = false;
  const handler = makeHandler({
    authenticate: async () => {
      throw new Error("private auth infrastructure detail");
    },
    authorize: async () => {
      authorized = true;
      return true;
    },
    execute: async () => {
      executed = true;
      return Response.json({ result: "should-not-run" });
    },
  });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  const body = await response.text();
  if (response.status !== 503) {
    throw new Error(`Expected 503, received ${response.status}`);
  }
  if (authorized || executed) {
    throw new Error(
      "Authorization and provider execution must not run after authentication failure",
    );
  }
  if (body.includes("private auth infrastructure detail")) {
    throw new Error("Authentication internals must not be exposed");
  }
  if (response.headers.get("cache-control") !== "no-store") {
    throw new Error("Expected no-store response header");
  }
});

Deno.test("rejects unknown body fields to prevent client-controlled routing", async () => {
  const handler = makeHandler();
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({
        ...validBody,
        providerId: "paid-provider",
        organizationId: "other-org",
      }),
    }),
  );
  if (response.status !== 400) {
    throw new Error(`Expected 400, received ${response.status}`);
  }
});

Deno.test("requires valid organization and branch context selectors", async () => {
  const handler = makeHandler();
  const invalidRequests = [
    { ...validBody, organizationId: "not-a-uuid" },
    { ...validBody, branchId: "not-a-uuid" },
    {
      task: validBody.task,
      prompt: validBody.prompt,
      idempotencyKey: validBody.idempotencyKey,
      organizationId: validBody.organizationId,
    },
  ];
  for (const invalid of invalidRequests) {
    const response = await handler(
      new Request("https://edge.test", {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify(invalid),
      }),
    );
    if (response.status !== 400) {
      throw new Error("Invalid organization/branch context must be rejected");
    }
  }
});

Deno.test("passes validated context selectors to server authorization", async () => {
  const captured: {
    value: { organizationId: string; branchId: string } | null;
  } = { value: null };
  const handler = makeHandler({
    authorize: async (_user, input) => {
      captured.value = {
        organizationId: input.organizationId,
        branchId: input.branchId,
      };
      return true;
    },
  });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  if (
    response.status !== 200 || !captured.value ||
    captured.value.organizationId !== validBody.organizationId ||
    captured.value.branchId !== validBody.branchId
  ) {
    throw new Error(
      "Authorization must receive validated organization and branch context",
    );
  }
});

Deno.test("rejects malformed idempotency keys", async () => {
  const handler = makeHandler();
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({ ...validBody, idempotencyKey: "x" }),
    }),
  );
  if (response.status !== 400) {
    throw new Error(`Expected 400, received ${response.status}`);
  }
});

Deno.test("fails closed when organization and branch authorization is not configured", async () => {
  let executed = false;
  const handler = makeHandler({
    authorize: async () => false,
    execute: async () => {
      executed = true;
      return Response.json({ result: "should-not-run" });
    },
  });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  if (response.status !== 503) {
    throw new Error(`Expected 503, received ${response.status}`);
  }
  if (executed) {
    throw new Error("Provider execution must not run before authorization");
  }
});

Deno.test("fails closed when authorization dependency throws", async () => {
  let executed = false;
  const handler = makeHandler({
    authorize: async () => {
      throw new Error("private authorization backend detail");
    },
    execute: async () => {
      executed = true;
      return Response.json({ result: "should-not-run" });
    },
  });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  const body = await response.text();
  if (response.status !== 503) {
    throw new Error(`Expected 503, received ${response.status}`);
  }
  if (executed) {
    throw new Error(
      "Provider execution must not run after authorization failure",
    );
  }
  if (body.includes("private authorization backend detail")) {
    throw new Error("Authorization internals must not be exposed");
  }
  if (response.headers.get("cache-control") !== "no-store") {
    throw new Error("Expected no-store response header");
  }
});

Deno.test("does not allow an unlisted browser origin", async () => {
  const handler = makeHandler();
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: {
        "content-type": "application/json",
        origin: "https://attacker.example",
      },
      body: JSON.stringify(validBody),
    }),
  );
  if (response.status !== 403) {
    throw new Error(`Expected 403, received ${response.status}`);
  }
});

Deno.test("allows only POST and OPTIONS methods", async () => {
  const handler = makeHandler();
  const response = await handler(
    new Request("https://edge.test", { method: "GET" }),
  );
  if (response.status !== 405) {
    throw new Error(`Expected 405, received ${response.status}`);
  }
});

Deno.test("requires JSON content type for POST requests", async () => {
  const handler = makeHandler();
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      body: JSON.stringify(validBody),
    }),
  );
  if (response.status !== 415) {
    throw new Error(`Expected 415, received ${response.status}`);
  }
});

Deno.test("rejects malformed UTF-8 request bodies", async () => {
  const handler = makeHandler();
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: new Uint8Array([0xff, 0xfe]),
    }),
  );
  if (response.status !== 400) {
    throw new Error(`Expected 400, received ${response.status}`);
  }
});

Deno.test("returns no-store headers and never invokes a provider in the default foundation", async () => {
  const handler = makeHandler({
    authorize: async () => true,
    execute: async () =>
      Response.json({ error: "NO_PROVIDER_ENABLED" }, { status: 503 }),
  });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  if (response.headers.get("cache-control") !== "no-store") {
    throw new Error("Expected no-store response header");
  }
  if (response.status !== 503) {
    throw new Error(`Expected 503, received ${response.status}`);
  }
});

Deno.test("rejects oversized declared request bodies before authentication", async () => {
  let authenticated = false;
  const handler = makeHandler({
    authenticate: async () => {
      authenticated = true;
      return { id: "user-1" };
    },
  });
  const declared = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: {
        "content-type": "application/json",
        "content-length": "40000",
      },
      body: "{}",
    }),
  );
  if (declared.status !== 413 || authenticated) {
    throw new Error(
      "Declared oversized body must be rejected before authentication",
    );
  }

  const streamed = await makeHandler()(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: "x".repeat(33 * 1024),
    }),
  );
  if (streamed.status !== 413) {
    throw new Error(`Expected streamed body 413, received ${streamed.status}`);
  }
});

Deno.test("rejects malformed content-length values", async () => {
  const response = await makeHandler()(
    new Request("https://edge.test", {
      method: "POST",
      headers: {
        "content-type": "application/json",
        "content-length": "NaN",
      },
      body: "{}",
    }),
  );
  if (response.status !== 400) {
    throw new Error("Malformed content-length must be rejected");
  }
});

Deno.test("fails closed when authorization exceeds its time budget", async () => {
  const handler = makeHandler({
    authorize: () => new Promise<boolean>(() => {}),
  });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  if (response.status !== 503) {
    throw new Error("Timed-out authorization must fail closed");
  }
});

Deno.test("rejects invalid JSON and oversized prompts before authorization", async () => {
  let authorized = false;
  const handler = makeHandler({
    authorize: async () => {
      authorized = true;
      return true;
    },
  });
  const invalidJson = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: "{",
    }),
  );
  if (invalidJson.status !== 400) {
    throw new Error(
      `Expected invalid JSON 400, received ${invalidJson.status}`,
    );
  }

  const oversizedPrompt = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({
        ...validBody,
        prompt: "x".repeat(12_001),
      }),
    }),
  );
  if (oversizedPrompt.status !== 400 || authorized) {
    throw new Error("Invalid input must be rejected before authorization");
  }
});

Deno.test("answers preflight only for an allowed origin", async () => {
  const handler = makeHandler();
  const response = await handler(
    new Request("https://edge.test", {
      method: "OPTIONS",
      headers: { origin: "https://app.example.test" },
    }),
  );
  if (response.status !== 204) {
    throw new Error(`Expected 204, received ${response.status}`);
  }
  if (
    response.headers.get("access-control-allow-origin") !==
      "https://app.example.test"
  ) {
    throw new Error("Expected exact allowed origin in preflight response");
  }
  if (response.headers.get("cache-control") !== "no-store") {
    throw new Error("Preflight response must not be cached");
  }
});

Deno.test("maps provider dependency exceptions to safe no-store responses", async () => {
  const handler = makeHandler({
    execute: async () => {
      throw new Error("private provider credential or prompt detail");
    },
  });
  const response = await handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
    }),
  );
  const body = await response.text();
  if (response.status !== 503) {
    throw new Error(`Expected 503, received ${response.status}`);
  }
  if (body.includes("private provider credential or prompt detail")) {
    throw new Error("Provider internals must not be exposed");
  }
  if (
    response.headers.get("cache-control") !== "no-store" ||
    response.headers.get("x-content-type-options") !== "nosniff"
  ) {
    throw new Error("Provider error response is missing security headers");
  }
});

Deno.test("withTimeout aborts the underlying cancellable operation at its deadline", async () => {
  let observedAbort = false;
  let operationSettled = false;
  try {
    await withTimeout(
      (signal) =>
        new Promise<void>((_resolve, reject) => {
          signal.addEventListener(
            "abort",
            () => {
              observedAbort = true;
              operationSettled = true;
              reject(signal.reason);
            },
            { once: true },
          );
        }),
      5,
    );
    throw new Error("Expected the operation to time out");
  } catch (error) {
    if (!(error instanceof Error) || error.name !== "GatewayTimeoutError") {
      throw error;
    }
  }
  if (!observedAbort || !operationSettled) {
    throw new Error("Timeout must abort and settle the cancellable operation");
  }
});

Deno.test("request cancellation propagates to the active execution dependency", async () => {
  const controller = new AbortController();
  let observedAbort = false;
  let markExecutionStarted!: () => void;
  const executionStarted = new Promise<void>((resolve) => {
    markExecutionStarted = resolve;
  });
  const handler = makeHandler({
    execute: (_user, _input, signal) =>
      new Promise<Response>((_resolve, reject) => {
        markExecutionStarted();
        signal.addEventListener(
          "abort",
          () => {
            observedAbort = true;
            reject(new Error("cancelled"));
          },
          { once: true },
        );
      }),
  });
  const responsePromise = handler(
    new Request("https://edge.test", {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(validBody),
      signal: controller.signal,
    }),
  );
  await executionStarted;
  controller.abort();
  const response = await responsePromise;
  if (!observedAbort || response.status !== 503) {
    throw new Error("Client abort must propagate to execution and fail safely");
  }
});

Deno.test("body reader is cancelled when its AbortSignal fires", async () => {
  const controller = new AbortController();
  let cancelled = false;
  let markPullStarted!: () => void;
  const pullStarted = new Promise<void>((resolve) => {
    markPullStarted = resolve;
  });
  const stream = new ReadableStream<Uint8Array>({
    pull() {
      markPullStarted();
    },
    cancel() {
      cancelled = true;
    },
  });
  // readBodyLimited only consumes request.body; use the source stream directly
  // so this test observes the exact reader cancellation callback.
  const request = { body: stream } as Request;
  const read = readBodyLimited(request, 32 * 1024, controller.signal);
  await pullStarted;
  controller.abort();
  const result = await read;
  if (!cancelled || result.kind !== "invalid") {
    throw new Error("Abort must cancel the request body stream");
  }
});
