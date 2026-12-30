import { describe, expect, it } from "vitest";
import { assertOfferAssignable, linkRequestToBooking, type ServiceOffer, type ServiceRequest } from "./serviceRequests";

const publishedOffer: ServiceOffer = {
  id: "offer-1",
  organizationId: "org-1",
  branchId: "branch-1",
  status: "published",
  version: 3,
};
const request: ServiceRequest = {
  id: "request-1",
  organizationId: "org-1",
  branchId: "branch-1",
  serviceOfferId: "offer-1",
  serviceOfferVersion: 3,
  bookingId: null,
  status: "requested",
};

describe("service request lifecycle", () => {
  it("allows assignment only from a published offer", () => {
    expect(() => assertOfferAssignable(publishedOffer)).not.toThrow();
    expect(() => assertOfferAssignable({ ...publishedOffer, status: "draft" })).toThrow();
    expect(() => assertOfferAssignable({ ...publishedOffer, status: "paused" })).toThrow();
  });

  it("links the existing canonical request without changing its ID", () => {
    const linked = linkRequestToBooking(request, "booking-7");
    expect(linked.id).toBe(request.id);
    expect(linked.bookingId).toBe("booking-7");
    expect(linked.serviceOfferVersion).toBe(3);
  });

  it("rejects blank booking IDs and conflicting second bookings", () => {
    expect(() => linkRequestToBooking(request, "  ")).toThrow();
    expect(() => linkRequestToBooking({ ...request, bookingId: "booking-1" }, "booking-2")).toThrow();
  });
});
