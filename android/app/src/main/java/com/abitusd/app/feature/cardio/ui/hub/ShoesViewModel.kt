package com.abitusd.app.feature.cardio.ui.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ShoeEntity
import com.abitusd.app.core.i18n.UnitConversion
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.data.CardioPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/** A shoe with its total distance (start distance plus its tracks), in m. */
data class ShoeUse(
    val shoe: ShoeEntity,
    val meters: Double,
)

/** Shoes of the athlete (11c Calzado): add, choose the default one, assign to an activity. */
@HiltViewModel
class ShoesViewModel
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val prefs: CardioPrefs,
        private val sync: SyncScheduler,
    ) : ViewModel() {
        private val dao = database.shoeDao()
        val settings = prefs.settings
        val shoes =
            combine(dao.shoes(), dao.distances()) { list, used ->
                val byShoe = used.associate { it.shoeId to it.meters }
                list.map { ShoeUse(it, it.startDistanceM + (byShoe[it.id] ?: 0.0)) }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

        /** Adds a shoe; [startDistance] is in the unit the user sees. The first one becomes the default. */
        fun add(
            name: String,
            startDistance: Double?,
        ) {
            val clean = name.trim().take(MAX_NAME)
            if (clean.isEmpty()) return
            val meters = UnitConversion.distanceToMeters(startDistance ?: 0.0, prefs.settings.value.unit)
            val now = System.currentTimeMillis()
            val shoe =
                ShoeEntity(
                    UUID.randomUUID().toString(),
                    clean,
                    meters.coerceIn(0.0, MAX_M),
                    updatedAt = now,
                    dirty = true,
                )
            viewModelScope.launch {
                dao.upsertShoes(listOf(shoe))
                if (prefs.settings.value.defaultShoe == null) setDefault(shoe.id)
                sync.requestSync()
            }
        }

        fun setDefault(id: String) = prefs.set(prefs.settings.value.copy(defaultShoe = id))

        /** Assigns a shoe (or none) to one activity's track. */
        fun assign(
            trackId: String,
            shoeId: String?,
        ) {
            viewModelScope.launch {
                val cardio = database.cardioDao()
                val track = cardio.findTrack(trackId) ?: return@launch
                cardio.upsertTracks(
                    listOf(track.copy(shoeId = shoeId, updatedAt = System.currentTimeMillis(), dirty = true)),
                )
                sync.requestSync()
            }
        }

        private companion object {
            const val STOP_MS = 5_000L
            const val MAX_NAME = 40
            const val MAX_M = 5_000_000.0
        }
    }
