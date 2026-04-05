package com.example.appchatgpt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appchatgpt.ui.theme.AppChatGPTTheme
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object ChatGPTService {
    private val apiKey = BuildConfig.OPENAI_API_KEY

    fun sendMessage(message: String, callback: (String) -> Unit) {
        // Simulate async response (in real app, call your API)
        Thread {
            Thread.sleep(1000) // simulate delay
            callback("Bot says: $message") // echo for testing
        }.start()
    }
}

suspend fun sendMessageAndGetResponse(message: String): String =
    suspendCancellableCoroutine { cont ->
        ChatGPTService.sendMessage(message) { respuesta ->
            cont.resume(respuesta)
        }
    }

data class Message(val text: String, val isUser: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // optional for full-screen UI
        setContent {
            AppChatGPTTheme {
                // Main chat screen
                ChatScreen()
            }
        }
    }
}

@Composable
fun ChatScreen() {
    // State for user input and messages
    var inputText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<Message>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(messages) { msg ->
                MessageBubble(msg)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escribe tu mensaje...") }
            )
            Button(onClick = {
                val userMessage = inputText.trim()
                if (userMessage.isNotEmpty()) {
                    // Add user message to list
                    messages = messages + Message(userMessage, true)
                    inputText = ""

                    // Launch coroutine to get ChatGPT response
                    LaunchedEffect(userMessage) {
                        try {
                            val response = sendMessageAndGetResponse(userMessage)
                            messages = messages + Message(response, false)
                        } catch (e: Exception) {
                            messages = messages + Message("Error: ${e.message}", false)
                        }
                    }
                }
            }) {
                Text("Enviar")
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message) {
    val bgColor = if (message.isUser) Color(0xFFDCF8C6) else Color(0xFFEAEAEA)
    val align = if (message.isUser) Arrangement.End else Arrangement.Start
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = align
    ) {
        Box(
            modifier = Modifier
                .background(bgColor, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Text(
                text = message.text,
                fontSize = 16.sp,
                fontWeight = if (message.isUser) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}