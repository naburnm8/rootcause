package ru.naburnm8.rootcause.engine.case.hypothesis

import kotlinx.serialization.Serializable

@Serializable
data class HypothesisVerificationRecord(
    val optionId: String,
    val outcome: HypothesisVerificationOutcome,
    val result: String
)
