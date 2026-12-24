package org.knightingal.flow1000.client.myapplication.onlinesectiongrid

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.google.gson.Gson
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import org.knightingal.flow1000.client.beans.PicSectionBean
import org.knightingal.flow1000.client.myapplication.pagingload.Message
import org.knightingal.flow1000.client.util.EnvArgs.Companion.PROTOCOL_PREFIX
import org.knightingal.flow1000.client.util.EnvArgs.Companion.SERVER_IP
import org.knightingal.flow1000.client.util.EnvArgs.Companion.SERVER_PORT

class Source(
  val backend: SectionBackendService,
  val query: String
) : PagingSource<Int, Message>() {

  override suspend fun load(
    params: LoadParams<Int>
  ): LoadResult<Int, Message> {
    try {
      // Start refresh at page 1 if undefined.
      val nextPageNumber = params.key ?: 1
      Log.d("ExamplePagingSource", "Loading page: $nextPageNumber for query: $query, load size: ${params.loadSize}")
      val response = backend.searchSection(query, nextPageNumber, params.loadSize)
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

class SectionBackendService {
  data class SearchResponse(val users: List<Message>, val totalCount: Long)
  data class PageableSectionResponse(val content: List<PicSectionBean>, val totalElements: Long)

  suspend fun searchSection(album: String, page: Int, loadSize: Int): SearchResponse {
    Log.d("SectionBackendService", "Fetching section for album: $album, page: $page, load size: $loadSize")
    val stringUrl = "${PROTOCOL_PREFIX}//${SERVER_IP}:${SERVER_PORT}/local1000/picIndexAjax?album=$album&page=$page&pageSize=$loadSize"
    val client = HttpClient(CIO)
    val response: String = client.get(stringUrl).body()
    val sectionResponse = Gson().fromJson(response, PageableSectionResponse::class.java)
    val sectionList = sectionResponse.content.map { Message(it.id.toInt(), it.name) }.toList()
    return SearchResponse(sectionList, sectionResponse.totalElements)
  }
}
