package ru.naburnm8.rootcause.engine.campaign

import ru.naburnm8.rootcause.engine.CaseEngine
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.data.CampaignRepository

class PlayCampaign(private val repository: CampaignRepository) {
    val tickets get() = repository.tickets
    val player get() = repository.player
    val storageIssue get() = repository.storageIssue

    fun attempt(ticket: Ticket) = repository.attempt(ticket.id)

    fun start(ticket: Ticket): CaseState? =
        attempt(ticket) ?: reset(ticket)

    fun retry(ticket: Ticket) {
        if (attempt(ticket)?.status != CaseStatus.SUBMITTED) reset(ticket)
    }

    fun apply(ticket: Ticket, action: GameAction) {
        val previous = attempt(ticket) ?: return
        if (previous.status == CaseStatus.SUBMITTED) return
        val next = CaseEngine(ticket.scenario).reduce(previous, player, action)
        val updatedPlayer = if (next.status == CaseStatus.SUBMITTED) {
            val experience = player.experience + if (next.rating == "A") 100 else 75
            val level = experience / 200 + 1
            player.copy(
                experience = experience,
                level = level,
                skillPoints = player.skillPoints + level - player.level
            )
        } else {
            player
        }
        repository.saveAttempt(ticket.id, next, updatedPlayer)
    }

    fun upgradeAnalysis() {
        if (player.skillPoints == 0 || player.analysisRank > 0) return
        repository.savePlayer(
            player.copy(
                skillPoints = player.skillPoints - 1,
                skills = player.skills + ("analytical_thinking" to 1)
            )
        )
    }

    fun resetProgress(): Boolean = repository.resetProgress()

    private fun reset(ticket: Ticket): CaseState? {
        val initial = CaseEngine(ticket.scenario).initialState()
        return initial.takeIf { repository.saveAttempt(ticket.id, initial, player) }
    }
}
