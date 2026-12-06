package ru.naburnm8.rootcause.feature.investigation.presentation.uimodel

sealed interface InvestigationToolUiModel {
    val id: String
    val title: String

    data object AppRunner: InvestigationToolUiModel {
        override val title: String = "App Runner"
        override val id: String = "runner"
    }

    data class GenericTool(
        override val id: String,
        override val title: String
    ): InvestigationToolUiModel
}
