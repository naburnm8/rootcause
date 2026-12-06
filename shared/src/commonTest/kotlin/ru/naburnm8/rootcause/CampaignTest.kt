package ru.naburnm8.rootcause

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.campaign.PlayCampaign
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.data.CampaignRepository

class CampaignTest {
    @Test
    fun allFiveTicketsCanBeSubmittedFromTheTracker() {
        val campaign = PlayCampaign(CampaignRepository())
        val model = CampaignViewModel(campaign)
        assertEquals((101..105).map { "OMNI-$it" }, model.state.tickets.map { it.id })

        for (ticket in model.state.tickets) {
            model.openTicket(ticket.id)
            model.openInvestigation()
            if (ticket.id == "OMNI-102") {
                model.dispatch(GameAction.RunnerEvent("submit"))
                model.dispatch(GameAction.RunnerEvent("open_orders"))
                model.dispatch(GameAction.Diagnose("network_read"))
                model.dispatch(GameAction.Diagnose("network_ids"))
                model.dispatch(GameAction.CombineClues(setOf("E3", "E4")))
                model.dispatch(GameAction.VerifyHypothesis("H3", "verify_idempotency"))
                model.dispatch(GameAction.ImplementFix("idempotency_key"))
            } else {
                model.dispatch(GameAction.RunnerEvent("reproduce"))
                model.dispatch(GameAction.Diagnose("inspect"))
                model.dispatch(GameAction.CombineClues(setOf("E1", "E2")))
                model.dispatch(GameAction.VerifyHypothesis("cause", "verify"))
                model.dispatch(GameAction.ImplementFix("solution"))
            }
            model.dispatch(GameAction.TestFix)
            model.dispatch(GameAction.SubmitFix)
            assertEquals(CaseStatus.SUBMITTED, model.state.attempts.getValue(ticket.id).status, ticket.id)
            assertEquals("A", model.state.attempts.getValue(ticket.id).rating, ticket.id)
            model.dispatch(GameAction.SubmitFix)
            model.back()
            model.back()
        }

        assertEquals(500, model.state.player.experience)
        assertEquals(3, model.state.player.level)
        assertEquals(Destination.Tracker, model.state.destination)
    }

    @Test
    fun failedTestCannotBeSubmittedAndReplacementMustBeRetested() {
        val campaign = PlayCampaign(CampaignRepository())
        val ticket = campaign.tickets.first()
        campaign.start(ticket)
        fun act(action: GameAction) = campaign.apply(ticket, action)
        act(GameAction.ImplementFix("solution"))
        assertNull(campaign.attempt(ticket)?.activeFixId)
        act(GameAction.RunnerEvent("reproduce"))
        act(GameAction.Diagnose("inspect"))
        act(GameAction.CombineClues(setOf("E1", "E2")))
        act(GameAction.VerifyHypothesis("cause", "verify"))
        act(GameAction.ImplementFix("workaround"))
        act(GameAction.TestFix)
        act(GameAction.SubmitFix)
        assertEquals(false, campaign.attempt(ticket)?.fixTestPassed)
        assertEquals(CaseStatus.ACTIVE, campaign.attempt(ticket)?.status)
        act(GameAction.ImplementFix("solution"))
        act(GameAction.SubmitFix)
        assertNull(campaign.attempt(ticket)?.fixTestPassed)
        assertEquals(0, campaign.player.experience)
        act(GameAction.TestFix)
        act(GameAction.SubmitFix)
        assertEquals("B", campaign.attempt(ticket)?.rating)
    }

    @Test
    fun exhaustedAttemptCanBeRestarted() {
        val campaign = PlayCampaign(CampaignRepository())
        val ticket = campaign.tickets.first()
        val initial = campaign.start(ticket)
        repeat(16) {
            campaign.apply(ticket, GameAction.RunnerEvent("reproduce"))
            campaign.apply(ticket, GameAction.RunnerEvent("back"))
        }
        assertEquals(CaseStatus.EXPIRED, campaign.attempt(ticket)?.status)
        assertTrue(campaign.attempt(ticket)?.revealedClueIds.orEmpty().isNotEmpty())
        campaign.retry(ticket)
        assertEquals(initial, campaign.attempt(ticket))
    }
}
