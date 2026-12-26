import {
  canTransitionIdempotencyState,
  createIdempotencyMaterial,
  evaluateExternalProviderEligibility,
} from "./policy.ts";

const secret = "test-only-secret-with-at-least-32-characters";

Deno.test("idempotency key hash is stable and request fingerprint binds the payload", async () => {
  const scope = {
    organizationId: "org-1",
    authenticatedUserId: "user-1",
    operation: "GENERAL_CHAT",
  };
  const request = {
    task: "GENERAL_CHAT",
    prompt: "Hello",
    idempotencyKey: "request-123456",
  };
  const first = await createIdempotencyMaterial(scope, request, secret);
  const same = await createIdempotencyMaterial(scope, request, secret);
  const changed = await createIdempotencyMaterial(
    scope,
    { ...request, prompt: "Different prompt" },
    secret,
  );

  if (first.keyHash !== same.keyHash) {
    throw new Error("Same idempotency key must produce the same keyed hash");
  }
  if (first.requestFingerprint !== same.requestFingerprint) {
    throw new Error("Same canonical request must produce the same fingerprint");
  }
  if (first.requestFingerprint === changed.requestFingerprint) {
    throw new Error("Changed request must produce a different fingerprint");
  }
  if (first.keyHash === first.requestFingerprint) {
    throw new Error(
      "Key hash and request fingerprint must be domain-separated",
    );
  }
});

Deno.test("idempotency material rejects invalid keys, missing scope and weak secrets", async () => {
  const scope = {
    organizationId: "org-1",
    authenticatedUserId: "user-1",
    operation: "GENERAL_CHAT",
  };
  const request = {
    task: "GENERAL_CHAT",
    prompt: "Hello",
    idempotencyKey: "request-123456",
  };
  const invalidKey = createIdempotencyMaterial(
    scope,
    { ...request, idempotencyKey: "bad" },
    secret,
  );
  const invalidScope = createIdempotencyMaterial(
    { ...scope, organizationId: " " },
    request,
    secret,
  );
  const weakSecret = createIdempotencyMaterial(scope, request, "short");

  for (const promise of [invalidKey, invalidScope, weakSecret]) {
    let rejected = false;
    try {
      await promise;
    } catch {
      rejected = true;
    }
    if (!rejected) {
      throw new Error("Invalid idempotency input must be rejected");
    }
  }
});

Deno.test("idempotency state machine rejects unsafe and terminal transitions", () => {
  const cases: Array<[string, string, boolean]> = [
    ["RESERVED", "IN_PROGRESS", true],
    ["RESERVED", "COMPLETED", false],
    ["IN_PROGRESS", "COMPLETED", true],
    ["COMPLETED", "RESERVED", false],
    ["FINAL_FAILURE", "IN_PROGRESS", false],
    ["RETRYABLE_FAILURE", "RESERVED", false],
  ];
  for (const [from, to, expected] of cases) {
    const actual = canTransitionIdempotencyState(
      from as Parameters<typeof canTransitionIdempotencyState>[0],
      to as Parameters<typeof canTransitionIdempotencyState>[1],
    );
    if (actual !== expected) {
      throw new Error(`Unexpected transition result: ${from} -> ${to}`);
    }
  }
});

Deno.test("retry after failure requires explicit reconciliation of the prior provider outcome", () => {
  if (
    !canTransitionIdempotencyState("RETRYABLE_FAILURE", "RESERVED", {
      previousProviderOutcomeReconciled: true,
    })
  ) {
    throw new Error("Reconciled retry should be permitted");
  }
  if (
    canTransitionIdempotencyState("RETRYABLE_FAILURE", "RESERVED", {
      previousProviderOutcomeReconciled: false,
    })
  ) {
    throw new Error("Unreconciled provider outcome must not be retried");
  }
});

Deno.test("external provider policy denies sensitive and unclassified content", () => {
  for (const assessment of ["SENSITIVE", "UNKNOWN"] as const) {
    const decision = evaluateExternalProviderEligibility(assessment);
    if (decision.allowed) {
      throw new Error(`${assessment} data must not reach an external provider`);
    }
  }
});

Deno.test("external provider policy allows only trusted public or redacted assessments", () => {
  for (const assessment of ["PUBLIC_VERIFIED", "REDACTED_VERIFIED"] as const) {
    const decision = evaluateExternalProviderEligibility(assessment);
    if (!decision.allowed) {
      throw new Error(`${assessment} data should pass the policy gate`);
    }
  }
});
