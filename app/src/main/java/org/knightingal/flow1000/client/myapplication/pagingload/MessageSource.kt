package org.knightingal.flow1000.client.myapplication.pagingload

import androidx.paging.PagingSource
import androidx.paging.PagingState

class ExampleBackendService {
  data class SearchResponse(val users: List<Message>)

  suspend fun searchUsers(query: String, page: Int): SearchResponse {
    // Simulate a network request to fetch users based on the query and page number.
    // Replace this with your actual backend API call.
    val users = List(20) { index ->
      Message(id = (page - 1) * 20 + index, text = "User ${(page - 1) * 20 + index} for query '$query'")
    }
    return SearchResponse(users)
  }
}

class ExamplePagingSource(
  val backend: ExampleBackendService,
  val query: String
) : PagingSource<Int, Message>() {
  init {
    // The data source is expected to be immutable.
    // Invalidate PagingSource if data source
    // has updated.
//    backend.addDatabaseOnChangedListener {
//      invalidate()
//    }
  }

  override suspend fun load(
    params: LoadParams<Int>
  ): LoadResult<Int, Message> {
    try {
      // Start refresh at page 1 if undefined.
      val nextPageNumber = params.key ?: 1
      val response = backend.searchUsers(query, nextPageNumber)
      return LoadResult.Page(
        data = response.users,
        prevKey = null, // Only paging forward.
        nextKey = nextPageNumber + 1
      )
    } catch (e: Exception) {
      // Handle errors in this block and return LoadResult.Error for
      // expected errors (such as a network failure).
      // ...
      return LoadResult.Error(e)
    }
  }

  override fun getRefreshKey(state: PagingState<Int, Message>): Int? {
    // Try to find the page key of the closest page to anchorPosition from
    // either the prevKey or the nextKey; you need to handle nullability
    // here.
    //  * prevKey == null -> anchorPage is the first page.
    //  * nextKey == null -> anchorPage is the last page.
    //  * both prevKey and nextKey are null -> anchorPage is the
    //    initial page, so return null.
    return state.anchorPosition?.let { anchorPosition ->
      val anchorPage = state.closestPageToPosition(anchorPosition)
      anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
    }
  }
}