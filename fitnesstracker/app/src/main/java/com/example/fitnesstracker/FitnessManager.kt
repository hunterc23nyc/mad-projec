package com.example.workoutlist

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitnesstracker.Food
import com.example.fitnesstracker.FoodList
import com.example.fitnesstracker.FoodListSerializer
import com.example.fitnesstracker.Workout
import com.example.fitnesstracker.WorkoutList
import com.example.fitnesstracker.WorkoutListSerializer
import com.example.fitnesstracker.WorkoutRespository
import com.example.fitnesstracker.FoodRespository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// 1. Separate DataStores for Workouts and Food
val Context.workoutListDataStore: DataStore<WorkoutList> by dataStore(
    fileName = "workoutlist.json",
    serializer = WorkoutListSerializer
)

val Context.foodListDataStore: DataStore<FoodList> by dataStore(
    fileName = "foodlist.json",
    serializer = FoodListSerializer
)

// 2. Unified ViewModel accepting both repositories
class FitnessManager(
    private val workoutRepository: WorkoutRespository,
    private val foodRepository: FoodRespository
) : ViewModel() {

    // --- Workout State & Actions ---
    val workout: StateFlow<List<Workout>> = workoutRepository.WorkoutsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addWorkout() {
        val newWorkout = Workout("", 0, 0)
        viewModelScope.launch {
            workoutRepository.addWorkout(newWorkout)
        }
    }

    fun updateWorkoutAtIndex(
        index: Int,
        updatedName: String,
        updatedRep: Int,
        updatedSet: Int
    ) {
        val existing = workout.value.getOrNull(index)
        if (existing != null) {
            viewModelScope.launch {
                workoutRepository.updateWorkoutAt(
                    index = index,
                    updatedWorkout = existing.copy(
                        name = updatedName,
                        rep = updatedRep,
                        set = updatedSet
                    )
                )
            }
        }
    }

    fun removeWorkoutAt(index: Int) {
        viewModelScope.launch {
            workoutRepository.removeWorkoutAt(index)
        }
    }

    val food: StateFlow<List<Food>> = foodRepository.FoodsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addFood() {
        val newFood = Food(name = "", calories = 0)
        viewModelScope.launch {
            foodRepository.addFood(newFood)
        }
    }

    fun updateFoodAtIndex(
        index: Int,
        updatedName: String,
        updatedCalories: Int
    ) {
        val existing = food.value.getOrNull(index)
        if (existing != null) {
            viewModelScope.launch {
                foodRepository.updateFoodAt(
                    index = index,
                    updatedFood = existing.copy(
                        name = updatedName,
                        calories = updatedCalories
                    )
                )
            }
        }
    }

    fun removeFoodAt(index: Int) {
        viewModelScope.launch {
            foodRepository.removeFoodAt(index)
        }
    }

    // 3. Updated Factory initializing both repositories
    companion object {
        val factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as Application)
                val workoutRepo = WorkoutRespository(application.workoutListDataStore)
                val foodRepo = FoodRespository(application.foodListDataStore)
                FitnessManager(workoutRepo, foodRepo)
            }
        }
    }
}
