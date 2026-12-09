package com.abitusd.app.feature.cardio.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.abitusd.app.feature.cardio.domain.HrSample
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/** Daily health summary read from Health Connect; only summaries, nothing raw is stored. */
data class HealthDay(
    val stepsToday: Long?,
    val sleepLastNight: Duration?,
    val restingHr: Int?,
)

/**
 * Health Connect client 1.1.0 (09c Health Connect). On Android 10 to 13 it needs the Health
 * Connect app; without it, or without permission, every call returns null and the app works the
 * same. Reads only: heart rate, steps, sleep and resting heart rate.
 */
@Singleton
class HealthRepository
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) {
        val permissions =
            setOf(
                HealthPermission.getReadPermission(HeartRateRecord::class),
                HealthPermission.getReadPermission(StepsRecord::class),
                HealthPermission.getReadPermission(SleepSessionRecord::class),
                HealthPermission.getReadPermission(RestingHeartRateRecord::class),
            )

        /** Steps alone need only this read permission, not the four of Salud. */
        val stepsPermissions = setOf(HealthPermission.getReadPermission(StepsRecord::class))

        fun status(): Int = HealthConnectClient.getSdkStatus(context)

        private fun client(): HealthConnectClient? =
            if (status() == HealthConnectClient.SDK_AVAILABLE) HealthConnectClient.getOrCreate(context) else null

        suspend fun granted(): Set<String> =
            runCatching {
                client()?.permissionController?.getGrantedPermissions()
            }.getOrNull().orEmpty()

        /** Heart rate samples between two instants, or empty without access. */
        suspend fun heartRate(
            start: Instant,
            end: Instant,
        ): List<HrSample> =
            runCatching {
                client()
                    ?.readRecords(ReadRecordsRequest(HeartRateRecord::class, TimeRangeFilter.between(start, end)))
                    ?.records
                    ?.flatMap { r -> r.samples.map { HrSample(it.time.toEpochMilli(), it.beatsPerMinute.toInt()) } }
            }.getOrNull().orEmpty()

        suspend fun today(zone: ZoneId = ZoneId.systemDefault()): HealthDay {
            val c = client() ?: return HealthDay(null, null, null)
            val midnight = LocalDate.now(zone).atStartOfDay(zone).toInstant()
            val now = Instant.now()
            val steps =
                runCatching {
                    c.aggregate(
                        AggregateRequest(setOf(StepsRecord.COUNT_TOTAL), TimeRangeFilter.between(midnight, now)),
                    )[StepsRecord.COUNT_TOTAL]
                }.getOrNull()
            val sleep =
                runCatching {
                    c
                        .readRecords(
                            ReadRecordsRequest(
                                SleepSessionRecord::class,
                                TimeRangeFilter.between(midnight.minus(Duration.ofHours(HOURS_BACK)), now),
                            ),
                        ).records
                        .maxByOrNull { it.endTime }
                        ?.let { Duration.between(it.startTime, it.endTime) }
                }.getOrNull()
            val resting =
                runCatching {
                    c
                        .readRecords(
                            ReadRecordsRequest(
                                RestingHeartRateRecord::class,
                                TimeRangeFilter.between(now.minus(Duration.ofDays(DAYS_BACK)), now),
                            ),
                        ).records
                        .maxByOrNull { it.time }
                        ?.beatsPerMinute
                        ?.toInt()
                }.getOrNull()
            return HealthDay(steps, sleep, resting)
        }

        /**
         * Steps of each day from [start] to [end] (inclusive, local time), read with the Health
         * Connect COUNT_TOTAL aggregate so data from several sources is not counted twice. Nothing
         * is stored. Null without access or on failure.
         */
        suspend fun stepsByDay(
            start: LocalDate,
            end: LocalDate,
        ): Map<LocalDate, Long>? {
            val c = client() ?: return null
            return runCatching {
                c
                    .aggregateGroupByPeriod(
                        AggregateGroupByPeriodRequest(
                            metrics = setOf(StepsRecord.COUNT_TOTAL),
                            timeRangeFilter =
                                TimeRangeFilter.between(
                                    start.atStartOfDay(),
                                    end.plusDays(1).atStartOfDay(),
                                ),
                            timeRangeSlicer = Period.ofDays(1),
                        ),
                    ).associate { it.startTime.toLocalDate() to (it.result[StepsRecord.COUNT_TOTAL] ?: 0L) }
            }.getOrNull()
        }

        private companion object {
            const val HOURS_BACK = 12L
            const val DAYS_BACK = 7L
        }
    }
