package com.example.to_dos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.to_dos.R
import com.example.to_dos.data.Task
import com.example.to_dos.data.previewList
import com.example.to_dos.extras.toFormattedDateString
import java.time.LocalDateTime
import java.time.ZoneId

@Composable
fun CurrentDateComposable(
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = LocalDateTime.now(ZoneId.systemDefault()).toFormattedDateString(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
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
        targetValue = progress.toFloat() / 100f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "progressAnimation"
    )

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Todos for today",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            CurrentDateComposable()

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.labelSmall
                )

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .height(12.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                )

                Text(
                    text = tasksCount,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun CurrentDayToDoList(
    toDos: List<Task>,
    onCheckedChange: (Task, Boolean) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onEditClick: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        toDos.forEach { toDo ->
            ToDoListItem(
                toDo = toDo,
                onCheckedChange = onCheckedChange,
                onDeleteClick = onDeleteClick,
                onEditClick = onEditClick
            )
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
    val pressed by mutableInteractionSource.collectIsPressedAsState()
    val elevation by animateDpAsState(
        targetValue = if (pressed) 8.dp else 2.dp,
        label = "elevation"
    )

    val checked = toDo.completed

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) MaterialTheme.colorScheme.surface.copy(alpha = 0.6f) 
                             else MaterialTheme.colorScheme.surface
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { onCheckedChange(toDo, it) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = MaterialTheme.colorScheme.outline
                    )
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = mutableInteractionSource,
                            indication = null
                        ) {
                            expandState = !expandState
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = toDo.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        color = if (checked) Color.Gray else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
                    )
                }

                IconButton(onClick = { expandState = !expandState }) {
                    Icon(
                        painter = painterResource(
                            if (expandState) R.drawable.icons8_collapse_arrow_50 
                            else R.drawable.icons8_expand_arrow_50
                        ),
                        contentDescription = if (expandState) "Collapse" else "Expand",
                        tint = if (checked) Color.Gray else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box {
                    IconButton(onClick = { menuState = true }) {
                        Icon(
                            painter = painterResource(R.drawable.icons8_menu_vertical_50),
                            contentDescription = "Options",
                            tint = if (checked) Color.Gray else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuState,
                        onDismissRequest = { menuState = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = {
                                onEditClick(toDo)
                                menuState = false
                            },
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.icons8_edit_property_50),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = {
                                onDeleteClick(toDo.id)
                                menuState = false
                            },
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.icons8_delete_trash_50),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(expandState) {
                Text(
                    text = toDo.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (checked) Color.Gray else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(start = 48.dp, end = 8.dp, bottom = 8.dp)
                        .fillMaxWidth()
                )
            }
        }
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
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Select a day to show its todos!",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Light
        )

        OutlinedButton(
            onClick = onButtonClick,
            modifier = Modifier.padding(top = 16.dp)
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
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = topBarTitle,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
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
        tonalElevation = 8.dp,
        modifier = modifier
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(icons[index]),
                        contentDescription = item,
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
        toDo = Task(1, "Preview task", "This is the task shown in this composable preview", "2025-08-22", "", "", remind = false, completed = false),
        onCheckedChange = { _, _ -> },
        onDeleteClick = {},
        onEditClick = {}
    )
}

@Preview(showBackground = true)
@Composable
fun CurrentDayToDoListPreview() {
    CurrentDayToDoList(
        toDos = previewList,
        onCheckedChange = { _, _ -> },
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
    TopBarComposable("Home")
}

@Preview(showBackground = true)
@Composable
fun TasksProgressComposablePreview() {
    TasksProgressComposable(
        50,
        "10"
    )
}
