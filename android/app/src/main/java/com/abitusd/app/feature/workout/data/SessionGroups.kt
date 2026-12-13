package com.abitusd.app.feature.workout.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import com.abitusd.app.core.database.planning.SessionGroupEntity
import java.util.UUID
import javax.inject.Inject

/** The groups of a session: copied when it starts, then only the rounds change. */
class SessionGroups
    @Inject
    constructor(
        private val database: AbitusDatabase,
    ) {
        private val dao get() = database.groupDao()

        fun observe(sessionId: String) = dao.observeSessionGroups(sessionId)

        suspend fun fromRoutine(
            routineId: String?,
            sessionId: String,
            now: Long,
        ) {
            val groups = routineId?.let { dao.routineGroups(it) }.orEmpty()
            dao.upsertSessionGroups(groups.map { copy(it, sessionId, now) })
        }

        suspend fun repeat(
            sourceId: String,
            sessionId: String,
            now: Long,
        ) {
            val groups = dao.sessionGroups(sourceId).map {
                it.copy(id = newId(), sessionId = sessionId, roundsDone = 0, updatedAt = now, dirty = true, serverSeq = 0)
            }
            dao.upsertSessionGroups(groups)
        }

        /** The groups of a session as groups of the routine saved from it. */
        suspend fun asRoutine(
            sessionId: String,
            routineId: String,
        ): List<RoutineGroupEntity> =
            dao.sessionGroups(sessionId).map {
                RoutineGroupEntity(newId(), routineId, it.code, it.kind, it.rounds, it.timeCapS, it.restS, updatedAt = 0)
            }

        suspend fun addRound(id: String) {
            val group = dao.sessionGroup(id) ?: return
            val next = group.copy(roundsDone = group.roundsDone + 1, updatedAt = System.currentTimeMillis(), dirty = true)
            dao.upsertSessionGroups(listOf(next))
        }

        private fun copy(
            group: RoutineGroupEntity,
            sessionId: String,
            now: Long,
        ) = SessionGroupEntity(
            id = newId(),
            sessionId = sessionId,
            code = group.code,
            kind = group.kind,
            rounds = group.rounds,
            timeCapS = group.timeCapS,
            restS = group.restS,
            updatedAt = now,
            dirty = true,
        )

        private fun newId() = UUID.randomUUID().toString()
    }
