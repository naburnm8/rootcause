package ru.naburnm8.rootcause

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.campaign.PlayCampaign
import ru.naburnm8.rootcause.engine.campaign.Ticket
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.data.CampaignRepository
import ru.naburnm8.rootcause.engine.data.CampaignStorage
import ru.naburnm8.rootcause.engine.data.CampaignStorageIssue
import ru.naburnm8.rootcause.engine.player.PlayerProgress
import ru.naburnm8.rootcause.feature.omnitracker.presentation.tab.TrackerTab

class CampaignPersistenceTest {
    @Test
    fun restoresCampaignAndContinuesAnUnfinishedInvestigation() {
        val storage = TestCampaignStorage()
        val firstRun = PlayCampaign(CampaignRepository(storage))
        val closed = firstRun.tickets.filter { it.id in setOf("OMNI-101", "OMNI-103") }
        for (ticket in closed) {
            firstRun.prepareFix(ticket)
            firstRun.apply(ticket, GameAction.SubmitFix)
        }
        firstRun.upgradeAnalysis()

        val unfinished = firstRun.tickets.first { it.id == "OMNI-104" }
        firstRun.prepareFix(unfinished)
        val expected = assertNotNull(firstRun.attempt(unfinished))
        assertEquals(CaseStatus.ACTIVE, expected.status)

        val secondRun = PlayCampaign(CampaignRepository(storage))
        val model = CampaignViewModel(secondRun)
        assertEquals(Destination.Tracker, model.state.destination)
        for (ticket in closed) {
            val restored = model.state.attempts.getValue(ticket.id)
            assertEquals(firstRun.attempt(ticket), restored)
            assertEquals(CaseStatus.SUBMITTED, restored.status)
            assertEquals("A", restored.rating)
        }
        assertEquals(200, secondRun.player.experience)
        assertEquals(2, secondRun.player.level)
        assertEquals(0, secondRun.player.skillPoints)
        assertEquals(1, secondRun.player.analysisRank)
        model.openTicket(unfinished.id)
        model.openInvestigation()
        assertEquals(expected, model.state.attempts[unfinished.id])

        model.dispatch(GameAction.SubmitFix)
        val thirdRun = PlayCampaign(CampaignRepository(storage))
        assertEquals(CaseStatus.SUBMITTED, thirdRun.attempt(unfinished)?.status)
        assertEquals("A", thirdRun.attempt(unfinished)?.rating)
        assertEquals(300, thirdRun.player.experience)
    }

    @Test
    fun failedSubmissionWriteLeavesBothTicketAndExperienceUnchanged() {
        val storage = TestCampaignStorage()
        val campaign = PlayCampaign(CampaignRepository(storage))
        val ticket = campaign.tickets.first()
        campaign.prepareFix(ticket)
        val lastSave = storage.saved
        storage.rejectWrites = true

        campaign.apply(ticket, GameAction.SubmitFix)

        assertEquals(CampaignStorageIssue.WRITE_FAILED, campaign.storageIssue)
        assertEquals(lastSave, storage.saved)
        assertEquals(CaseStatus.ACTIVE, campaign.attempt(ticket)?.status)
        assertEquals(0, campaign.player.experience)

        storage.rejectWrites = false
        campaign.apply(ticket, GameAction.SubmitFix)
        campaign.apply(ticket, GameAction.SubmitFix)

        assertNull(campaign.storageIssue)
        val restored = PlayCampaign(CampaignRepository(storage))
        assertEquals(CaseStatus.SUBMITTED, restored.attempt(ticket)?.status)
        assertEquals(100, restored.player.experience)
    }

    @Test
    fun unreadableSaveRemainsIntact() {
        val brokenSave = """{"version":2,"attempts":{},"player":{}}"""
        val storage = TestCampaignStorage(saved = brokenSave)
        val campaign = PlayCampaign(CampaignRepository(storage))
        val ticket = campaign.tickets.first()

        assertEquals(CampaignStorageIssue.LOAD_FAILED, campaign.storageIssue)
        assertNotNull(campaign.start(ticket))
        assertEquals(brokenSave, storage.saved)
    }

    @Test
    fun profileResetDeletesSaveAndRestartsWithFiveNewTickets() {
        val storage = TestCampaignStorage()
        val campaign = PlayCampaign(CampaignRepository(storage))
        for (ticket in campaign.tickets.filter { it.id in setOf("OMNI-101", "OMNI-103") }) {
            campaign.prepareFix(ticket)
            campaign.apply(ticket, GameAction.SubmitFix)
        }
        campaign.upgradeAnalysis()
        campaign.start(campaign.tickets.last())

        val model = CampaignViewModel(campaign)
        model.selectTab(TrackerTab.PROFILE)
        val previous = model.state
        val saved = assertNotNull(storage.saved)

        storage.rejectDeletes = true
        model.resetProgress()
        assertTrue(model.state.resetFailed)
        assertEquals(previous.attempts, model.state.attempts)
        assertEquals(previous.player, model.state.player)
        assertEquals(TrackerTab.PROFILE, model.state.trackerTab)
        assertEquals(saved, storage.saved)

        storage.rejectDeletes = false
        model.resetProgress()
        assertNull(storage.saved)
        assertEquals(Destination.Tracker, model.state.destination)
        assertEquals(TrackerTab.ISSUES, model.state.trackerTab)
        assertEquals(previous.tickets, model.state.tickets)
        assertTrue(model.state.attempts.isEmpty())
        assertEquals(PlayerProgress(), model.state.player)

        val reopened = PlayCampaign(CampaignRepository(storage))
        assertTrue(reopened.tickets.all { reopened.attempt(it) == null })
        assertEquals(PlayerProgress(), reopened.player)
    }

    private fun PlayCampaign.prepareFix(ticket: Ticket) {
        assertNotNull(start(ticket))
        apply(ticket, GameAction.RunnerEvent("reproduce"))
        apply(ticket, GameAction.Diagnose("inspect"))
        apply(ticket, GameAction.CombineClues(setOf("E1", "E2")))
        apply(ticket, GameAction.VerifyHypothesis("cause", "verify"))
        apply(ticket, GameAction.ImplementFix("solution"))
        apply(ticket, GameAction.TestFix)
        assertEquals(true, attempt(ticket)?.fixTestPassed)
    }

    private class TestCampaignStorage(var saved: String? = null) : CampaignStorage {
        var rejectWrites = false
        var rejectDeletes = false

        override fun read() = saved

        override fun delete(): Boolean {
            if (rejectDeletes) return false
            saved = null
            return true
        }

        override fun write(snapshot: String): Boolean {
            if (rejectWrites) return false
            saved = snapshot
            return true
        }
    }
}
