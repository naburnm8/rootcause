package ru.naburnm8.rootcause.engine.case

import kotlinx.serialization.Serializable

@Serializable
enum class CaseStatus {
    ACTIVE,
    EXPIRED,
    SUBMITTED
}