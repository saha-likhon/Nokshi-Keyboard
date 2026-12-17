package com.likhon.nokshikeyboard.perf

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.FileProvider
import com.likhon.nokshikeyboard.AppLanguage
import androidx.compose.foundation.isSystemInDarkTheme
import com.likhon.nokshikeyboard.NokshiTheme

/** Nokshi Dev's performance dashboard. */
class PerfActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        AppLanguage.load(this)
        val recorder = PerfRecorder.get(this)
        setContent {
            NokshiTheme(dark = isSystemInDarkTheme()) {
                PerfScreen(recorder, onBack = ::finish, onShare = { share(recorder) }, onAppInfo = ::openAppInfo)
            }
        }
    }

    private fun share(recorder: PerfRecorder) {
        val context: Context = this
        val uri = FileProvider.getUriForFile(context, "$packageName.perf", recorder.writeReport())
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_SUBJECT, "Nokshi Dev performance report")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        // The share sheet reads the file for its preview; the read grant follows the clip data.
        send.clipData = ClipData.newRawUri("Nokshi Dev report", uri)
        runCatching { startActivity(Intent.createChooser(send, "Share performance report")) }
    }

    /** Android's page for this app, where its battery use is shown. */
    private fun openAppInfo() {
        runCatching { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))) }
    }
}
