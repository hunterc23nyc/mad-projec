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
data class Food(
    var name: String,
    var calories:Int)

@Serializable
data class FoodList(
    val Foods: List<Food> = listOf(
        Food("rice", 20),
        Food("noodle", 5000)
    )
)

object FoodListSerializer : Serializer<FoodList> {
    override val defaultValue: FoodList = FoodList()

    override suspend fun readFrom(input: InputStream): FoodList {
        return try {
            Json.decodeFromString(
                deserializer = FoodList.serializer(),
                string = input.readBytes().decodeToString()
            )
        } catch (exception: SerializationException) {
            throw CorruptionException("Cannot read JSON playlist.", exception)
        }
    }
    override suspend fun writeTo(t: FoodList, output: OutputStream) {
        output.write(
            Json.encodeToString(
                serializer = FoodList.serializer(),
                value = t
            ).encodeToByteArray()
        )
    }
}

class FoodRespository(private val dataStore: DataStore<FoodList>) {
    val FoodsFlow: Flow<List<Food>> = dataStore.data.map { list ->
        list.Foods
    }

    suspend fun updateFoodAt(index: Int, updatedFood: Food) {
        dataStore.updateData { currentList ->
            // make sure the index is in bounds, if not, exit
            // the lambda early and return the current list
            if (index !in currentList.Foods.indices) {
                return@updateData currentList
            }

            // make a mutable copy of the current list
            val mutable = currentList.Foods.toMutableList()

            // update list by calorieslacing the updated Food at the index
            mutable[index] = updatedFood

            // return a copy of the current FoodList with
            // the Foods property updated to list with the change
            // included; we use toList to create an immutable version;
            // this uses the copy method, enabled by "data class"
            currentList.copy(Foods = mutable.toList())
        }
    }

    suspend fun addFood(Food: Food) {
        dataStore.updateData { currentList ->
            // Create a new mutable version of the current
            // FoodList that can be added to
            val updatedFoods = currentList.Foods.toMutableList()

            // add new Food to the end of the list
            updatedFoods.add(Food)

            // return a copy of the current FoodList with the Foods
            // property updated to an immutable verion of the modified list
            currentList.copy(Foods = updatedFoods.toList())
        }
    }

    suspend fun removeFoodAt(index: Int) {
        dataStore.updateData { currentList ->
            // make sure the index is in bounds, if not, exit
            // the lambda early and return the current list
            if (index !in currentList.Foods.indices) {
                return@updateData currentList
            }

            // Create a new mutable version of the current
            // FoodList that can be added to
            val updatedFoods = currentList.Foods.toMutableList()

            // remove Food at index
            updatedFoods.removeAt(index)

            // return a copy of the current FoodList with the Foods
            // property updated to an immutable verion of the modified list
            currentList.copy(Foods = updatedFoods)
        }
    }

}

