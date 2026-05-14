package com.example.to_dos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.ImeOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.to_dos.data.previewList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateToDoScreen(
    title: String,
    detail: String,
    topBarTitle: String,
    onDone: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDetailChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { TopBarComposable(topBarTitle) },
                //colors = TopAppBarDefaults.topAppBarColors(Color(0xFFCCC2DC)),
                modifier = modifier.graphicsLayer(shadowElevation = 10f)
            )
        },
        bottomBar = {
            Button(
                onClick = { onDone() },
                enabled = title.isNotEmpty() || detail.isNotEmpty(),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text("Done")
            }
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { onTitleChange(it) },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 320.dp)
                    .padding(top = 36.dp)
            )

            OutlinedTextField(
                value = detail,
                onValueChange = { onDetailChange(it) },
                label = { Text("Task Detail") },
                modifier = Modifier
                    .height(180.dp)
                    .widthIn(min = 280.dp, max = 320.dp)
            )


        }
    }
}




@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateToDoScreenPreview() {
    CreateToDoScreen(
        title = "",
        detail = "",
        topBarTitle = "Create To-Do",
        onDone = {},
        onTitleChange = {},
        onDetailChange = {}
    )
}