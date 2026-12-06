package ru.naburnm8.rootcause

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.campaign.PlayCampaign
import ru.naburnm8.rootcause.engine.campaign.Ticket
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.player.PlayerProgress
import ru.naburnm8.rootcause.feature.omnitracker.presentation.tab.TrackerTab

internal sealed interface Destination {
    data object Tracker : Destination
    data class Details(val ticket: Ticket) : Destination
    data class Investigation(val ticket: Ticket) : Destination
}

internal data class CampaignUiState(
    val tickets: List<Ticket>,
    val attempts: Map<String, CaseState>,
    val player: PlayerProgress,
    val destination: Destination = Destination.Tracker,
    val trackerTab: TrackerTab = TrackerTab.ISSUES
)

internal class CampaignViewModel(private val campaign: PlayCampaign) : ViewModel() {
    var state by mutableStateOf(
        CampaignUiState(campaign.tickets, attempts(), campaign.player)
    )
        private set

    fun selectTab(tab: TrackerTab) {
        state = state.copy(trackerTab = tab)
    }

    fun openTicket(id: String) {
        val ticket = state.tickets.firstOrNull { it.id == id } ?: return
        state = state.copy(destination = Destination.Details(ticket))
    }

    fun openInvestigation() {
        val details = state.destination as? Destination.Details ?: return
        campaign.start(details.ticket)
        publish(Destination.Investigation(details.ticket))
    }

    fun dispatch(action: GameAction) {
        val investigation = state.destination as? Destination.Investigation ?: return
        campaign.apply(investigation.ticket, action)
        publish()
    }

    fun retry() {
        val investigation = state.destination as? Destination.Investigation ?: return
        campaign.retry(investigation.ticket)
        publish()
    }

    fun upgradeAnalysis() {
        campaign.upgradeAnalysis()
        publish()
    }

    fun back() {
        val destination = when (val current = state.destination) {
            is Destination.Investigation -> Destination.Details(current.ticket)
            is Destination.Details -> Destination.Tracker
            Destination.Tracker -> Destination.Tracker
        }
        state = state.copy(destination = destination)
    }

    private fun publish(destination: Destination = state.destination) {
        state = state.copy(attempts = attempts(), player = campaign.player, destination = destination)
    }

    private fun attempts(): Map<String, CaseState> = buildMap {
        for (ticket in campaign.tickets) {
            campaign.attempt(ticket)?.let { put(ticket.id, it) }
        }
    }
}
