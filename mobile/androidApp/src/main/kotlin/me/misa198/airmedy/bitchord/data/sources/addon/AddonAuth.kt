package me.misa198.airmedy.bitchord.data.sources.addon

import android.content.Context
import android.content.SharedPreferences

/** BitChord's tester-code normalization and private preference behavior. */
object AddonAuth {
    private const val PREFS = "bitchord_tester"
    private const val TESTER_KEY = "code"
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun hasTesterCode(): Boolean = !prefs?.getString(TESTER_KEY, null).isNullOrEmpty()

    fun setTesterCode(raw: String?) {
        val code = normalizeTesterCode(raw)
        prefs?.edit()?.apply {
            if (code.isEmpty()) remove(TESTER_KEY) else putString(TESTER_KEY, code)
        }?.apply()
    }

    internal fun normalizeTesterCode(raw: String?): String =
        raw.orEmpty().uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }
}
