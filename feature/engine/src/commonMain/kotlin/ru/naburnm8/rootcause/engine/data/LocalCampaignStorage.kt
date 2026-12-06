package ru.naburnm8.rootcause.engine.data

import androidx.compose.runtime.Composable

internal const val CAMPAIGN_SAVE_FILE = "rootcause-campaign.json"

@Composable
expect fun rememberCampaignStorage(): CampaignStorage
