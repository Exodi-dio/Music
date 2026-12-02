package me.misa198.airmedy.bitchord.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import me.misa198.airmedy.bitchord.player.PlayerPlatform
import me.misa198.airmedy.bitchord.AppUi

private val Context.bitChordAppDataStore by preferencesDataStore(name = "bitchord_app")

/** BitChord-compatible settings facade used by its unmodified UI sources. */
object AppSettings {
    private lateinit var store: Store

    fun initialize(context: Context) {
        if (::store.isInitialized) return
        store = Store(context.applicationContext)
    }

    val reduceDynamicBlur get() = PlayerPlatform.host.settings.reduceDynamicBlur
    val disableBlendEffects get() = PlayerPlatform.host.settings.disableBlendEffects
    val reduceAnimation get() = PlayerPlatform.host.settings.reduceAnimation
    val liquidGlass get() = store.liquidGlass
    val glassPerformance get() = store.glassPerformance
    val progressiveBlur get() = store.progressiveBlur
    val sleepTimerFadeOut get() = store.sleepTimerFadeOut
    val lyricsSourceOrder get() = PlayerPlatform.host.settings.lyricsSourceOrder
    val lyricsSources get() = (PlayerPlatform.host.settings as MusicPlayerSettings).lyricsSources
    val preferUsbDac get() = PlayerPlatform.host.settings.preferUsbDac
    val swipeToPlayNext get() = AppUi.host.swipeToPlayNext

    fun setSleepTimerFadeOut(value: Boolean) = store.setSleepTimerFadeOut(value)
    fun setLiquidGlass(value: Boolean) = store.setLiquidGlass(value)
    fun setGlassPerformance(value: Boolean) = store.setGlassPerformance(value)
    fun setProgressiveBlur(value: Boolean) = store.setProgressiveBlur(value)

    private class Store(context: Context) {
        private val app = context.applicationContext
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val liquidGlass = persisted("liquidGlass", false)
        val glassPerformance = persisted("glassPerformance", false)
        val progressiveBlur = persisted("progressiveBlur", false)
        val sleepTimerFadeOut = persisted("sleepTimerFadeOut", true)

        fun setLiquidGlass(value: Boolean) { liquidGlass.value = value }
        fun setGlassPerformance(value: Boolean) { glassPerformance.value = value }
        fun setProgressiveBlur(value: Boolean) { progressiveBlur.value = value }
        fun setSleepTimerFadeOut(value: Boolean) { sleepTimerFadeOut.value = value }

        private fun persisted(name: String, default: Boolean): MutableStateFlow<Boolean> {
            val flow = MutableStateFlow(default)
            val key = booleanPreferencesKey(name)
            scope.launch {
                flow.value = app.bitChordAppDataStore.data.first()[key] ?: default
                flow.drop(1).collect { value ->
                    app.bitChordAppDataStore.edit { it[key] = value }
                }
            }
            return flow
        }
    }
}
