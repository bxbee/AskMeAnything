package com.example.askmeanything.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.askmeanything.Constants
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    val messages = mutableStateListOf<String>()
    var sending by mutableStateOf(false)
        private set

    private val chat by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(Constants.modelName)
            .startChat()
    }

    fun sendMessage(question: String) {
        val text = question.trim()
        if (text.isEmpty() || sending) return

        messages.add("You: $text")
        sending = true
        viewModelScope.launch {
            try {
                val reply = chat.sendMessage(text).text
                messages.add(reply ?: "No answer received. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalStateException) {
                messages.add("Check app/google-services.json and your Firebase AI setup.")
            } catch (e: Exception) {
                messages.add("Could not get an answer. Check your connection and Firebase AI setup.")
            } finally {
                sending = false
            }
        }
    }
}
