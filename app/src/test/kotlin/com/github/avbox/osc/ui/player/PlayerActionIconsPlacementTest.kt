package com.github.avbox.osc.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.avbox.osc.ui.ComposeTestActivity
import com.github.avbox.osc.R
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.osc.testing.TestApplication
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.math.abs

private class NoopPlacementActions : PlayerActions {
    override fun toggleControls() = Unit
    override fun keepControlsAlive() = Unit
    override fun onNextClicked() = Unit
    override fun onPreClicked() = Unit
    override fun onPlayPauseClicked() = Unit
    override fun onScaleClicked() = Unit
    override fun onScaleLongClicked() = Unit
    override fun onSpeedClicked() = Unit
    override fun onSpeedLongClicked() = Unit
    override fun onPlayerClicked() = Unit
    override fun onPlayerLongClicked() = Unit
    override fun onTimeStartClicked() = Unit
    override fun onTimeStartLongClicked() = Unit
    override fun onTimeEndClicked() = Unit
    override fun onTimeEndLongClicked() = Unit
    override fun onTimeResetClicked() = Unit
    override fun onEpisodeClicked() = Unit
    override fun onCastClicked() = Unit
    override fun onSubtitleClicked() = Unit
    override fun onAudioTrackClicked() = Unit
    override fun onVideoTrackClicked() = Unit
    override fun onDanmuSettingClicked() = Unit
    override fun onDanmuSettingLongClicked() = Unit
    override fun onDanmuSearchClicked() = Unit
    override fun onDanmuSearchLongClicked() = Unit
    override fun onRotateClicked() = Unit
    override fun onParamsClicked() = Unit
    override fun onInfoOsdClicked() = Unit
    override fun onBackClicked() = Unit
    override fun onLockClicked() = Unit
    override fun onParseSelected(position: Int) = Unit
    override fun onSeekStarted() = Unit
    override fun onSeekPreview(progress: Float) = Unit
    override fun onSeekFinished(progress: Float) = Unit
    override fun onSeekCancelled() = Unit
    override fun onSeekStep(dir: Int) = Unit
    override fun onSeekRelative(deltaMs: Long) = Unit
    override fun refreshSystemInfo() = Unit
    override fun hideSeekHint() = Unit
    override fun hideSlideHint() = Unit
}

private fun visibleChromeState(): PlayerUiState = PlayerUiState().apply {
    updateTopLeftVisible(true)
    updateTopRightVisible(true)
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = TestApplication::class)
class PlayerActionIconsPlacementTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComposeTestActivity>()

    @Test
    @Config(qualifiers = "w840dp-h1280dp-port-xxhdpi")
    fun portraitLargeScreenSpreadsActionIconsAcrossBottomBar() {
        rule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("root"),
            ) {
                PlayerBottomBar(visibleChromeState(), NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        val width = rule.onNodeWithTag("root").fetchSemanticsNode().size.width.toFloat()
        val castCenter = rule
            .onNodeWithContentDescription(castLabel(), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        val videoCenter = rule
            .onNodeWithContentDescription(videoLabel(), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        assertTrue(
            "投屏图标必须落在底部图标行左端, 实际 x=$castCenter / 屏宽=$width",
            castCenter < width * 0.35f,
        )
        assertTrue(
            "视频轨图标必须落在底部图标行右端, 实际 x=$videoCenter / 屏宽=$width",
            videoCenter > width * 0.65f,
        )
        val videoWidth = rule
            .onNodeWithContentDescription(videoLabel(), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.width
        // 图标行六动作无「更多」钮（参数承接），等大对照取同行投屏图标。
        val castWidth = rule
            .onNodeWithContentDescription(castLabel(), useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.width
        assertTrue(
            "功能图标必须与底部动作行图标等大, 实际 $videoWidth vs $castWidth",
            abs(videoWidth - castWidth) <= castWidth * 0.15f,
        )
    }

    @Test
    @Config(qualifiers = "w840dp-h1280dp-port-xxhdpi")
    fun portraitLargeScreenLeavesTopBarWithoutActionIcons() {
        rule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("root"),
            ) {
                PlayerTopBar(visibleChromeState(), NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        rule.onNodeWithContentDescription(castLabel(), useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w1280dp-h840dp-land-xxhdpi")
    fun landscapeLargeScreenKeepsActionIconsInTopBar() {
        rule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("root"),
            ) {
                PlayerTopBar(visibleChromeState(), NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        rule.onNodeWithContentDescription(castLabel(), useUnmergedTree = true).assertExists()
    }

    // 第39条底栏定版：横屏工具行右组选集/参数/倍速，
    // 无弹幕/字幕文字钮、无全屏钮（顶栏六动作承接）。
    @Test
    @Config(qualifiers = "w1280dp-h840dp-land-xxhdpi")
    fun landscapeBottomBarDropsDanmuSubtitleAndFullscreen() {
        rule.setContent {
            Box(Modifier.fillMaxSize()) {
                PlayerBottomBar(visibleChromeState(), NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        rule.onNodeWithText("Episodes", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Params", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Danmaku", useUnmergedTree = true).assertDoesNotExist()
        rule.onNodeWithText("Subtitle", useUnmergedTree = true).assertDoesNotExist()
        rule.onNodeWithContentDescription("Full screen", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    // 第39条：竖屏顶栏不显动作，底栏图标行保弹幕入口，
    // 工具行保全屏钮。
    @Test
    @Config(qualifiers = "w840dp-h1280dp-port-xxhdpi")
    fun portraitBottomBarKeepsDanmuAndFullscreen() {
        rule.setContent {
            Box(Modifier.fillMaxSize()) {
                PlayerBottomBar(visibleChromeState(), NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Danmaku", useUnmergedTree = true).assertExists()
        rule.onNodeWithContentDescription("Full screen", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Episodes", useUnmergedTree = true).assertExists()
    }

    // 第40条：横屏工具行右组选集/线路/参数顺序，线路在中间。
    @Test
    @Config(qualifiers = "w1280dp-h840dp-land-xxhdpi")
    fun landscapeBottomBarHasLineBetweenEpisodesAndParams() {
        rule.setContent {
            Box(Modifier.fillMaxSize()) {
                PlayerBottomBar(visibleChromeState(), NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        val episodesX = rule.onNodeWithText("Episodes", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        val lineX = rule.onNodeWithText("Line", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        val paramsX = rule.onNodeWithText("Params", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        assertTrue("线路须在选集与参数之间: $episodesX < $lineX < $paramsX",
            episodesX < lineX && lineX < paramsX)
    }

    // 第40条：竖屏 360dp 标准机工具行加线路不溢出。
    @Test
    @Config(qualifiers = "w360dp-h800dp-port-xxhdpi")
    fun portraitBottomBarLineButtonFitsWidth() {
        rule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("root"),
            ) {
                PlayerBottomBar(visibleChromeState(), NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        val width = rule.onNodeWithTag("root").fetchSemanticsNode().size.width.toFloat()
        val lineBounds = rule.onNodeWithText("Line", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertTrue("线路钮须完整落在屏内: $lineBounds / 屏宽=$width",
            lineBounds.left >= 0f && lineBounds.right <= width)
        val fullscreenBounds = rule
            .onNodeWithContentDescription("Full screen", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertTrue("全屏钮须完整落在屏内: $fullscreenBounds / 屏宽=$width",
            fullscreenBounds.right <= width)
    }

    // 第40条：竖屏小窗（内嵌）seek 行保线路入口。
    @Test
    @Config(qualifiers = "w360dp-h800dp-port-xxhdpi")
    fun inlineBottomBarKeepsLineButton() {
        val state = visibleChromeState().apply { updateInlineMode(true) }
        rule.setContent {
            Box(Modifier.fillMaxSize()) {
                PlayerBottomBar(state, NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        rule.onNodeWithText("Line", useUnmergedTree = true).assertExists()
    }

    // A+3：横屏运输簇左下同行（上集/−10/暂停/+10/下集），
    // 电量/时间挂底栏倍速旁（去百分比只显时间）。
    @Test
    @Config(qualifiers = "w1280dp-h840dp-land-xxhdpi")
    fun landscapeBottomBarTransportClusterAndSysInfo() {
        val state = visibleChromeState().apply {
            updateBatteryPercent(21)
            updateSysTime("20:44")
        }
        rule.setContent {
            Box(Modifier.fillMaxSize()) {
                PlayerBottomBar(state, NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        val prevX = rule.onNodeWithContentDescription("Previous episode", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        val backX = rule.onNodeWithContentDescription("Back 10 seconds", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        val playX = rule.onNodeWithTag(TOOL_PLAY_PAUSE_TAG, useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        val fwdX = rule.onNodeWithContentDescription("Forward 10 seconds", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        val nextX = rule.onNodeWithContentDescription("Next episode", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.center.x
        assertTrue(
            "运输簇顺序上集<−10<暂停<+10<下集: $prevX<$backX<$playX<$fwdX<$nextX",
            prevX < backX && backX < playX && playX < fwdX && fwdX < nextX,
        )
        rule.onNodeWithTag(BOTTOM_SYS_INFO_TAG, useUnmergedTree = true).assertExists()
        rule.onNodeWithText("20:44", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("21%", useUnmergedTree = true).assertDoesNotExist()
    }

    // A+3：竖屏 360dp 运输簇+右组拆两行不溢出，弹幕入口保留。
    @Test
    @Config(qualifiers = "w360dp-h800dp-port-xxhdpi")
    fun portraitBottomBarTransportClusterFitsWidth() {
        val state = visibleChromeState().apply {
            updateBatteryPercent(21)
            updateSysTime("20:44")
        }
        rule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("root"),
            ) {
                PlayerBottomBar(state, NoopPlacementActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        val width = rule.onNodeWithTag("root").fetchSemanticsNode().size.width.toFloat()
        val playBounds = rule.onNodeWithTag(TOOL_PLAY_PAUSE_TAG, useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        val sysBounds = rule.onNodeWithTag(BOTTOM_SYS_INFO_TAG, useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertTrue("暂停钮须完整落在屏内: $playBounds / 屏宽=$width",
            playBounds.left >= 0f && playBounds.right <= width)
        assertTrue("电量时间须完整落在屏内: $sysBounds / 屏宽=$width",
            sysBounds.left >= 0f && sysBounds.right <= width)
        rule.onNodeWithContentDescription("Danmaku", useUnmergedTree = true).assertExists()
    }

    private fun castLabel(): String = rule.activity.getString(R.string.common_cast)

    private fun videoLabel(): String = rule.activity.getString(R.string.player_menu_video_track)
}
