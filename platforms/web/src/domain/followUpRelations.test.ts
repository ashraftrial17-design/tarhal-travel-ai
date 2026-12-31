import { describe, expect, it } from "vitest";
import {
  clientForFollowUp,
  followUpsForClient,
  type ClientId,
  type ClientRecord,
  type FollowUpRecord,
  type TravelerId,
  type TravelerRecord,
} from "./followUpRelations";

const clientA: ClientRecord = {
  id: "client-a" as ClientId,
  fullName: "عميل أ",
  phoneNumber: "700000001",
};
const clientB: ClientRecord = {
  id: "traveler-a" as unknown as ClientId,
  fullName: "عميل ب",
};
const travelerA: TravelerRecord = {
  id: "traveler-a" as TravelerId,
  clientId: clientA.id,
  fullName: "مسافر أ",
  phoneNumber: "700000002",
};
const travelerB: TravelerRecord = {
  id: "traveler-b" as TravelerId,
  clientId: clientA.id,
  fullName: "مسافر ب",
};
const followUpA: FollowUpRecord = {
  id: "follow-up-a",
  travelerId: travelerA.id,
  description: "تأكيد الرحلة",
};
const followUpB: FollowUpRecord = {
  id: "follow-up-b",
  travelerId: travelerB.id,
  description: "متطلبات السفر",
};

describe("follow-up client relations", () => {
  it("resolves through Traveler.clientId, not colliding numeric/string IDs", () => {
    expect(clientForFollowUp(followUpA, [travelerA], [clientA, clientB])).toEqual(clientA);
  });

  it("collects follow-ups for every traveler linked to one client", () => {
    expect(followUpsForClient(clientA.id, [travelerA, travelerB], [followUpA, followUpB])).toEqual([
      followUpA,
      followUpB,
    ]);
  });

  it("does not invent a client for an unlinked traveler", () => {
    const unlinked: TravelerRecord = {
      id: "unlinked" as TravelerId,
      clientId: null,
      fullName: "مسافر مستقل",
    };
    const action: FollowUpRecord = {
      id: "follow-up-unlinked",
      travelerId: unlinked.id,
      description: "متابعة مستقلة",
    };
    expect(clientForFollowUp(action, [unlinked], [clientA, clientB])).toBeNull();
  });

  it("excludes follow-ups belonging to a different client", () => {
    expect(followUpsForClient(clientA.id, [travelerA, travelerB], [followUpA, followUpB])).toHaveLength(2);
    expect(followUpsForClient(clientB.id, [travelerA, travelerB], [followUpA, followUpB])).toHaveLength(0);
  });
});
