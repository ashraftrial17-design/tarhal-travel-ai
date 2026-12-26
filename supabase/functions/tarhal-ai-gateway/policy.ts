export type IdempotencyState =
  | "RESERVED"
  | "IN_PROGRESS"
  | "COMPLETED"
  | "RETRYABLE_FAILURE"
  | "FINAL_FAILURE";

export type IdempotencyRequest = {
  task: string;
  prompt: string;
  idempotencyKey: string;
  conversationId?: string;
};

export type IdempotencyScope = {
  organizationId: string;
  authenticatedUserId: string;
  operation: string;
};

export type IdempotencyMaterial = {
  keyHash: string;
  requestFingerprint: string;
};

const KEY_PATTERN = /^[A-Za-z0-9._:-]{8,128}$/;
const HEX = Array.from("0123456789abcdef");

function toHex(bytes: Uint8Array): string {
  let result = "";
  for (const byte of bytes) {
    result += HEX[byte >> 4] + HEX[byte & 0x0f];
  }
  return result;
}

async function hmacSha256(secret: string, message: string): Promise<string> {
  if (secret.length < 32) {
    throw new Error(
      "Idempotency HMAC secret must contain at least 32 characters",
    );
  }
  const key = await crypto.subtle.importKey(
    "raw",
    new TextEncoder().encode(secret),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"],
  );
  const signature = await crypto.subtle.sign(
    "HMAC",
    key,
    new TextEncoder().encode(message),
  );
  return toHex(new Uint8Array(signature));
}

/**
 * Produces domain-separated, keyed digests. The caller persists only these
 * digests plus the separately scoped identity; never persist the raw key/prompt.
 * The datastore must enforce uniqueness on org + user + operation + keyHash.
 */
export async function createIdempotencyMaterial(
  scope: IdempotencyScope,
  request: IdempotencyRequest,
  secret: string,
): Promise<IdempotencyMaterial> {
  if (
    !scope.organizationId.trim() || !scope.authenticatedUserId.trim() ||
    !scope.operation.trim()
  ) {
    throw new Error("Idempotency scope is incomplete");
  }
  if (!KEY_PATTERN.test(request.idempotencyKey)) {
    throw new Error("Idempotency key is invalid");
  }
  if (!request.task.trim() || !request.prompt.trim()) {
    throw new Error("Idempotency request is incomplete");
  }

  const canonicalRequest = JSON.stringify({
    version: 1,
    task: request.task,
    prompt: request.prompt.normalize("NFC"),
    conversationId: request.conversationId?.normalize("NFC") ?? null,
  });

  const [keyHash, requestFingerprint] = await Promise.all([
    hmacSha256(secret, `tarhal-idempotency-key:v1:${request.idempotencyKey}`),
    hmacSha256(secret, `tarhal-request-fingerprint:v1:${canonicalRequest}`),
  ]);

  return { keyHash, requestFingerprint };
}

export function canTransitionIdempotencyState(
  from: IdempotencyState,
  to: IdempotencyState,
  options: { previousProviderOutcomeReconciled?: boolean } = {},
): boolean {
  switch (from) {
    case "RESERVED":
      return to === "IN_PROGRESS" || to === "RETRYABLE_FAILURE" ||
        to === "FINAL_FAILURE";
    case "IN_PROGRESS":
      return to === "COMPLETED" || to === "RETRYABLE_FAILURE" ||
        to === "FINAL_FAILURE";
    case "RETRYABLE_FAILURE":
      return to === "RESERVED" &&
        options.previousProviderOutcomeReconciled === true;
    case "COMPLETED":
    case "FINAL_FAILURE":
      return false;
  }
}

export type ServerDataAssessment =
  | "PUBLIC_VERIFIED"
  | "REDACTED_VERIFIED"
  | "SENSITIVE"
  | "UNKNOWN";

export type ExternalProviderDecision =
  | { allowed: true; reason: "VERIFIED_PUBLIC_OR_REDACTED" }
  | {
    allowed: false;
    reason: "SENSITIVE_DATA" | "UNVERIFIED_DATA_CLASSIFICATION";
  };

/**
 * This is a policy gate, not a content classifier. Only a trusted server-side
 * assessment may pass PUBLIC_VERIFIED/REDACTED_VERIFIED. Never map client
 * request fields or client flags into this type.
 */
export function evaluateExternalProviderEligibility(
  assessment: ServerDataAssessment,
): ExternalProviderDecision {
  if (assessment === "PUBLIC_VERIFIED" || assessment === "REDACTED_VERIFIED") {
    return { allowed: true, reason: "VERIFIED_PUBLIC_OR_REDACTED" };
  }
  if (assessment === "SENSITIVE") {
    return { allowed: false, reason: "SENSITIVE_DATA" };
  }
  return { allowed: false, reason: "UNVERIFIED_DATA_CLASSIFICATION" };
}
