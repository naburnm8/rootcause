package ru.naburnm8.rootcause.engine.campaign

import ru.naburnm8.rootcause.engine.case.CaseDefinition

enum class TicketPriority { MEDIUM, HIGH, CRITICAL }

data class Ticket(
    val scenario: CaseDefinition,
    val priority: TicketPriority,
    val description: String,
    val steps: List<String>,
    val expected: String,
    val actual: String
) {
    val id: String get() = scenario.id
}
