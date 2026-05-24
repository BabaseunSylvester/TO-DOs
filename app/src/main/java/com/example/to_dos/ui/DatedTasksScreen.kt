package com.example.to_dos.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.to_dos.R
import com.example.to_dos.data.Task
import com.example.to_dos.data.previewList
import com.example.to_dos.extras.toCurrentTimeZoneString
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatedTasksScreen(
    toDos: List<Task>,
    progress: Int,
    onAddToTodayClick: (String, String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.toFloat() / 100f,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
        label = "progressAnimation"
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    TopBarComposable(
                        if (toDos.isEmpty()) "No Tasks" 
                        else toDos[0].date.take(10) // Show date portion
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
            ) {
                items(toDos.reversed(), key = { it.id }) { task ->
                    DatedToDoListItem(
                        toDo = task,
                        onAddToTodayClick = onAddToTodayClick
                    )
                }
            }
        }
    }
}

@Composable
fun DatedToDoListItem(
    toDo: Task,
    onAddToTodayClick: (String, String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var menuState by rememberSaveable { mutableStateOf(false) }
    var expandState by rememberSaveable { mutableStateOf(false) }
    val checked = toDo.completed

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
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
                    onCheckedChange = null,
                    enabled = false
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { expandState = !expandState },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = toDo.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (checked) Color.Gray else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                        fontWeight = FontWeight.Medium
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
                            text = { Text("Add to Today") },
                            onClick = {
                                val todayStr = LocalDateTime.now(ZoneId.systemDefault()).toCurrentTimeZoneString().substring(0, 10)
                                if (toDo.date.substring(0, 10) != todayStr) {
                                    onAddToTodayClick(toDo.name, toDo.detail, toDo.scheduleTime, toDo.remind)
                                    Toast.makeText(context, "Task added to today", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Already a task for today", Toast.LENGTH_SHORT).show()
                                }
                                menuState = false
                            },
                            leadingIcon = {
                                Icon(
                                    painterResource(R.drawable.icons8_restart_50), 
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

@Preview(showBackground = true)
@Composable
fun DatedTasksScreenPreview() {
    DatedTasksScreen(
        toDos = previewList,
        progress = 50,
        onAddToTodayClick = { _, _, _, _ -> }
    )
}
