package ru.naburnm8.rootcause.engine.data

import ru.naburnm8.rootcause.engine.campaign.Ticket
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.player.PlayerProgress

class CampaignRepository {
    val tickets: List<Ticket> = startingTickets()
    private val attempts = mutableMapOf<String, CaseState>()

    var player = PlayerProgress()
        internal set

    fun attempt(ticketId: String): CaseState? = attempts[ticketId]

    internal fun saveAttempt(ticketId: String, state: CaseState) {
        attempts[ticketId] = state
    }
}
