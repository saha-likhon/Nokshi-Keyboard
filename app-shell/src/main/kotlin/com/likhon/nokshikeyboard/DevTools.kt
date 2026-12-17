package com.likhon.nokshikeyboard

import android.content.Context

/** What the Nokshi Dev build (src/dev) adds to the app. Everything here is null in other builds. */
object DevTools {
    /** The name to look for in Android's keyboard list. */
    @Volatile
    var keyboardName: String = "Nokshi Keyboard"

    /** Opens the performance dashboard. */
    @Volatile
    var openPerformance: ((Context) -> Unit)? = null
}
