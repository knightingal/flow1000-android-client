package org.knightingal.flow1000.client.myapplication.pagingload

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow

class MessageViewModel(
  private val backend: ExampleBackendService = ExampleBackendService(),
  private val query: String = "default query"
) : ViewModel() {

  val userPagingFlow: Flow<PagingData<Message>> = Pager(
    config = PagingConfig(
      pageSize = 60,
      // Load 3 pages initially so the user can scroll immediately without
      // hitting a loading state.
      initialLoadSize = 60,
      // Fetch the next page far enough ahead of the scroll position to
      // avoid visible pauses.
      prefetchDistance = 60,
      enablePlaceholders = true
    ),
    initialKey = 1,
    pagingSourceFactory = {
      ExamplePagingSource(backend, query)
    }
  )
    .flow
    .cachedIn(viewModelScope)
}
