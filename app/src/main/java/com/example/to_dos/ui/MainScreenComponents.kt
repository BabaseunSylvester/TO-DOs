package com.example.to_dos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.to_dos.R
import com.example.to_dos.data.Task
import com.example.to_dos.data.previewList
import com.example.to_dos.extras.toFormattedDateString
import com.example.to_dos.ui.theme.SecondaryLight


@Composable
fun CurrentDateComposable(
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(25))
            .fillMaxWidth()
            .padding(8.dp)
            //.background(SecondaryLight, shape = RoundedCornerShape(50))
    ) {
        Text(
            text = System.currentTimeMillis().plus(3600000).toFormattedDateString(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}



@Composable
fun TasksProgressComposable(
    progress: Int,
    tasksCount: String,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.toFloat()/100,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
    )

    Card(
        elevation = CardDefaults.cardElevation((-20).dp),
        colors = CardDefaults.cardColors(Color.Transparent),
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(
                text = "Todos for today,",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            CurrentDateComposable()

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("0", fontSize = 12.sp)

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    gapSize = 2.dp,
                    modifier = Modifier
                        .height(16.dp)
                        .fillMaxWidth(0.95f)
                )

                Text(tasksCount, fontSize = 12.sp)
            }
        }
    }
}



@Composable
fun CurrentDayToDoList(
    toDos: List<Task>,
    onFabClick: () -> Unit,
    onCheckedChange: (Task, Boolean) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onEditClick: (Task) -> Unit,
    modifier: Modifier = Modifier
) {

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onFabClick
            ) {
                Icon(
                    painter = painterResource(R.drawable.plus_svgrepo_com),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }
        },
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(bottomEndPercent = 15))
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .padding(innerPadding)
        ) {
            items(toDos) { toDo ->
                ToDoListItem(
                    toDo = toDo,
                    onCheckedChange = { toDo, checked -> onCheckedChange(toDo, checked) },
                    onDeleteClick = { id -> onDeleteClick(id) },
                    onEditClick = { toDo -> onEditClick(toDo) }
                )
            }
        }
    }
}


@Composable
fun ToDoListItem(
    toDo: Task,
    onCheckedChange: (Task, Boolean) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onEditClick: (Task) -> Unit,
    modifier: Modifier = Modifier
) {

    var menuState by rememberSaveable { mutableStateOf(false) }
    var expandState by rememberSaveable { mutableStateOf(false) }

    val mutableInteractionSource = remember { MutableInteractionSource() }
    val pressed = mutableInteractionSource.collectIsPressedAsState()
    val elevation = animateDpAsState(
        targetValue = if (pressed.value) {
            32.dp
        } else {
            16.dp
        },
        label = "elevation"
    )

    val checked = toDo.completed

    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    this.shadowElevation = elevation.value.toPx()
                }
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onCheckedChange(toDo, !checked) },
                colors = CheckboxDefaults.colors(uncheckedColor = MaterialTheme.colorScheme.primaryContainer)
            )


                Row(
                    modifier = Modifier
                        .weight(0.5f)
                        .clickable(
                            interactionSource = mutableInteractionSource, indication = null
                        ) {
                            expandState = !expandState
                        }
                ) {
                    Text(
                        text = toDo.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (checked) Color.Gray else Color.Unspecified,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                    )

                    Spacer(modifier = Modifier.weight(1f))

                }


            IconButton(
                onClick = { expandState = !expandState }
            ) {
                Icon(
                    painter = if (expandState) painterResource(R.drawable.icons8_collapse_arrow_50) else painterResource(R.drawable.icons8_expand_arrow_50),
                    contentDescription = null,
                    tint = if (checked) Color.Gray else LocalContentColor.current,
                    modifier = Modifier.size(28.dp)
                )
            }

            IconButton(
                onClick = { menuState = !menuState }
            ) {
                Icon(
                    painter = painterResource(R.drawable.icons8_menu_vertical_50),
                    contentDescription = null,
                    tint = if (checked) Color.Gray else LocalContentColor.current,
                    modifier = Modifier.size(28.dp)
                )
            }

            DropdownMenu(
                expanded = menuState,
                onDismissRequest = {menuState = false},
                offset = DpOffset(500000.dp, 0.dp),
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                DropdownMenuItem(
                    text = {Text("Edit")},
                    onClick = {
                        onEditClick(toDo)
                        menuState = false
                    },
                    leadingIcon = {Icon(painterResource(R.drawable.icons8_edit_property_50), null)}
                )

                DropdownMenuItem(
                    text = {Text("Delete")},
                    onClick = {
                        onDeleteClick(toDo.id)
                        menuState = false
                    },
                    leadingIcon = {Icon(painterResource(R.drawable.icons8_delete_trash_50), null)}
                )
            }
        }

        AnimatedVisibility(expandState) {
            Text(
                text = toDo.detail,
                textAlign = TextAlign.Center,
                color = if (checked) Color.Gray else Color.Unspecified,
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
            )
        }

        HorizontalDivider()

    }


}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerComposable(
    datePickerState: DatePickerState,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(bottom = 16.dp)
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        )

        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            Text("Select a day to show its todos!", fontWeight = FontWeight.Light, fontSize = 12.sp)
        }

        OutlinedButton(
            {
                onButtonClick()
            }
        ) {
            Text("Show To-Dos")
        }
    }
}




@Composable
fun TopBarComposable(
    topBarTitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = topBarTitle,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}



@Composable
fun BottomNavComposable(
    onClicked: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedItem by rememberSaveable { mutableIntStateOf(0) }
    val items = listOf("Home", "All To-Dos")
    val icons = listOf(R.drawable.home_svgrepo_com, R.drawable.list_svgrepo_com)

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.graphicsLayer(shadowElevation = 100f)
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(icons[index]),
                        contentDescription = item,
                        tint = if (selectedItem == index) MaterialTheme.colorScheme.secondary else LocalContentColor.current,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(item) },
                selected = selectedItem == index,
                onClick = {
                    selectedItem = index
                    onClicked(selectedItem)
                }
            )
        }
    }
}






@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun DatePickerPreview() {
    DatePickerComposable(
        datePickerState = rememberDatePickerState(),
        onButtonClick = {}
    )
}


@Preview(showBackground = true)
@Composable
fun ToDoListItemPreview() {
    ToDoListItem(
        toDo = Task(1, "Preview task", "This is the task shown in this composable preview", "2025-08-22", false),
        onCheckedChange = { task, completed ->

        },
        onDeleteClick = {},
        onEditClick = {}
    )
}


@Preview(showBackground = true)
@Composable
fun CurrentDayToDoListPreview() {
    CurrentDayToDoList(
        toDos = previewList,
        onFabClick = {},
        onCheckedChange = { task, completed ->

        },
        onDeleteClick = {},
        onEditClick = {}
    )
}


@Preview(showBackground = true)
@Composable
fun CurrentDateComposablePreview() {
    CurrentDateComposable()
}


@Preview(showBackground = true)
@Composable
fun BottomNavComposablePreview() {
    BottomNavComposable({})
}


@Preview(showBackground = true)
@Composable
fun TopBarComposablePreview() {
    TopBarComposable("X")
}


@Preview(showBackground = true)
@Composable
fun TasksProgressComposablePreview() {
    TasksProgressComposable(
        50,
        ""
    )
}