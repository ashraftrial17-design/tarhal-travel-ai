export type ServiceOfferStatus = "draft" | "published" | "paused" | "archived";

export interface ServiceOffer {
  id: string;
  organizationId: string;
  branchId: string | null;
  status: ServiceOfferStatus;
  version: number;
}

export interface ServiceRequest {
  id: string;
  organizationId: string;
  branchId: string;
  serviceOfferId: string;
  serviceOfferVersion: number;
  bookingId: string | null;
  status: "requested" | "in_progress" | "completed" | "cancelled";
}

/**
 * Only an organization-published offer can receive a customer request.
 * This is a domain guard; the server must enforce the same rule.
 */
export function assertOfferAssignable(offer: ServiceOffer): void {
  if (offer.status !== "published") {
    throw new Error("لا يمكن طلب خدمة غير منشورة أو موقوفة");
  }
}

/**
 * Attach an existing canonical request to a booking without changing its ID.
 * Never create a second request merely because a booking is linked later.
 */
export function linkRequestToBooking(
  request: ServiceRequest,
  bookingId: string,
): ServiceRequest {
  if (!bookingId.trim()) throw new Error("معرّف الحجز مطلوب");
  if (request.bookingId && request.bookingId !== bookingId) {
    throw new Error("طلب الخدمة مرتبط بحجز آخر");
  }
  return { ...request, bookingId };
}
