package org.knightingal.flow1000.client.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import org.knightingal.flow1000.client.myapplication.onlineSectionGrid.Page
import org.knightingal.flow1000.client.myapplication.pagingload.MessageScreen
import org.knightingal.flow1000.client.myapplication.ui.theme.Flow1000clientTheme


class TabMainActivity : ComponentActivity() {
  data object Flow1000Home
  data object Flow1000Settings

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent {
      Flow1000clientTheme {
        NavigationTab(modifier = Modifier.fillMaxSize())
      }
    }
  }

  @Composable
  fun NavigationTab(
    modifier: Modifier = Modifier,
  ) {
    val backStack = remember { mutableStateListOf<Any>(Flow1000Home) }
    SharedTransitionLayout {
      NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
          when (key) {
            is Flow1000Home -> NavEntry(key) {
              TabMainScreen(
                backStack = backStack,
                sharedTransitionScope = this@SharedTransitionLayout,
                animatedContentScope = LocalNavAnimatedContentScope.current
              ).MainScreen(
                modifier = modifier,
              )
            }
            is Flow1000Settings -> NavEntry(key) {
              MessageScreen()
            }
            is ExistSectionGridPage.ExistAlbumCoverScreenRoute -> NavEntry(key) {
              ExistSectionGridPage(
                backStack = backStack,
                sharedTransitionScope = this@SharedTransitionLayout,
                animatedContentScope = LocalNavAnimatedContentScope.current
              ).ExistAlbumCoverScreen(
                album = key.album
              )
            }

            is SectionImageListPage.SectionImageListScreenRoute -> NavEntry(key) {
              SectionImageListPage(
                sharedTransitionScope = this@SharedTransitionLayout,
                animatedContentScope = LocalNavAnimatedContentScope.current
              ).SectionImageListScreen(
                sectionName = key.sectionName,
                sectionId = key.sectionId
              )
            }

            is Page.OnlineSectionGridScreenRoute -> NavEntry(key) {
              Page(
                backStack = backStack,
                sharedTransitionScope = this@SharedTransitionLayout,
                animatedContentScope = LocalNavAnimatedContentScope.current
              ).OnlineSectionGridScreen(
                albumConfig = key.albumConfig
              )
            }

            is OnlineSectionImageListPage.OnlineSectionImageListScreenRoute -> NavEntry(key) {
              OnlineSectionImageListPage(
                sharedTransitionScope = this@SharedTransitionLayout,
                animatedContentScope = LocalNavAnimatedContentScope.current
              ).SectionImageListScreen(
                name = key.sectionName,
                id = key.sectionId,
                albumConfig = key.albumConfig
              )
            }

            else -> NavEntry(key) {
              Text("Unknown route: $key")
            }
          }
        }
      )
    }
  }

  enum class Destination(
    val label: String,
  ) {
    ALL("All"),
    Exist("Exist"),
    Pending("Pending"),
  }
}