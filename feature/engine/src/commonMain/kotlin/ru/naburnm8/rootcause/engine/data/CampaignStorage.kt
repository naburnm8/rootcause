package ru.naburnm8.rootcause.engine.data

/** Stores a complete campaign snapshot in one local record. */
interface CampaignStorage {
    /** Returns null only when there is no saved campaign. */
    fun read(): String?

    /** Returns true once the new snapshot has replaced the previous record. */
    fun write(snapshot: String): Boolean

    /** Returns true when no saved campaign remains. */
    fun delete(): Boolean
}
