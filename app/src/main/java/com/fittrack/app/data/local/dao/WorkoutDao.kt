package com.fittrack.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.fittrack.app.data.local.entity.ExerciseEntity
import com.fittrack.app.data.local.entity.WorkoutEntity
import com.fittrack.app.data.local.entity.WorkoutSetEntity
import com.fittrack.app.data.local.relation.WorkoutWithExercises
import com.fittrack.app.domain.model.WorkoutSummary
import kotlinx.coroutines.flow.Flow

@Dao
internal interface WorkoutDao {
    @Transaction
    @Query("SELECT * FROM workouts WHERE finished_at IS NULL LIMIT 1")
    fun active(): Flow<WorkoutWithExercises?>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id AND finished_at IS NOT NULL")
    fun completed(id: Long): Flow<WorkoutWithExercises?>

    @Query(
        """SELECT w.id, w.started_at AS startedAt, w.start_zone_id AS startZoneId,
                  COUNT(DISTINCT e.id) AS exerciseCount, COUNT(s.id) AS totalSets
           FROM workouts w JOIN exercises e ON e.workout_id = w.id
           JOIN workout_sets s ON s.exercise_id = e.id
           WHERE w.finished_at IS NOT NULL GROUP BY w.id
           ORDER BY w.started_at DESC, w.id DESC""",
    )
    fun history(): Flow<List<WorkoutSummary>>

    @Query(
        """SELECT name FROM exercises WHERE id IN (
               SELECT MAX(id) FROM exercises WHERE instr(normalized_name, :query) > 0
               GROUP BY normalized_name
           ) ORDER BY id DESC LIMIT 5""",
    )
    fun suggestions(query: String): Flow<List<String>>

    @Query("SELECT id FROM workouts WHERE finished_at IS NULL LIMIT 1")
    suspend fun activeId(): Long?

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun workout(id: Long): WorkoutEntity?

    @Query("SELECT workout_id FROM exercises WHERE id = :id")
    suspend fun parentId(id: Long): Long?

    @Query("SELECT COALESCE(MAX(position), 0) + 1 FROM exercises WHERE workout_id = :id")
    suspend fun nextPosition(id: Long): Int

    @Query("SELECT COALESCE(MAX(set_number), 0) + 1 FROM workout_sets WHERE exercise_id = :id")
    suspend fun nextSet(id: Long): Int

    @Query(
        """SELECT COUNT(*) > 0 AND COUNT(*) = COUNT(DISTINCT s.exercise_id)
           FROM exercises e LEFT JOIN (SELECT DISTINCT exercise_id FROM workout_sets) s
           ON s.exercise_id = e.id WHERE e.workout_id = :id""",
    )
    suspend fun canFinish(id: Long): Boolean

    @Insert
    suspend fun insert(workout: WorkoutEntity): Long

    @Insert
    suspend fun insert(exercise: ExerciseEntity): Long

    @Insert
    suspend fun insert(set: WorkoutSetEntity): Long

    @Query("DELETE FROM exercises WHERE id = :id AND NOT EXISTS (SELECT 1 FROM workout_sets WHERE exercise_id = :id)")
    suspend fun removeEmpty(id: Long): Int

    @Query("UPDATE workouts SET finished_at = :time WHERE id = :id AND finished_at IS NULL")
    suspend fun finish(id: Long, time: Long): Int
}
