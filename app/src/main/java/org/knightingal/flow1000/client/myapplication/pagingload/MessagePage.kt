package org.knightingal.flow1000.client.myapplication.pagingload

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlinx.coroutines.flow.Flow

data class Message(val id: Int, val text: String)

@Composable
fun MessageScreen(viewModel: MessageViewModel = viewModel()) {
  val messageFlow = viewModel.userPagingFlow

  MessageList(flow = messageFlow)
}

@Composable
fun MessageList(flow: Flow<PagingData<Message>>) {
  val lazyPagingItems = flow.collectAsLazyPagingItems()

  LazyColumn {
    items(
      lazyPagingItems.itemCount,
      key = lazyPagingItems.itemKey { it.id }
    ) { index ->
      val message = lazyPagingItems[index]
      if (message != null) {
        MessageRow(message)
      } else {
        MessagePlaceholder()
      }
    }
  }
}

@Composable
fun MessageRow(message: Message) {
  // Display the message content
  Text(text = "${message.id}: ${message.text}")
}

@Composable
fun MessagePlaceholder() {
  // Display a placeholder for loading messages
  Text(text = "Loading...")
}