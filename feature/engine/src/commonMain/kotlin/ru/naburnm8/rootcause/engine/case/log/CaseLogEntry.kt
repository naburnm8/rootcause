package ru.naburnm8.rootcause.engine.case.log

import kotlinx.serialization.Serializable

@Serializable
data class CaseLogEntry(
    val minute: Int,
    val kind: CaseLogKind,
    val message: String
)
