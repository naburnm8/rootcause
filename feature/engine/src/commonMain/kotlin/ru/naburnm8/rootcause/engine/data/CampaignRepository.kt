package ru.naburnm8.rootcause.engine.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import ru.naburnm8.rootcause.engine.campaign.Ticket
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.player.PlayerProgress

private const val SAVE_VERSION = 1

@Serializable
private data class CampaignSnapshotDto(
    val version: Int,
    val attempts: Map<String, CaseState>,
    val player: PlayerProgress
)

enum class CampaignStorageIssue { LOAD_FAILED, WRITE_FAILED }

class CampaignRepository(private val storage: CampaignStorage? = null) {
    val tickets: List<Ticket> = startingTickets()

    var storageIssue: CampaignStorageIssue? = null
        private set

    private var snapshot = loadSnapshot()

    val player: PlayerProgress get() = snapshot.player

    fun attempt(ticketId: String): CaseState? = snapshot.attempts[ticketId]

    internal fun saveAttempt(ticketId: String, state: CaseState, player: PlayerProgress): Boolean =
        save(snapshot.copy(attempts = snapshot.attempts + (ticketId to state), player = player))

    internal fun savePlayer(player: PlayerProgress) {
        save(snapshot.copy(player = player))
    }

    internal fun resetProgress(): Boolean {
        val deleted = try {
            storage?.delete() ?: true
        } catch (_: Exception) {
            false
        }
        if (!deleted) return false

        snapshot = emptySnapshot()
        storageIssue = null
        return true
    }

    private fun loadSnapshot(): CampaignSnapshotDto = try {
        val saved = storage?.read()
        if (saved == null) {
            emptySnapshot()
        } else {
            val restored = json.decodeFromString(CampaignSnapshotDto.serializer(), saved)
            require(restored.version == SAVE_VERSION)
            for (ticket in tickets) {
                val attempt = restored.attempts[ticket.id] ?: continue
                require(ticket.scenario.screens.any { it.id == attempt.screenId })
            }
            restored
        }
    } catch (_: Exception) {
        storageIssue = CampaignStorageIssue.LOAD_FAILED
        emptySnapshot()
    }

    private fun save(next: CampaignSnapshotDto): Boolean {
        if (next == snapshot) return true
        // Keep an unreadable or newer save intact. The player can still use this session.
        if (storage != null && storageIssue != CampaignStorageIssue.LOAD_FAILED) {
            val written = try {
                storage.write(json.encodeToString(CampaignSnapshotDto.serializer(), next))
            } catch (_: Exception) {
                false
            }
            storageIssue = if (written) null else CampaignStorageIssue.WRITE_FAILED
            if (!written) return false
        }
        snapshot = next
        return true
    }

    private companion object {
        fun emptySnapshot() = CampaignSnapshotDto(SAVE_VERSION, emptyMap(), PlayerProgress())

        val json = Json { encodeDefaults = true }
    }
}
