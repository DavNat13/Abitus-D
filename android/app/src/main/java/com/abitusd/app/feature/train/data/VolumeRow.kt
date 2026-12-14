package com.abitusd.app.feature.train.data

import com.abitusd.app.R

/** Body zones of the volume sheet, in the order they are listed. */
enum class VolumeZone(
    val label: Int,
) {
    TORSO(R.string.volume_zone_torso),
    ARMS(R.string.volume_zone_arms),
    LEGS(R.string.volume_zone_legs),
    CORE(R.string.volume_zone_core),
    ;

    companion object {
        private val ARM_PREFIXES = listOf("biceps", "triceps", "forearm")

        fun of(
            slug: String,
            bodyRegion: String,
        ) = when {
            bodyRegion == "core" -> CORE
            bodyRegion == "lower" -> LEGS
            ARM_PREFIXES.any(slug::startsWith) -> ARMS
            else -> TORSO
        }
    }
}

/** Planned sets of one muscle with what the sheet needs to draw it. */
data class VolumeRow(
    val id: Int,
    val name: String,
    val sets: Double,
    val key: String,
    val zone: VolumeZone,
)
