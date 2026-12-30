package com.tirhal.ai.data.local.relations

import com.tirhal.ai.data.local.entity.ClientEntity
import com.tirhal.ai.data.local.entity.FollowUpActionEntity
import com.tirhal.ai.data.local.entity.TravelerEntity

/**
 * Resolves follow-up ownership through the Traveler -> Client relationship.
 * IDs from different entity tables must never be compared directly.
 */
fun clientForFollowUp(
    action: FollowUpActionEntity,
    travelers: List<TravelerEntity>,
    clients: List<ClientEntity>
): ClientEntity? {
    val traveler = travelers.firstOrNull { it.id == action.travelerId } ?: return null
    val clientId = traveler.clientId ?: return null
    return clients.firstOrNull { it.id == clientId }
}

/**
 * Returns the follow-ups for all travelers explicitly linked to a client.
 */
fun followUpsForClient(
    clientId: Long,
    travelers: List<TravelerEntity>,
    followUps: List<FollowUpActionEntity>
): List<FollowUpActionEntity> {
    val travelerIds = travelers.asSequence()
        .filter { it.clientId == clientId }
        .map { it.id }
        .toSet()
    return followUps.filter { it.travelerId in travelerIds }
}
