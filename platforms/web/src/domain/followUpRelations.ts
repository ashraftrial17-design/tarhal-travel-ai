/**
 * Entity-specific ID types prevent accidental comparisons across tables.
 * IDs are opaque strings (for example, backend UUIDs); relationships must use
 * the explicit Traveler.clientId foreign-key field.
 */
export type ClientId = string & { readonly __entity: "ClientId" };
export type TravelerId = string & { readonly __entity: "TravelerId" };

export interface ClientRecord {
  id: ClientId;
  fullName: string;
  phoneNumber?: string | null;
  whatsappNumber?: string | null;
}

export interface TravelerRecord {
  id: TravelerId;
  clientId: ClientId | null;
  fullName: string;
  phoneNumber?: string | null;
}

export interface FollowUpRecord {
  id: string;
  travelerId: TravelerId;
  description: string;
}

export function clientForFollowUp(
  action: FollowUpRecord,
  travelers: readonly TravelerRecord[],
  clients: readonly ClientRecord[],
): ClientRecord | null {
  const traveler = travelers.find((candidate) => candidate.id === action.travelerId);
  if (!traveler?.clientId) return null;
  return clients.find((client) => client.id === traveler.clientId) ?? null;
}

export function followUpsForClient(
  clientId: ClientId,
  travelers: readonly TravelerRecord[],
  followUps: readonly FollowUpRecord[],
): FollowUpRecord[] {
  const travelerIds = new Set(
    travelers
      .filter((traveler) => traveler.clientId === clientId)
      .map((traveler) => traveler.id),
  );
  return followUps.filter((followUp) => travelerIds.has(followUp.travelerId));
}
