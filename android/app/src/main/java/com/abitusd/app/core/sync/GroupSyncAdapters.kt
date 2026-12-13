package com.abitusd.app.core.sync

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import com.abitusd.app.core.database.planning.SessionGroupEntity

/** Superset and AMRAP groups (19h). */
fun groupAdapters(database: AbitusDatabase): List<SyncTableAdapter> {
    val dao = database.groupDao()
    return listOf(
        PlanningSyncAdapter(
            PlanningTableAccess(
                "routine_groups",
                RoutineGroupEntity.serializer(),
                dao::dirtyRoutineGroups,
                dao::routineGroup,
                dao::upsertRoutineGroups,
                dao::cleanRoutineGroup,
            ),
        ),
        PlanningSyncAdapter(
            PlanningTableAccess(
                "session_groups",
                SessionGroupEntity.serializer(),
                dao::dirtySessionGroups,
                dao::sessionGroup,
                dao::upsertSessionGroups,
                dao::cleanSessionGroup,
            ),
        ),
    )
}
