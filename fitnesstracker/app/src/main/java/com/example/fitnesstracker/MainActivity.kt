package com.example.fitnesstracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.motionEventSpy
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Shadow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Shape
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Button
import androidx.compose.ui.AbsoluteAlignment
import android.R.attr.onClick
import android.graphics.ImageDecoder
import android.media.MediaPlayer
import android.util.Log
import android.widget.Toast
import androidx.collection.emptyLongSet
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.RememberObserver
import androidx.compose.ui.draw.alpha
import kotlin.collections.plusAssign
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import kotlinx.coroutines.delay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextField
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.approachLayout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.view.WindowCompat.enableEdgeToEdge
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlin.random.Random
import kotlin.rem
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavType
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.FloatingActionButton
import com.example.workoutlist.FitnessManager
import kotlin.collections.get
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainLayout()
        }
    }
}

@Composable
fun MainLayout() {
    val fitnessManager: FitnessManager = viewModel(factory = FitnessManager.factory)


    val navigationController = rememberNavController()
    NavHost(navController = navigationController, startDestination = "home_screen") {
        composable(route = "home_screen") {
            HomeScreen(navigationController, fitnessManager)
        }
        composable(route = "list_screen") {
            WorkoutScreen(navigationController, fitnessManager)
        }
        composable(route = "food_screen") {
            FoodScreen(navigationController, fitnessManager)

        }
        composable(
            route = "edit_screen/{index}",
            arguments = listOf(navArgument("index") {
                type = NavType.IntType
            })
        ) { previousScreen ->
            val tapped = previousScreen.arguments?.getInt("index") ?: 0
            EditScreen(navigationController, fitnessManager, tapped, true)
        }
    }
}

@Composable
fun HomeScreen(navController: NavController, fitnessManager: FitnessManager) {
    val workoutList by fitnessManager.workout.collectAsState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Button(
            onClick = {
                navController.navigate("food_screen")
            }
        ) {
            Text(text = "Go to food tracker", fontSize = 24.sp)
        }
        Button(
            onClick = {
                navController.navigate("list_screen")
            }
        ) {
            Text(text = "Go to workout", fontSize = 24.sp)
        }

        Text(text = "Recent workout", fontSize = 20.sp)
        Spacer(modifier = Modifier.height(40.dp))
        Text(text = "total workout done today")
        Text(text = "Workout: ${workoutList.size}", fontSize = 24.sp)
    }
}

@Composable
fun FoodScreen(navController: NavController, fitnessManager: FitnessManager) {
    val foodList by fitnessManager.food.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val newIndex = foodList.size
                    fitnessManager.addFood()
                    navController.navigate("edit_screen/$newIndex")
                }
            ) {
//                Icon(
//                    imageVector = Icons.Default.Add,
//                    contentDescription = "Add food"
//                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "Food",
                    fontSize = 80.sp
                )
                Button(
                    onClick = {
                        navController.navigate("home_screen")
                    }
                ) {
                    Text(text = "Go to home screen", fontSize = 24.sp)
                }
                LazyColumn(
                    contentPadding = PaddingValues(all = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(foodList.size) { rowIdx ->
                        FoodRow(food = foodList[rowIdx]) {
                            navController.navigate("edit_screen/$rowIdx")
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun WorkoutScreen(navController: NavController, fitnessManager: FitnessManager ) {
    val workoutList by fitnessManager.workout.collectAsState()
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    fitnessManager.addWorkout()
                    navController.navigate("edit_screen/${workoutList.size}")
                },
            ) {
//                Icon(
//                    painter = painterResource(R.drawable.),
//                    contentDescription = "Floating action button"
//                )
            }
        }
    ) { innerPadding ->  // you might see an error here, but it's
        // actually a warning and you can ignore
        Surface(
            modifier = Modifier.systemBarsPadding()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "Workout",
                    fontSize = 80.sp
                )
                Button(
                    onClick = {
                        navController.navigate("home_screen")
                    }
                ) {
                    Text(text = "Go to home screen", fontSize = 24.sp)
                }

                LazyColumn(
                    contentPadding = PaddingValues(all = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(workoutList.size) { rowIdx ->
                        WorkoutRow(workout = workoutList[rowIdx]) {
                            navController.navigate("edit_screen/$rowIdx")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodRow(food: Food, rowClicked: () -> Unit) {
    Card(
        onClick = rowClicked,
        colors = CardDefaults.cardColors(
            containerColor = Color(246, 234, 152),
            contentColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = food.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Calories: ${food.calories}",
                fontSize = 22.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun WorkoutRow(workout: Workout, rowClicked:() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(246, 234, 152),
            contentColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = rowClicked
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = workout.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
                Row() {
                    Text(
                        text = "Set: ${workout.set.toString()}",
                        fontSize = 22.sp,
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp, end = 8.dp)
                    )
                    Text(
                        text = "Rep: ${workout.rep.toString()}",
                        fontSize = 22.sp,
                        modifier = Modifier.padding(start = 8.dp, bottom = 8.dp, end = 8.dp)
                    )
                }
            }
        }
    }
}


@Composable
fun EditScreen(navController: NavController, fitnessManager: FitnessManager, tappedIndex: Int, type : Boolean) {
    val workoutList by fitnessManager.workout.collectAsState()
    val selectedWorkout = workoutList[tappedIndex]
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color.Yellow)
            .fillMaxSize()
    ) {

        var workoutName by rememberSaveable { mutableStateOf(selectedWorkout.name) }
        var workoutRep by rememberSaveable { mutableStateOf(selectedWorkout.rep) }
        var workoutSet by rememberSaveable { mutableStateOf(selectedWorkout.set) }
        var workoutRepText by rememberSaveable() { mutableStateOf("") }
        var workoutSetText by rememberSaveable() { mutableStateOf("") }
        Spacer(modifier = Modifier.height(64.dp))
        Text(
            text = "Edit Workout Details",
            fontSize = 36.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = workoutName,
            onValueChange = {
                workoutName = it
            },
            textStyle = TextStyle(
                color = Color.DarkGray,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            label = {
                Text("Name", fontWeight = FontWeight.Bold)
            },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = workoutRepText,
            onValueChange = {
                workoutRepText = it
                workoutRep = it.toIntOrNull() ?: 0
            },
            textStyle = TextStyle(
                color = Color.DarkGray,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            label = {
                Text("Rep", fontWeight = FontWeight.Bold)
            },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = workoutSetText,
            onValueChange = {
                workoutSetText = it
                workoutSet = it.toIntOrNull() ?: 0
            },
            textStyle = TextStyle(
                color = Color.DarkGray,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            ),
            label = {
                Text("Set", fontWeight = FontWeight.Bold)
            },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                fitnessManager.updateWorkoutAtIndex(
                    index = tappedIndex,
                    updatedName = workoutName,
                    updatedRep = workoutRep,
                    updatedSet = workoutSet
                )
                navController.popBackStack()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black, // Button background color
                contentColor = Color.White  // Text and icon color
            )
        ) {
            Text("Save", fontSize = 24.sp)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                fitnessManager.removeWorkoutAt(tappedIndex)
                navController.popBackStack()
            }
        ) {
            Text("Delete", fontSize = 24.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text("Cancel", fontSize = 24.sp)
        }
    }
    }
