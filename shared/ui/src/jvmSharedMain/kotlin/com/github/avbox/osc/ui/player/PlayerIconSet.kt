package com.github.avbox.osc.ui.player

import androidx.compose.runtime.compositionLocalOf
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource

enum class PlayerIconSet {
    Default, Lucide, Tabler, Phosphor, Remix, MingCute, Hugeicons, Text;
    companion object {
        fun of(code: Int): PlayerIconSet = entries.getOrElse(code) { Default }
    }
}

val LocalPlayerIconSet = compositionLocalOf { PlayerIconSet.Default }

enum class PlayerIcon {
    Close, Skip, Cast, Subtitle, Danmu, Audio, Video, Episodes, Params, Replay10, Pause, Play, Forward10, Prev, Next, Rotate, Lock, Unlock, Brightness, Volume, Fullscreen, ParamsPlayback, ParamsPicture, ParamsPlayer, ParamsDecode, ParamsSpeed, ParamsScale, ParamsTime, ParamsTimeStart, ParamsTimeEnd, ParamsPreset, ParamsReset, ParamsCompare;
}

fun PlayerIconSet.iconRes(icon: PlayerIcon): DrawableResource = when (this) {
    PlayerIconSet.Default, PlayerIconSet.Text -> when (icon) {
        PlayerIcon.Close -> Res.drawable.player_ic_close
        PlayerIcon.Skip -> Res.drawable.ic_auto_skip
        PlayerIcon.Cast -> Res.drawable.ic_detail_cast
        PlayerIcon.Subtitle -> Res.drawable.player_ic_menu_subtitle
        PlayerIcon.Danmu -> Res.drawable.player_ic_menu_danmu
        PlayerIcon.Audio -> Res.drawable.player_ic_menu_audio
        PlayerIcon.Video -> Res.drawable.player_ic_menu_video
        PlayerIcon.Episodes -> Res.drawable.player_ic_menu_episodes
        PlayerIcon.Params -> Res.drawable.player_ic_params
        PlayerIcon.Replay10 -> Res.drawable.player_ic_replay_10
        PlayerIcon.Pause -> Res.drawable.player_ic_pause
        PlayerIcon.Play -> Res.drawable.player_ic_play
        PlayerIcon.Forward10 -> Res.drawable.player_ic_forward_10
        PlayerIcon.Prev -> Res.drawable.player_ic_prev
        PlayerIcon.Next -> Res.drawable.player_ic_next
        PlayerIcon.Rotate -> Res.drawable.ic_player_rotate
        PlayerIcon.Lock -> Res.drawable.icon_lock
        PlayerIcon.Unlock -> Res.drawable.icon_unlock
        PlayerIcon.Brightness -> Res.drawable.player_ic_brightness
        PlayerIcon.Volume -> Res.drawable.player_ic_volume
        PlayerIcon.Fullscreen -> Res.drawable.player_ic_fullscreen
        PlayerIcon.ParamsPlayback -> Res.drawable.player_ic_params_playback
        PlayerIcon.ParamsPicture -> Res.drawable.player_ic_params_picture
        PlayerIcon.ParamsPlayer -> Res.drawable.player_ic_params_player
        PlayerIcon.ParamsDecode -> Res.drawable.player_ic_params_decode
        PlayerIcon.ParamsSpeed -> Res.drawable.player_ic_params_speed
        PlayerIcon.ParamsScale -> Res.drawable.player_ic_params_scale
        PlayerIcon.ParamsTime -> Res.drawable.player_ic_params_time
        PlayerIcon.ParamsTimeStart -> Res.drawable.player_ic_params_time_start
        PlayerIcon.ParamsTimeEnd -> Res.drawable.player_ic_params_time_end
        PlayerIcon.ParamsPreset -> Res.drawable.player_ic_params_preset
        PlayerIcon.ParamsReset -> Res.drawable.player_ic_params_reset
        PlayerIcon.ParamsCompare -> Res.drawable.player_ic_params_compare
    }
    PlayerIconSet.Lucide -> when (icon) {
        PlayerIcon.Close -> Res.drawable.player_ic_lucide_close
        PlayerIcon.Skip -> Res.drawable.player_ic_lucide_skip
        PlayerIcon.Cast -> Res.drawable.player_ic_lucide_cast
        PlayerIcon.Subtitle -> Res.drawable.player_ic_lucide_subtitle
        PlayerIcon.Danmu -> Res.drawable.player_ic_lucide_danmu
        PlayerIcon.Audio -> Res.drawable.player_ic_lucide_audio
        PlayerIcon.Video -> Res.drawable.player_ic_lucide_video
        PlayerIcon.Episodes -> Res.drawable.player_ic_lucide_episodes
        PlayerIcon.Params -> Res.drawable.player_ic_lucide_params
        PlayerIcon.Replay10 -> Res.drawable.player_ic_lucide_replay10
        PlayerIcon.Pause -> Res.drawable.player_ic_lucide_pause
        PlayerIcon.Play -> Res.drawable.player_ic_lucide_play
        PlayerIcon.Forward10 -> Res.drawable.player_ic_lucide_forward10
        PlayerIcon.Prev -> Res.drawable.player_ic_lucide_prev
        PlayerIcon.Next -> Res.drawable.player_ic_lucide_next
        PlayerIcon.Rotate -> Res.drawable.player_ic_lucide_rotate
        PlayerIcon.Lock -> Res.drawable.player_ic_lucide_lock
        PlayerIcon.Unlock -> Res.drawable.player_ic_lucide_unlock
        PlayerIcon.Brightness -> Res.drawable.player_ic_lucide_brightness
        PlayerIcon.Volume -> Res.drawable.player_ic_lucide_volume
        PlayerIcon.Fullscreen -> Res.drawable.player_ic_lucide_fullscreen
        PlayerIcon.ParamsPlayback -> Res.drawable.player_ic_lucide_params_playback
        PlayerIcon.ParamsPicture -> Res.drawable.player_ic_lucide_params_picture
        PlayerIcon.ParamsPlayer -> Res.drawable.player_ic_lucide_params_player
        PlayerIcon.ParamsDecode -> Res.drawable.player_ic_lucide_params_decode
        PlayerIcon.ParamsSpeed -> Res.drawable.player_ic_lucide_params_speed
        PlayerIcon.ParamsScale -> Res.drawable.player_ic_lucide_params_scale
        PlayerIcon.ParamsTime -> Res.drawable.player_ic_lucide_params_time
        PlayerIcon.ParamsTimeStart -> Res.drawable.player_ic_lucide_params_time_start
        PlayerIcon.ParamsTimeEnd -> Res.drawable.player_ic_lucide_params_time_end
        PlayerIcon.ParamsPreset -> Res.drawable.player_ic_lucide_params_preset
        PlayerIcon.ParamsReset -> Res.drawable.player_ic_lucide_params_reset
        PlayerIcon.ParamsCompare -> Res.drawable.player_ic_lucide_params_compare
    }
    PlayerIconSet.Tabler -> when (icon) {
        PlayerIcon.Close -> Res.drawable.player_ic_tabler_close
        PlayerIcon.Skip -> Res.drawable.player_ic_tabler_skip
        PlayerIcon.Cast -> Res.drawable.player_ic_tabler_cast
        PlayerIcon.Subtitle -> Res.drawable.player_ic_tabler_subtitle
        PlayerIcon.Danmu -> Res.drawable.player_ic_tabler_danmu
        PlayerIcon.Audio -> Res.drawable.player_ic_tabler_audio
        PlayerIcon.Video -> Res.drawable.player_ic_tabler_video
        PlayerIcon.Episodes -> Res.drawable.player_ic_tabler_episodes
        PlayerIcon.Params -> Res.drawable.player_ic_tabler_params
        PlayerIcon.Replay10 -> Res.drawable.player_ic_tabler_replay10
        PlayerIcon.Pause -> Res.drawable.player_ic_tabler_pause
        PlayerIcon.Play -> Res.drawable.player_ic_tabler_play
        PlayerIcon.Forward10 -> Res.drawable.player_ic_tabler_forward10
        PlayerIcon.Prev -> Res.drawable.player_ic_tabler_prev
        PlayerIcon.Next -> Res.drawable.player_ic_tabler_next
        PlayerIcon.Rotate -> Res.drawable.player_ic_tabler_rotate
        PlayerIcon.Lock -> Res.drawable.player_ic_tabler_lock
        PlayerIcon.Unlock -> Res.drawable.player_ic_tabler_unlock
        PlayerIcon.Brightness -> Res.drawable.player_ic_tabler_brightness
        PlayerIcon.Volume -> Res.drawable.player_ic_tabler_volume
        PlayerIcon.Fullscreen -> Res.drawable.player_ic_tabler_fullscreen
        PlayerIcon.ParamsPlayback -> Res.drawable.player_ic_tabler_params_playback
        PlayerIcon.ParamsPicture -> Res.drawable.player_ic_tabler_params_picture
        PlayerIcon.ParamsPlayer -> Res.drawable.player_ic_tabler_params_player
        PlayerIcon.ParamsDecode -> Res.drawable.player_ic_tabler_params_decode
        PlayerIcon.ParamsSpeed -> Res.drawable.player_ic_tabler_params_speed
        PlayerIcon.ParamsScale -> Res.drawable.player_ic_tabler_params_scale
        PlayerIcon.ParamsTime -> Res.drawable.player_ic_tabler_params_time
        PlayerIcon.ParamsTimeStart -> Res.drawable.player_ic_tabler_params_time_start
        PlayerIcon.ParamsTimeEnd -> Res.drawable.player_ic_tabler_params_time_end
        PlayerIcon.ParamsPreset -> Res.drawable.player_ic_tabler_params_preset
        PlayerIcon.ParamsReset -> Res.drawable.player_ic_tabler_params_reset
        PlayerIcon.ParamsCompare -> Res.drawable.player_ic_tabler_params_compare
    }
    PlayerIconSet.Phosphor -> when (icon) {
        PlayerIcon.Close -> Res.drawable.player_ic_phosphor_close
        PlayerIcon.Skip -> Res.drawable.player_ic_phosphor_skip
        PlayerIcon.Cast -> Res.drawable.player_ic_phosphor_cast
        PlayerIcon.Subtitle -> Res.drawable.player_ic_phosphor_subtitle
        PlayerIcon.Danmu -> Res.drawable.player_ic_phosphor_danmu
        PlayerIcon.Audio -> Res.drawable.player_ic_phosphor_audio
        PlayerIcon.Video -> Res.drawable.player_ic_phosphor_video
        PlayerIcon.Episodes -> Res.drawable.player_ic_phosphor_episodes
        PlayerIcon.Params -> Res.drawable.player_ic_phosphor_params
        PlayerIcon.Replay10 -> Res.drawable.player_ic_phosphor_replay10
        PlayerIcon.Pause -> Res.drawable.player_ic_phosphor_pause
        PlayerIcon.Play -> Res.drawable.player_ic_phosphor_play
        PlayerIcon.Forward10 -> Res.drawable.player_ic_phosphor_forward10
        PlayerIcon.Prev -> Res.drawable.player_ic_phosphor_prev
        PlayerIcon.Next -> Res.drawable.player_ic_phosphor_next
        PlayerIcon.Rotate -> Res.drawable.player_ic_phosphor_rotate
        PlayerIcon.Lock -> Res.drawable.player_ic_phosphor_lock
        PlayerIcon.Unlock -> Res.drawable.player_ic_phosphor_unlock
        PlayerIcon.Brightness -> Res.drawable.player_ic_phosphor_brightness
        PlayerIcon.Volume -> Res.drawable.player_ic_phosphor_volume
        PlayerIcon.Fullscreen -> Res.drawable.player_ic_phosphor_fullscreen
        PlayerIcon.ParamsPlayback -> Res.drawable.player_ic_phosphor_params_playback
        PlayerIcon.ParamsPicture -> Res.drawable.player_ic_phosphor_params_picture
        PlayerIcon.ParamsPlayer -> Res.drawable.player_ic_phosphor_params_player
        PlayerIcon.ParamsDecode -> Res.drawable.player_ic_phosphor_params_decode
        PlayerIcon.ParamsSpeed -> Res.drawable.player_ic_phosphor_params_speed
        PlayerIcon.ParamsScale -> Res.drawable.player_ic_phosphor_params_scale
        PlayerIcon.ParamsTime -> Res.drawable.player_ic_phosphor_params_time
        PlayerIcon.ParamsTimeStart -> Res.drawable.player_ic_phosphor_params_time_start
        PlayerIcon.ParamsTimeEnd -> Res.drawable.player_ic_phosphor_params_time_end
        PlayerIcon.ParamsPreset -> Res.drawable.player_ic_phosphor_params_preset
        PlayerIcon.ParamsReset -> Res.drawable.player_ic_phosphor_params_reset
        PlayerIcon.ParamsCompare -> Res.drawable.player_ic_phosphor_params_compare
    }
    PlayerIconSet.Remix -> when (icon) {
        PlayerIcon.Close -> Res.drawable.player_ic_remix_close
        PlayerIcon.Skip -> Res.drawable.player_ic_remix_skip
        PlayerIcon.Cast -> Res.drawable.player_ic_remix_cast
        PlayerIcon.Subtitle -> Res.drawable.player_ic_remix_subtitle
        PlayerIcon.Danmu -> Res.drawable.player_ic_remix_danmu
        PlayerIcon.Audio -> Res.drawable.player_ic_remix_audio
        PlayerIcon.Video -> Res.drawable.player_ic_remix_video
        PlayerIcon.Episodes -> Res.drawable.player_ic_remix_episodes
        PlayerIcon.Params -> Res.drawable.player_ic_remix_params
        PlayerIcon.Replay10 -> Res.drawable.player_ic_remix_replay10
        PlayerIcon.Pause -> Res.drawable.player_ic_remix_pause
        PlayerIcon.Play -> Res.drawable.player_ic_remix_play
        PlayerIcon.Forward10 -> Res.drawable.player_ic_remix_forward10
        PlayerIcon.Prev -> Res.drawable.player_ic_remix_prev
        PlayerIcon.Next -> Res.drawable.player_ic_remix_next
        PlayerIcon.Rotate -> Res.drawable.player_ic_remix_rotate
        PlayerIcon.Lock -> Res.drawable.player_ic_remix_lock
        PlayerIcon.Unlock -> Res.drawable.player_ic_remix_unlock
        PlayerIcon.Brightness -> Res.drawable.player_ic_remix_brightness
        PlayerIcon.Volume -> Res.drawable.player_ic_remix_volume
        PlayerIcon.Fullscreen -> Res.drawable.player_ic_remix_fullscreen
        PlayerIcon.ParamsPlayback -> Res.drawable.player_ic_remix_params_playback
        PlayerIcon.ParamsPicture -> Res.drawable.player_ic_remix_params_picture
        PlayerIcon.ParamsPlayer -> Res.drawable.player_ic_remix_params_player
        PlayerIcon.ParamsDecode -> Res.drawable.player_ic_remix_params_decode
        PlayerIcon.ParamsSpeed -> Res.drawable.player_ic_remix_params_speed
        PlayerIcon.ParamsScale -> Res.drawable.player_ic_remix_params_scale
        PlayerIcon.ParamsTime -> Res.drawable.player_ic_remix_params_time
        PlayerIcon.ParamsTimeStart -> Res.drawable.player_ic_remix_params_time_start
        PlayerIcon.ParamsTimeEnd -> Res.drawable.player_ic_remix_params_time_end
        PlayerIcon.ParamsPreset -> Res.drawable.player_ic_remix_params_preset
        PlayerIcon.ParamsReset -> Res.drawable.player_ic_remix_params_reset
        PlayerIcon.ParamsCompare -> Res.drawable.player_ic_remix_params_compare
    }
    PlayerIconSet.MingCute -> when (icon) {
        PlayerIcon.Close -> Res.drawable.player_ic_mingcute_close
        PlayerIcon.Skip -> Res.drawable.player_ic_mingcute_skip
        PlayerIcon.Cast -> Res.drawable.player_ic_mingcute_cast
        PlayerIcon.Subtitle -> Res.drawable.player_ic_mingcute_subtitle
        PlayerIcon.Danmu -> Res.drawable.player_ic_mingcute_danmu
        PlayerIcon.Audio -> Res.drawable.player_ic_mingcute_audio
        PlayerIcon.Video -> Res.drawable.player_ic_mingcute_video
        PlayerIcon.Episodes -> Res.drawable.player_ic_mingcute_episodes
        PlayerIcon.Params -> Res.drawable.player_ic_mingcute_params
        PlayerIcon.Replay10 -> Res.drawable.player_ic_mingcute_replay10
        PlayerIcon.Pause -> Res.drawable.player_ic_mingcute_pause
        PlayerIcon.Play -> Res.drawable.player_ic_mingcute_play
        PlayerIcon.Forward10 -> Res.drawable.player_ic_mingcute_forward10
        PlayerIcon.Prev -> Res.drawable.player_ic_mingcute_prev
        PlayerIcon.Next -> Res.drawable.player_ic_mingcute_next
        PlayerIcon.Rotate -> Res.drawable.player_ic_mingcute_rotate
        PlayerIcon.Lock -> Res.drawable.player_ic_mingcute_lock
        PlayerIcon.Unlock -> Res.drawable.player_ic_mingcute_unlock
        PlayerIcon.Brightness -> Res.drawable.player_ic_mingcute_brightness
        PlayerIcon.Volume -> Res.drawable.player_ic_mingcute_volume
        PlayerIcon.Fullscreen -> Res.drawable.player_ic_mingcute_fullscreen
        PlayerIcon.ParamsPlayback -> Res.drawable.player_ic_mingcute_params_playback
        PlayerIcon.ParamsPicture -> Res.drawable.player_ic_mingcute_params_picture
        PlayerIcon.ParamsPlayer -> Res.drawable.player_ic_mingcute_params_player
        PlayerIcon.ParamsDecode -> Res.drawable.player_ic_mingcute_params_decode
        PlayerIcon.ParamsSpeed -> Res.drawable.player_ic_mingcute_params_speed
        PlayerIcon.ParamsScale -> Res.drawable.player_ic_mingcute_params_scale
        PlayerIcon.ParamsTime -> Res.drawable.player_ic_mingcute_params_time
        PlayerIcon.ParamsTimeStart -> Res.drawable.player_ic_mingcute_params_time_start
        PlayerIcon.ParamsTimeEnd -> Res.drawable.player_ic_mingcute_params_time_end
        PlayerIcon.ParamsPreset -> Res.drawable.player_ic_mingcute_params_preset
        PlayerIcon.ParamsReset -> Res.drawable.player_ic_mingcute_params_reset
        PlayerIcon.ParamsCompare -> Res.drawable.player_ic_mingcute_params_compare
    }
    PlayerIconSet.Hugeicons -> when (icon) {
        PlayerIcon.Close -> Res.drawable.player_ic_hugeicons_close
        PlayerIcon.Skip -> Res.drawable.player_ic_hugeicons_skip
        PlayerIcon.Cast -> Res.drawable.player_ic_hugeicons_cast
        PlayerIcon.Subtitle -> Res.drawable.player_ic_hugeicons_subtitle
        PlayerIcon.Danmu -> Res.drawable.player_ic_hugeicons_danmu
        PlayerIcon.Audio -> Res.drawable.player_ic_hugeicons_audio
        PlayerIcon.Video -> Res.drawable.player_ic_hugeicons_video
        PlayerIcon.Episodes -> Res.drawable.player_ic_hugeicons_episodes
        PlayerIcon.Params -> Res.drawable.player_ic_hugeicons_params
        PlayerIcon.Replay10 -> Res.drawable.player_ic_hugeicons_replay10
        PlayerIcon.Pause -> Res.drawable.player_ic_hugeicons_pause
        PlayerIcon.Play -> Res.drawable.player_ic_hugeicons_play
        PlayerIcon.Forward10 -> Res.drawable.player_ic_hugeicons_forward10
        PlayerIcon.Prev -> Res.drawable.player_ic_hugeicons_prev
        PlayerIcon.Next -> Res.drawable.player_ic_hugeicons_next
        PlayerIcon.Rotate -> Res.drawable.player_ic_hugeicons_rotate
        PlayerIcon.Lock -> Res.drawable.player_ic_hugeicons_lock
        PlayerIcon.Unlock -> Res.drawable.player_ic_hugeicons_unlock
        PlayerIcon.Brightness -> Res.drawable.player_ic_hugeicons_brightness
        PlayerIcon.Volume -> Res.drawable.player_ic_hugeicons_volume
        PlayerIcon.Fullscreen -> Res.drawable.player_ic_hugeicons_fullscreen
        PlayerIcon.ParamsPlayback -> Res.drawable.player_ic_hugeicons_params_playback
        PlayerIcon.ParamsPicture -> Res.drawable.player_ic_hugeicons_params_picture
        PlayerIcon.ParamsPlayer -> Res.drawable.player_ic_hugeicons_params_player
        PlayerIcon.ParamsDecode -> Res.drawable.player_ic_hugeicons_params_decode
        PlayerIcon.ParamsSpeed -> Res.drawable.player_ic_hugeicons_params_speed
        PlayerIcon.ParamsScale -> Res.drawable.player_ic_hugeicons_params_scale
        PlayerIcon.ParamsTime -> Res.drawable.player_ic_hugeicons_params_time
        PlayerIcon.ParamsTimeStart -> Res.drawable.player_ic_hugeicons_params_time_start
        PlayerIcon.ParamsTimeEnd -> Res.drawable.player_ic_hugeicons_params_time_end
        PlayerIcon.ParamsPreset -> Res.drawable.player_ic_hugeicons_params_preset
        PlayerIcon.ParamsReset -> Res.drawable.player_ic_hugeicons_params_reset
        PlayerIcon.ParamsCompare -> Res.drawable.player_ic_hugeicons_params_compare
    }
}
