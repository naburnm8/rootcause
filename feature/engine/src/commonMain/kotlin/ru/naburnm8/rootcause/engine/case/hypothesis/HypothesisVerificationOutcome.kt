package ru.naburnm8.rootcause.engine.case.hypothesis

import kotlinx.serialization.Serializable

@Serializable
enum class HypothesisVerificationOutcome {
    CONFIRMED,
    REJECTED
}