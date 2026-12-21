package com.example.fitnesstracker

import androidx.datastore.core.Serializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import kotlinx.serialization.SerializationException
import java.io.OutputStream
import java.io.InputStream
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow
@Serializable
data class Workout(
    var name: String,
    var rep:Int,
    var set:Int)

@Serializable
data class WorkoutList(
    val workouts: List<Workout> = listOf(
        Workout("pushup", 20, 20)
    )
)

object WorkoutListSerializer : Serializer<WorkoutList> {
    override val defaultValue: WorkoutList = WorkoutList()

    override suspend fun readFrom(input: InputStream): WorkoutList {
        return try {
            Json.decodeFromString(
                deserializer = WorkoutList.serializer(),
                string = input.readBytes().decodeToString()
            )
        } catch (exception: SerializationException) {
            throw CorruptionException("Cannot read JSON playlist.", exception)
        }
    }
    override suspend fun writeTo(t: WorkoutList, output: OutputStream) {
        output.write(
            Json.encodeToString(
                serializer = WorkoutList.serializer(),
                value = t
            ).encodeToByteArray()
        )
    }
}

class WorkoutRespository(private val dataStore: DataStore<WorkoutList>) {
    val WorkoutsFlow: Flow<List<Workout>> = dataStore.data.map { list ->
        list.workouts
    }

    suspend fun updateWorkoutAt(index: Int, updatedWorkout: Workout) {
        dataStore.updateData { currentList ->
            // make sure the index is in bounds, if not, exit
            // the lambda early and return the current list
            if (index !in currentList.workouts.indices) {
                return@updateData currentList
            }

            // make a mutable copy of the current list
            val mutable = currentList.workouts.toMutableList()
            mutable[index] = updatedWorkout
            currentList.copy(workouts = mutable.toList())
        }
    }

    suspend fun addWorkout(workout: Workout) {
        dataStore.updateData { currentList ->
            val updatedWorkouts = currentList.workouts.toMutableList()
            updatedWorkouts.add(workout)
            currentList.copy(workouts = updatedWorkouts.toList())
        }
    }

    suspend fun removeWorkoutAt(index: Int) {
        dataStore.updateData { currentList ->
            if (index !in currentList.workouts.indices) {
                return@updateData currentList
            }
            val updatedWorkout = currentList.workouts.toMutableList()
            updatedWorkout.removeAt(index)
            currentList.copy(workouts = updatedWorkout)
        }
    }

}