package com.example.carmusic.playback

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors

class BluetoothReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, BluetoothAdapter.ERROR)
        val token = SessionToken(context, android.content.ComponentName(context, MusicPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            val controller = future.get()
            if (state == BluetoothProfile.STATE_DISCONNECTED) controller.pause()
            if (state == BluetoothProfile.STATE_CONNECTED && controller.mediaItemCount > 0) controller.prepare()
            controller.release()
        }, MoreExecutors.directExecutor())
    }
}
