package br.edu.ifsp.scl.sc3044122.intentscompose

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class ParameterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val receivedParameter = intent.getStringExtra("EXTRA_PARAMETER") ?: ""
        setContent {
            MaterialTheme {
                ParameterScreen(initialParameter = receivedParameter)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParameterScreen(initialParameter: String) {
    val context = LocalContext.current
    var parameter by remember { mutableStateOf(initialParameter) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Intents", fontSize = 18.sp)
                        Text(text = "ParameterActivity", fontSize = 12.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = parameter,
                onValueChange = { parameter = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 24.sp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val returnIntent = Intent().apply {
                        putExtra("EXTRA_PARAMETER", parameter)
                    }
                    (context as Activity).setResult(Activity.RESULT_OK, returnIntent)
                    context.finish()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save and quit")
            }
        }
    }
}