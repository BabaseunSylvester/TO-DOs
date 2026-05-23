package com.example.to_dos.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.to_dos.R
import com.example.to_dos.data.Task
import com.example.to_dos.data.previewList
import com.example.to_dos.extras.toCurrentTimeZoneString
import com.example.to_dos.extras.toFormattedDateString
import java.time.LocalDateTime
import java.time.ZoneId


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatedTasksScreen(
    toDos: List<Task>,
    progress: Int,
    onAddToTodayClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.toFloat()/100,
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
    )


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { TopBarComposable(if (toDos.isEmpty()) "No Tasks" else toDos[0].date) },
                //colors = TopAppBarDefaults.topAppBarColors(Color(0xFFCCC2DC)),
                modifier = modifier.graphicsLayer(shadowElevation = 10f)
            )
        }
    ) {
        Column(
            modifier = Modifier.padding(it)
        ) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.height(8.dp).fillMaxWidth()
            )

            DatedToDoList(
                toDos = toDos,
                onAddToTodayClick = { title, detail ->
                    onAddToTodayClick(title, detail)
                }
            )
        }
    }
}




@Composable
fun DatedToDoList(
    toDos: List<Task>,
    onAddToTodayClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column {
        LazyColumn {
            items(toDos.reversed()) {
                DatedToDoListItem(
                    toDo = it,
                    onAddToTodayClick = { title, detail ->
                        onAddToTodayClick(title, detail)
                    }
                )
            }
        }
    }
}



@Composable
fun DatedToDoListItem(
    toDo: Task,
    onAddToTodayClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var menuState by rememberSaveable { mutableStateOf(false) }
    var expandState by rememberSaveable { mutableStateOf(false) }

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
        ) {
            Checkbox(
                checked = toDo.completed,
                onCheckedChange = {},
                enabled = false
            )

            Row(modifier = Modifier
                .weight(0.5f)
                .clickable {
                    expandState = !expandState
                }
            ) {
                Text(
                    text = toDo.name,
                    fontSize = 20.sp,
                    color = if (toDo.completed) Color.Gray else Color.Unspecified,
                    textDecoration = if (toDo.completed) TextDecoration.LineThrough else TextDecoration.None,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.weight(1f))
            }

            IconButton(
                onClick = { expandState = !expandState }
            ) {
                Icon(
                    painter = if (expandState) painterResource(R.drawable.icons8_collapse_arrow_50) else painterResource(R.drawable.icons8_expand_arrow_50),
                    contentDescription = null,
                    tint = if (toDo.completed) Color.Gray else LocalContentColor.current,
                    modifier = Modifier.size(28.dp)
                )
            }

            IconButton(
                onClick = { menuState = !menuState }
            ) {
                Icon(
                    painter = painterResource(R.drawable.icons8_menu_vertical_50),
                    contentDescription = null,
                    tint = if (toDo.completed) Color.Gray else LocalContentColor.current,
                    modifier = Modifier.size(28.dp)
                )
            }

            DropdownMenu(
                expanded = menuState,
                onDismissRequest = {menuState = false},
                offset = DpOffset(x = 500000.dp, y = 0.dp),
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                DropdownMenuItem(
                    text = {Text("Add to Today")},
                    onClick = {
                        if (toDo.date != LocalDateTime.now(ZoneId.systemDefault()).toCurrentTimeZoneString()) {
                            onAddToTodayClick(toDo.name, toDo.detail)
                            Toast.makeText(context, "Task added successfully", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Task already exists for today", Toast.LENGTH_SHORT).show()
                        }
                        menuState = false
                    },
                    leadingIcon = {Icon(painterResource(R.drawable.icons8_restart_50), null)}
                )
            }
        }

        AnimatedVisibility(expandState) {
            Text(
                text = toDo.detail,
                textAlign = TextAlign.Center,
                color = if (toDo.completed) Color.Gray else Color.Unspecified,
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
            )
        }




        HorizontalDivider()

    }




}







@Preview(showBackground = true)
@Composable
fun DatedToDoListPreview() {
    DatedToDoList(
        previewList,
        {title, detail -> }
    )
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DatedTasksScreenPreview() {
    DatedTasksScreen(
        previewList,
        50,
        {title, detail -> }
    )
}