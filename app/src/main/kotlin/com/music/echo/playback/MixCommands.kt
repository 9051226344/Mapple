package com.music.echo.playback

import android.os.Bundle
import androidx.media3.session.SessionCommand

object MixCommands {
    const val ACTION_TOGGLE_MIX = "com.music.echo.action.TOGGLE_MIX"
    val commandToggleMix = SessionCommand(ACTION_TOGGLE_MIX, Bundle.EMPTY)
}
