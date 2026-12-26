package com.example.askmeanything.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChatPage(modifier: Modifier = Modifier, viewModel: ChatViewModel) {
    val listState = rememberLazyListState()
    val messages = viewModel.messages

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.scrollToItem(messages.lastIndex)
    }

    Column(modifier = modifier.fillMaxSize().imePadding()) {
        AppHeader()
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), state = listState) {
            items(messages) { message ->
                Text(text = message, modifier = Modifier.padding(12.dp))
            }
        }
        if (viewModel.sending) Text("Sending...", modifier = Modifier.padding(8.dp))
        MessageInput(viewModel.sending, viewModel::sendMessage)
    }
}

@Composable
fun MessageInput(sending: Boolean, onMessageSend: (String) -> Unit) {
    var message by rememberSaveable { mutableStateOf("") }

    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = message,
            onValueChange = { message = it },
            maxLines = 4
        )
        IconButton(
            enabled = message.isNotBlank() && !sending,
            onClick = {
                onMessageSend(message)
                message = ""
            }
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
        }
    }
}

@Composable
fun AppHeader() {
    Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary)) {
        Text(
            modifier = Modifier.padding(16.dp),
            text = "Ask Me Anything",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 22.sp
        )
    }
}
