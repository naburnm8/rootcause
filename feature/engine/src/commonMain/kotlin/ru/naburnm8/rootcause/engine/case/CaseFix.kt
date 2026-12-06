package ru.naburnm8.rootcause.engine.case

data class CaseFix(
    val id: String,
    val title: String,
    val implementationMinutes: Int,
    val requiredSkillsIds: List<String> = emptyList(),
    val hypothesisId: String? = null,
    val testMinutes: Int = 3,
    val testResult: String = "",
    val passesTest: Boolean = false
)
