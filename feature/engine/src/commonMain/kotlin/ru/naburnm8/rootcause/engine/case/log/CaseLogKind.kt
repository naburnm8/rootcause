package ru.naburnm8.rootcause.engine.case.log

import kotlinx.serialization.Serializable

@Serializable
enum class CaseLogKind {
    SYSTEM, RUNNER, DIAGNOSTIC, HYPOTHESIS, VERIFICATION, FIX
}