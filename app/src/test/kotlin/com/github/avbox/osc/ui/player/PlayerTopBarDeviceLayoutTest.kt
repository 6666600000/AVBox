package com.github.avbox.osc.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.avbox.osc.ui.ComposeTestActivity
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.osc.testing.TestApplication
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

private class NoopTopBarActions : PlayerActions {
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

private fun stateWithTopBar(): PlayerUiState = PlayerUiState().apply {
    updateTopLeftVisible(true)
    updateTopRightVisible(true)
    updateTitle("兰香如故 1")
    updateVideoSize("1920 X 1080")
    updateVideoQuality("1080P")
    updateBatteryPercent(65)
    updateSysTime("15:37")
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], application = TestApplication::class, qualifiers = "w2800dp-h1260dp-xxhdpi")
class PlayerTopBarDeviceLayoutTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComposeTestActivity>()

    @Test
    fun topBarContentAnchorsToTheTopOnDeviceGeometry() {
        val state = stateWithTopBar()
        rule.setContent {
            Box(
                Modifier
                    .fillMaxSize()
                    .testTag("root"),
            ) {
                PlayerTopBar(state, NoopTopBarActions())
            }
        }
        rule.mainClock.advanceTimeBy(2000)
        rule.waitForIdle()
        val screen = rule.onNodeWithTag("root").fetchSemanticsNode().size
        val back = rule.onNodeWithTag(TOP_BAR_BACK_TAG).fetchSemanticsNode().boundsInRoot
        val backCenter = back.top + back.height / 2f
        assertTrue(
            "返回键必须贴顶, 实际中心=$backCenter 屏高=${screen.height}",
            backCenter <= screen.height * 0.15f,
        )
        val title = rule.onNodeWithTag(TOP_BAR_TITLE_TAG).fetchSemanticsNode().boundsInRoot
        val meta = rule.onNodeWithTag(TOP_BAR_META_TAG).fetchSemanticsNode().boundsInRoot
        val actions = rule.onNodeWithTag(TOP_BAR_ACTIONS_TAG).fetchSemanticsNode().boundsInRoot
        assertTrue(
            "右侧图标必须与标题同中心线, 图标中心=${actions.center.y} 标题中心=${title.center.y}",
            kotlin.math.abs(actions.center.y - title.center.y) <= 2f,
        )
        // A+3：电量/时间移底栏，顶栏不再显；摘要标题下左对齐，
        // 关闭钮中心对标题行（修复批第 2/7 项）。
        assertTrue(
            "摘要必须与标题左对齐, 摘要左=${meta.left} 标题左=${title.left}",
            kotlin.math.abs(meta.left - title.left) <= 2f,
        )
        assertTrue(
            "关闭钮必须与标题同中心线, 关闭中心=$backCenter 标题中心=${title.center.y}",
            kotlin.math.abs(backCenter - title.center.y) <= 2f,
        )
    }
}
