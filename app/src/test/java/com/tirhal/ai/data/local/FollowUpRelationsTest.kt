package com.tirhal.ai.data.local

import com.tirhal.ai.data.local.entity.ClientEntity
import com.tirhal.ai.data.local.entity.FollowUpActionEntity
import com.tirhal.ai.data.local.entity.TravelerEntity
import com.tirhal.ai.data.local.relations.clientForFollowUp
import com.tirhal.ai.data.local.relations.followUpsForClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FollowUpRelationsTest {
    private fun action(id: Long, travelerId: Long) = FollowUpActionEntity(
        id = id,
        travelerId = travelerId,
        actionType = "PostTrip",
        description = "متابعة",
        status = "Pending",
        dueDate = "2026-12-29"
    )

    @Test
    fun clientLookupUsesTravelerRelationshipNotMatchingNumericIds() {
        val clientWithSameNumericId = ClientEntity(id = 7, fullName = "عميل أ", phoneNumber = "700")
        val actualOwner = ClientEntity(id = 20, fullName = "عميل ب", phoneNumber = "800")
        val traveler = TravelerEntity(id = 7, clientId = 20, fullName = "مسافر ب")
        val result = clientForFollowUp(action(1, travelerId = 7), listOf(traveler), listOf(clientWithSameNumericId, actualOwner))

        assertEquals(actualOwner.id, result?.id)
    }

    @Test
    fun clientProfileIncludesFollowUpsOfAllLinkedTravelersOnly() {
        val travelers = listOf(
            TravelerEntity(id = 101, clientId = 10, fullName = "مسافر 1"),
            TravelerEntity(id = 102, clientId = 10, fullName = "مسافر 2"),
            TravelerEntity(id = 103, clientId = 11, fullName = "مسافر 3")
        )
        val followUps = listOf(
            action(1, travelerId = 101),
            action(2, travelerId = 102),
            action(3, travelerId = 103)
        )

        val result = followUpsForClient(10, travelers, followUps)

        assertEquals(listOf(1L, 2L), result.map { it.id })
    }

    @Test
    fun followUpWithoutLinkedClientDoesNotInventClient() {
        val traveler = TravelerEntity(id = 50, clientId = null, fullName = "مسافر مستقل")

        assertNull(clientForFollowUp(action(1, 50), listOf(traveler), emptyList()))
    }
}
