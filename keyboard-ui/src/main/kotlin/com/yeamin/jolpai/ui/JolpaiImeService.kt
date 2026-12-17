package com.yeamin.jolpai.ui

import com.likhon.nokshikeyboard.ui.NokshiImeService

/**
 * COMPATIBILITY SHIM: keep this file (and its name) for as long as phones that installed the
 * pre-rename releases may still update.
 *
 * Android remembers which keyboard is enabled / selected by its full class name,
 * `com.likhon.nokshikeyboard/com.yeamin.jolpai.ui.JolpaiImeService`. Without this class, an update
 * would silently switch the keyboard off and every user would have to enable it again.
 * All the real code lives in [NokshiImeService].
 */
class JolpaiImeService : NokshiImeService()
