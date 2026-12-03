/**
 * Copyright (C) 2026 Knightingal
 */
package org.knightingal.flow1000.client.myapplication

import android.annotation.SuppressLint
import android.os.Environment
import android.util.Log
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlexAlignSelf
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.fastFold
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.util.fastMap
import coil3.compose.AsyncImage
import kotlinx.serialization.Serializable
import org.knightingal.flow1000.client.R
import org.knightingal.flow1000.client.myapplication.ui.theme.Flow1000clientTheme
import org.knightingal.flow1000.client.util.EnvArgs.Companion.PROTOCOL_PREFIX
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

interface CardCover<T> {
  val width: Int
  val height: Int
  val coverUri: T
  val name: String
}

@Composable
fun AlbumCoverCard(
  albumCover: CardCover<*>,
  sharedTransitionScope: SharedTransitionScope? = null,
  animatedContentScope: AnimatedContentScope? = null,
  appendContent: @Composable () -> Unit = {},
  edit: Boolean = false,
  sharedKey: String? = null,
  onClick: () -> Unit = {},
) {
  val modifier = if (sharedTransitionScope != null && sharedKey != null) {
    with(sharedTransitionScope) {
      Modifier.sharedBounds(
        sharedContentState = sharedTransitionScope.rememberSharedContentState(sharedKey),
        animatedVisibilityScope = animatedContentScope!!,
        enter = fadeIn(),
        exit = fadeOut(),
      )
    }
  } else {
    Modifier
  }

  Card(
    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
    colors = CardColors(
      contentColor = MaterialTheme.colorScheme.onSurface,
      containerColor = MaterialTheme.colorScheme.surface,
      disabledContainerColor = Color.LightGray,
      disabledContentColor = Color.LightGray,
    ), modifier = modifier
      .fillMaxWidth()
      .wrapContentSize(),
    onClick = onClick
  ) {
    ImageContentInCard(albumCover)
    if (edit) {
      OutlinedTextField(
        readOnly = true,
        colors = TextFieldDefaults.colors(
          errorIndicatorColor = Color.Transparent,
          focusedIndicatorColor = Color.Transparent,
          unfocusedIndicatorColor = Color.Transparent,
          disabledIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth(),
        value = albumCover.name,
        onValueChange = {}
      )
    } else {
      Text(albumCover.name, modifier = Modifier.padding(16.dp))
    }
    appendContent()
  }
}

@Composable
fun ImageContentInCard(
  cardCover: CardCover<*>,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(
        ratio = cardCover.width.toFloat()
            / cardCover.height.toFloat()
      )
  ) {
    if (cardCover.coverUri is Int) {
      Image(
        modifier = Modifier.fillMaxSize(),
        painter = painterResource(cardCover.coverUri as Int),
        contentDescription = null,
      )
    } else if (cardCover.coverUri is String) {
      val coverUri = cardCover.coverUri as String
      if (coverUri.startsWith("${PROTOCOL_PREFIX}//")) {
        AsyncImage(
          modifier = Modifier.fillMaxSize(),
          model = coverUri,
          contentDescription = null,
        )

      } else {
        val imageFile = File(
          LocalContext.current.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
          coverUri
        )
        AsyncImage(
          modifier = Modifier.fillMaxSize(),
          model = imageFile,
          contentDescription = null,
        )
      }
    }
  }
}

@Composable
@Preview
fun AlbumCoverCardEditPreview() {
  Flow1000clientTheme {
    AlbumCoverCard(
      albumCover = object : CardCover<Int> {
        override val width: Int
          get() = 640
        override val height: Int
          get() = 426
        override val coverUri: Int
          get() = R.drawable.fc6_nightly_wind_down
        override val name: String
          get() = "EditAI20220605211354"
      },
      edit = true
    )
  }
}

@Serializable
class SectionCover(
  override val name: String,
  val coverWidth: Int,
  val coverHeight: Int,
  val cover: String,
) : CardCover<String> {
  override val width: Int = coverWidth
  override val height: Int = coverHeight
  override val coverUri: String = "/${name}/${cover}"
}

@Serializable
class ExistAlbumCover(
  override val name: String,
  val coverWidth: Int,
  val coverHeight: Int,
  val cover: String,
) : CardCover<String> {
  override val width: Int = coverWidth
  override val height: Int = coverHeight
//  override val coverUri: String = "/${name}/${cover}"
  override val coverUri: String
    get() = cover
}

class OnlineAlbumCover(
  override val name: String,
  coverWidth: Int,
  coverHeight: Int,
  override val coverUri: String,
) : CardCover<String> {
  override val width: Int = coverWidth
  override val height: Int = coverHeight
}

@Composable
fun PendingItem(text: String, process: Int, total: Int) {
  FlexBox(Modifier.fillMaxWidth().padding(8.dp), config = {
    gap(8.dp)
  }) {
    Text(
      text = text,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.flex {
        shrink(1f)
        grow(1f)
        alignSelf (FlexAlignSelf.Center)
      }
    )
    CircularProgressIndicator(
      progress = {process.toFloat() / total.toFloat()} ,
      modifier = Modifier.flex {
        grow(0f)
        shrink(0f)
      }.size(24.dp)
    )
  }
}

@ExperimentalMaterial3Api
@Composable
fun PrimaryTabRowExt(
  selectedTabIndex: Int,
  targetIndex: Int,
  pageOffsetFraction: Float = 0f,
  @SuppressLint("ModifierParameter")
  modifier: Modifier = Modifier,
  containerColor: Color = TabRowDefaults.primaryContainerColor,
  contentColor: Color = TabRowDefaults.primaryContentColor,
  indicator: @Composable TabIndicatorScopeExt.() -> Unit = {
    TabRowDefaults.PrimaryIndicator(
      modifier = Modifier.tabIndicatorOffset(selectedTabIndex, pageOffsetFraction, matchContentSize = true),
      width = Dp.Unspecified,
    )
  },
  divider: @Composable () -> Unit = @Composable { HorizontalDivider() },
  tabs: @Composable () -> Unit
) {
  TabRowImplExt(modifier, containerColor, contentColor, indicator, divider, tabs)
}

internal interface TabPositionsHolder {
  fun setTabPositions(positions: List<TabPositionExt>)
}

internal class TabIndicatorOffsetNode(
  var tabPositionsState: State<List<TabPositionExt>>,
  var selectedTabIndex: Int,
  var pageOffsetFraction: Float,
  var followContentSize: Boolean
) : Modifier.Node(), LayoutModifierNode {

  override fun MeasureScope.measure(
    measurable: Measurable,
    constraints: Constraints
  ): MeasureResult {
    val positions = tabPositionsState.value
    if (positions.isEmpty()) {
      return layout(0, 0) {}
    }
    val progress: Float = (selectedTabIndex + pageOffsetFraction).coerceIn(0f, positions.lastIndex.toFloat())
    val leftTabIndex = progress.toInt()
    val rightTabIndex = minOf(leftTabIndex + 1, positions.lastIndex)
    val fraction: Float = progress - leftTabIndex

    val start = positions[leftTabIndex]
    val end = positions[rightTabIndex]

    val leftFraction: Float = 1 - cos(fraction * Math.PI / 2).toFloat()
    val rightFraction: Float = sin(fraction * Math.PI / 2).toFloat()

    val startLeft = start.indicatorLeft()
    val endLeft = end.indicatorLeft()
    val startRight = startLeft + start.indicatorWidth()
    val endRight = endLeft + end.indicatorWidth()

    val leftPx = lerp(startLeft, endLeft, leftFraction).roundToPx()
    val rightPx = lerp(startRight, endRight, rightFraction).roundToPx()
    val widthPx = (rightPx - leftPx).coerceAtLeast(0)

    val placeable = measurable.measure(
      constraints.copy(minWidth = widthPx, maxWidth = widthPx)
    )

    val result = layout(
      width = constraints.maxWidth,
      height = placeable.height,
    ) {
      placeable.place(leftPx, 0)
    }
    return result
  }
}

internal data class TabIndicatorModifier(
  val tabPositionsState: State<List<TabPositionExt>>,
  val selectedTabIndex: Int,
  val pageOffsetFraction: Float,
  val followContentSize: Boolean,
) : ModifierNodeElement<TabIndicatorOffsetNode>() {

  override fun create(): TabIndicatorOffsetNode {
    return TabIndicatorOffsetNode(
      tabPositionsState = tabPositionsState,
      selectedTabIndex = selectedTabIndex,
      pageOffsetFraction = pageOffsetFraction,
      followContentSize = followContentSize,
    )
  }

  override fun update(node: TabIndicatorOffsetNode) {
    node.tabPositionsState = tabPositionsState
    node.selectedTabIndex = selectedTabIndex
    node.pageOffsetFraction = pageOffsetFraction
    node.followContentSize = followContentSize
  }

  override fun InspectorInfo.inspectableProperties() {
    // Show nothing in the inspector.
  }
}

@Immutable
class TabPositionExt internal constructor(val left: Dp, val width: Dp, val contentWidth: Dp) {

  fun indicatorLeft(): Dp = left + (width - contentWidth) / 2

  fun indicatorWidth(): Dp = contentWidth

  val right: Dp
    get() = left + width

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is TabPositionExt) return false

    if (left != other.left) return false
    if (width != other.width) return false
    if (contentWidth != other.contentWidth) return false

    return true
  }

  override fun hashCode(): Int {
    var result = left.hashCode()
    result = 31 * result + width.hashCode()
    result = 31 * result + contentWidth.hashCode()
    return result
  }

  override fun toString(): String {
    return "TabPositionExt(left=$left, right=$right, width=$width, contentWidth=$contentWidth)"
  }
}

@ExperimentalMaterial3Api
interface TabIndicatorScopeExt {

  /**
   * A layout modifier that provides tab positions, this can be used to animate and layout a
   * TabIndicator depending on size, position, and content size of each Tab.
   */
  fun Modifier.tabIndicatorLayout(
    measure:
    MeasureScope.(
      Measurable,
      Constraints,
      List<TabPositionExt>,
    ) -> MeasureResult
  ): Modifier

  /**
   * A Modifier that follows the default offset and animation
   *
   * @param selectedTabIndex the index of the current selected tab
   * @param matchContentSize this modifier can also animate the width of the indicator \ to match
   *   the content size of the tab.
   */
  fun Modifier.tabIndicatorOffset(
    selectedTabIndex: Int,
    pageOffsetFraction: Float,
    matchContentSize: Boolean = false
  ): Modifier
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabRowImplExt(
  modifier: Modifier,
  containerColor: Color,
  contentColor: Color,
  indicator: @Composable TabIndicatorScopeExt.() -> Unit,
  divider: @Composable () -> Unit,
  tabs: @Composable () -> Unit
) {
  Surface(
    modifier = modifier.selectableGroup(),
    color = containerColor,
    contentColor = contentColor
  ) {
    val scope = remember {
      object : TabIndicatorScopeExt, TabPositionsHolder {

        val tabPositions = mutableStateOf<(List<TabPositionExt>)>(listOf())

        override fun Modifier.tabIndicatorLayout(
          measure: MeasureScope.(
            Measurable,
            Constraints,
            List<TabPositionExt>,
          ) -> MeasureResult
        ): Modifier =
          this.layout { measurable: Measurable, constraints: Constraints ->
            measure(
              measurable,
              constraints,
              tabPositions.value,
            )
          }

        override fun Modifier.tabIndicatorOffset(
          selectedTabIndex: Int,
          pageOffsetFraction: Float,
          matchContentSize: Boolean
        ): Modifier =
          this.then(
            TabIndicatorModifier(tabPositions, selectedTabIndex, pageOffsetFraction, matchContentSize)
          )

        override fun setTabPositions(positions: List<TabPositionExt>) {
          tabPositions.value = positions
        }
      }
    }

    Layout(
      modifier = Modifier.fillMaxWidth(),
      contents =
        listOf(
          tabs,
          divider,
          { scope.indicator() },
        )
    ) { (tabMeasurables, dividerMeasurables, indicatorMeasurables), constraints ->
      val tabRowWidth = constraints.maxWidth
      val tabCount = tabMeasurables.size
      var tabWidth = 0
      if (tabCount > 0) {
        tabWidth = (tabRowWidth / tabCount)
      }
      val tabRowHeight =
        tabMeasurables.fastFold(initial = 0) { max, curr ->
          maxOf(curr.maxIntrinsicHeight(tabWidth), max)
        }

      scope.setTabPositions(
        List(tabCount) { index ->
          var contentWidth =
            minOf(tabMeasurables[index].maxIntrinsicWidth(tabRowHeight), tabWidth)
              .toDp()
          contentWidth -= HorizontalTextPadding * 2
          // Enforce minimum touch target of 24.dp
          val indicatorWidth = maxOf(contentWidth, 24.dp)

          TabPositionExt(tabWidth.toDp() * index, tabWidth.toDp(), indicatorWidth)
        }
      )

      val tabPlaceables =
        tabMeasurables.fastMap {
          it.measure(
            constraints.copy(
              minWidth = tabWidth,
              maxWidth = tabWidth,
              minHeight = tabRowHeight,
              maxHeight = tabRowHeight,
            )
          )
        }

      val dividerPlaceables =
        dividerMeasurables.fastMap { it.measure(constraints.copy(minHeight = 0)) }

      val indicatorWidth = tabWidth

      val indicatorPlaceables =
        indicatorMeasurables.fastMap {
          it.measure(
            constraints.copy(
              minWidth = indicatorWidth,
              maxWidth = indicatorWidth,
              minHeight = 0,
              maxHeight = tabRowHeight
            )
          )
        }

      layout(tabRowWidth, tabRowHeight) {
        tabPlaceables.fastForEachIndexed { index, placeable ->
          placeable.placeRelative(index * tabWidth, 0)
        }

        dividerPlaceables.fastForEach { placeable ->
          placeable.placeRelative(0, tabRowHeight - placeable.height)
        }
        Log.d("TabRowImplExt", "indicatorPlaceables.size: ${indicatorPlaceables.size}")

        indicatorPlaceables.fastForEach { it.placeRelative(0, tabRowHeight - it.height) }
      }
    }
  }
}

internal val HorizontalTextPadding = 16.dp
