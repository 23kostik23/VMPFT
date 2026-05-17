package com.example.myapplication

import android.R
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.UserDictionary
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme
import java.io.File
import java.util.Scanner

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    //CalculatorScreen(modifier = Modifier.padding(innerPadding))
                    //WordleGameScreen(modifier = Modifier.padding(innerPadding))
                    CalcWordsInFile(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var result by remember { mutableStateOf<Int?>(null) }
    val a = rememberTextFieldState()
    val b = rememberTextFieldState()
    Column(modifier = modifier) {
        OutlinedTextField(
            state = a,
            label = { Text("Value 1") },
        )

        OutlinedTextField(
            state = b,
            label = { Text("Value 2") }
        )

        Button(
            onClick = {
                val a1 = a.text.toString().toIntOrNull() ?: 0
                val b1 = b.text.toString().toIntOrNull() ?: 0
                result = a1 + b1;
            }
        ) {
            Text("Додати")
        }

        result?.let { calculatedResult ->
            Text(
                text = "Результат: $calculatedResult",
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
fun CalcWordsInFile(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var fileName by remember { mutableStateOf<String?>(null) }
    var wordCount by remember { mutableStateOf<Int?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            fileName = selectedUri.lastPathSegment

            wordCount = countWordsInFile(context, selectedUri)
        }
    }

    Column(modifier = modifier) {
        Button(onClick = { filePickerLauncher.launch("text/plain") }) {
            Text("Выбрать файл")
        }

        fileName?.let { Text("Файл: $it") }
        wordCount?.let { Text("Слов: $it") }
    }
}

fun countWordsInFile(context: Context, uri: Uri) : Int {
    var resValue = 0

    try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->

            val scanner = Scanner(inputStream)

            while (scanner.hasNext()) {
                scanner.next()
                resValue++
            }

            scanner.close()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    return resValue
}