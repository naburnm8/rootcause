package ru.naburnm8.rootcause

import org.jetbrains.compose.resources.stringResource
import rootcause.shared.generated.resources.Res
import rootcause.shared.generated.resources.developer_title
import rootcause.shared.generated.resources.open_attempt
import rootcause.shared.generated.resources.save_load_failed
import rootcause.shared.generated.resources.save_reset_failed
import rootcause.shared.generated.resources.save_write_failed
import rootcause.shared.generated.resources.ticket_assignee
import rootcause.shared.generated.resources.ticket_reporter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.naburnm8.rootcause.core.ds.RootCauseTheme
import ru.naburnm8.rootcause.core.ds.background
import ru.naburnm8.rootcause.engine.campaign.PlayCampaign
import ru.naburnm8.rootcause.engine.campaign.Ticket
import ru.naburnm8.rootcause.engine.campaign.TicketPriority
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.data.CampaignRepository
import ru.naburnm8.rootcause.engine.data.CampaignStorageIssue
import ru.naburnm8.rootcause.engine.data.rememberCampaignStorage
import ru.naburnm8.rootcause.feature.investigation.presentation.ui.InvestigationScreen
import ru.naburnm8.rootcause.feature.investigation.presentation.uimodel.InvestigationToolUiModel
import ru.naburnm8.rootcause.feature.issuedetails.model.IssuePriority
import ru.naburnm8.rootcause.feature.issuedetails.model.IssueStatus
import ru.naburnm8.rootcause.feature.issuedetails.presentation.ui.IssueDetailsScreen
import ru.naburnm8.rootcause.feature.issuedetails.presentation.uimodel.IssueDetailsUiModel
import ru.naburnm8.rootcause.feature.issuedetails.presentation.uimodel.IssueUiModel
import ru.naburnm8.rootcause.feature.omnitracker.presentation.ui.OmniTrackerScreen
import ru.naburnm8.rootcause.feature.omnitracker.presentation.uimodel.DeveloperUiModel

private val tools = listOf(
    InvestigationToolUiModel.AppRunner,
    InvestigationToolUiModel.GenericTool("logcat", "Logcat"),
    InvestigationToolUiModel.GenericTool("network", "Network Inspector"),
    InvestigationToolUiModel.GenericTool("profiler", "Profiler")
)

@Composable
fun App() {
    val storage = rememberCampaignStorage()
    val model = viewModel { CampaignViewModel(PlayCampaign(CampaignRepository(storage))) }
    val state = model.state

    RootCauseTheme {
        SystemBackHandler(enabled = state.destination != Destination.Tracker, onBack = model::back)
        Surface(modifier = Modifier.fillMaxSize(), color = background) {
            Column(Modifier.safeDrawingPadding()) {
                val storageMessage = when {
                    state.resetFailed -> Res.string.save_reset_failed
                    state.storageIssue == CampaignStorageIssue.LOAD_FAILED -> Res.string.save_load_failed
                    state.storageIssue == CampaignStorageIssue.WRITE_FAILED -> Res.string.save_write_failed
                    else -> null
                }
                if (storageMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ) {
                        Text(stringResource(storageMessage), modifier = Modifier.padding(12.dp))
                    }
                }
                when (val destination = state.destination) {
                    Destination.Tracker -> key(state.restartCount) {
                        OmniTrackerScreen(
                            issues = state.tickets.map { it.toIssue(state.attempts[it.id]) },
                            developer = DeveloperUiModel(
                                title = stringResource(Res.string.developer_title),
                                level = state.player.level,
                                currentXp = state.player.experience % 200,
                                nextLevelXp = 200,
                                availableSkillPoints = state.player.skillPoints
                            ),
                            onIssueClick = { model.openTicket(it.id) },
                            onTabClick = model::selectTab,
                            selectedTab = state.trackerTab,
                            analysisRank = state.player.analysisRank,
                            onUpgradeAnalysis = model::upgradeAnalysis,
                            onResetProgress = model::resetProgress
                        )
                    }
                    is Destination.Details -> {
                        val ticket = destination.ticket
                        val attempt = state.attempts[ticket.id]
                        IssueDetailsScreen(
                            details = IssueDetailsUiModel(
                                issue = ticket.toIssue(attempt),
                                softDeadlineMinutes = ticket.scenario.softDeadline,
                                stepsToReproduce = ticket.steps,
                                expectedResult = ticket.expected,
                                actualResult = ticket.actual,
                                reporter = stringResource(Res.string.ticket_reporter),
                                assignee = stringResource(Res.string.ticket_assignee),
                                comments = emptyList()
                            ),
                            onBack = model::back,
                            onPrimaryAction = model::openInvestigation,
                            primaryActionLabel = if (attempt?.status == CaseStatus.EXPIRED) stringResource(Res.string.open_attempt) else null
                        )
                    }
                    is Destination.Investigation -> key(destination.ticket.id) {
                        val definition = destination.ticket.scenario
                        val attempt = state.attempts.getValue(destination.ticket.id)
                        InvestigationScreen(
                            caseState = attempt,
                            caseDefinition = definition,
                            runnerScreen = definition.screens.first { it.id == attempt.screenId },
                            progress = state.player,
                            investigationTools = tools,
                            dispatch = model::dispatch,
                            onBack = model::back,
                            onRetry = model::retry
                        )
                    }
                }
            }
        }
    }
}

private fun Ticket.toIssue(attempt: CaseState?) = IssueUiModel(
    id = id,
    title = scenario.title,
    description = description,
    status = when (attempt?.status) {
        null -> IssueStatus.TO_DO
        CaseStatus.ACTIVE, CaseStatus.EXPIRED -> IssueStatus.IN_PROGRESS
        CaseStatus.SUBMITTED -> IssueStatus.DONE
    },
    priority = when (priority) {
        TicketPriority.MEDIUM -> IssuePriority.MEDIUM
        TicketPriority.HIGH -> IssuePriority.HIGH
        TicketPriority.CRITICAL -> IssuePriority.CRITICAL
    },
    spentMinutes = attempt?.elapsedMinutes ?: 0,
    hardDeadlineMinutes = scenario.hardDeadline,
    bestRating = attempt?.rating
)
