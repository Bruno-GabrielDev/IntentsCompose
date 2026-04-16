package br.edu.ifsp.scl.sc3044122.intentscompose

import android.Manifest.permission.CALL_PHONE
import android.content.Intent
import android.content.Intent.ACTION_CALL
import android.content.Intent.ACTION_DIAL
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import android.widget.Toast

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                IntentsApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntentsApp() {
    val context = LocalContext.current
    var parameter by remember { mutableStateOf("Not set yet!!!") }
    var menuExpanded by remember { mutableStateOf(false) }

    val parameterLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data?.getStringExtra("EXTRA_PARAMETER")?.let {
                parameter = it
            }
        }
    }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val callIntent = Intent(ACTION_CALL).apply {
                data = Uri.parse("tel:$parameter")
            }
            context.startActivity(callIntent)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Intents", fontSize = 18.sp)
                        Text(text = "MainActivity", fontSize = 12.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(context, ParameterActivity::class.java).apply {
                            putExtra("EXTRA_PARAMETER", parameter)
                        }
                        parameterLauncher.launch(intent)
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Set parameter")
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Text("⋮", fontSize = 22.sp, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Open URL in Web Browser") },
                                onClick = {
                                    menuExpanded = false
                                    try {
                                        val uri = Uri.parse(parameter)
                                        if (uri.scheme == "http" || uri.scheme == "https") {
                                            val intent = Intent(Intent.ACTION_VIEW, uri)
                                            context.startActivity(intent)
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Digite uma URL válida (ex: https://google.com)",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "URL inválida!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Dial the phone number") },
                                onClick = {
                                    menuExpanded = false
                                    val intent = Intent(ACTION_DIAL).apply {
                                        data = Uri.parse("tel:$parameter")
                                    }
                                    context.startActivity(intent)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Call the phone number") },
                                onClick = {
                                    menuExpanded = false
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                        if (ContextCompat.checkSelfPermission(context, CALL_PHONE) == PERMISSION_GRANTED) {
                                            val intent = Intent(ACTION_CALL).apply {
                                                data = Uri.parse("tel:$parameter")
                                            }
                                            context.startActivity(intent)
                                        } else {
                                            callPermissionLauncher.launch(CALL_PHONE)
                                        }
                                    } else {
                                        val intent = Intent(ACTION_CALL).apply {
                                            data = Uri.parse("tel:$parameter")
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = parameter,
                fontSize = 24.sp
            )
        }
    }
}