package io.github.lightsongbook.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.thelightphone.sdk.ui.LightScrollView
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightThemeColors
import com.thelightphone.sdk.ui.LightThemeController
import io.github.lightsongbook.core.CrashLog
import io.github.lightsongbook.core.SongbookRepository
import io.github.lightsongbook.core.UpdateCheck
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class HomeViewModel(
    private val filesDir: File,
    dataStore: DataStore<Preferences>,
) : LightViewModel<Unit>() {

    val prefs = Prefs(dataStore)
    val library = SongbookRepository.library
    val loaded = SongbookRepository.loaded

    val lastCrash = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    /** Newer version on GitHub, or null. */
    val update = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    init {
        CrashLog.install(filesDir)
        viewModelScope.launch(Dispatchers.IO) {
            lastCrash.value = CrashLog.read()
            prefs.applyTheme()
            SongbookRepository.ensureLoaded(filesDir)
        }
    }

    override fun onScreenShow(screen: SimpleLightScreen<Unit>) {
        super.onScreenShow(screen)
        viewModelScope.launch(Dispatchers.IO) { checkForUpdate(force = false) }
    }

    /** Asks GitHub at most once a day (or right away with [force]); results are remembered. */
    suspend fun checkForUpdate(force: Boolean): String? {
        val (known, lastCheck) = prefs.lastUpdateCheck()
        val now = System.currentTimeMillis()
        val latest = if (force || now - lastCheck > 24L * 60 * 60 * 1000) {
            UpdateCheck.fetchLatest().also { prefs.saveUpdateCheck(it, now) } ?: known
        } else {
            known
        }
        update.value = latest?.takeIf { UpdateCheck.isNewer(it) }
        return latest
    }

    fun clearCrash() {
        CrashLog.clear()
        lastCrash.value = null
    }

    fun toggleTheme() {
        viewModelScope.launch { prefs.toggleTheme() }
    }
}

@InitialScreen
class HomeScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, HomeViewModel>(sealedActivity) {

    override val viewModelClass: Class<HomeViewModel>
        get() = HomeViewModel::class.java

    override fun createViewModel() = HomeViewModel(lightContext.filesDir, lightContext.dataStore)

    @Composable
    override fun Content() {
        val library by viewModel.library.collectAsState()
        val loaded by viewModel.loaded.collectAsState()
        val colors by LightThemeController.colors.collectAsState()
        val isDark = colors == LightThemeColors.Dark
        val lastCrash by viewModel.lastCrash.collectAsState()
        val audioFiles by SongbookRepository.audioFiles.collectAsState()
        val update by viewModel.update.collectAsState()

        ToolScaffold(title = "Chords", onBack = null) {
          LightScrollView(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (update != null) {
                MenuItem("UPDATE", value = update) { navigateTo(::UpdateScreen) }
            }
            MenuItem("SONGS", value = library.songs.size.toString()) {
                navigateTo(::SongListScreen)
            }
            MenuItem("SETLISTS", value = library.sets.size.toString()) {
                navigateTo(::SetListsScreen)
            }
            MenuItem("AUFNAHMEN", value = audioFiles.size.toString()) {
                navigateTo(::AudioListScreen)
            }
            if (library.hiddenSongs.isNotEmpty()) {
                MenuItem("ENTFERNT", value = library.hiddenSongs.size.toString()) {
                    navigateTo(::HiddenSongsScreen)
                }
            }
            MenuItem("STIMMGERÄT") {
                navigateTo(::TunerScreen)
            }
            MenuItem("IMPORT") {
                navigateTo(::ImportScreen)
            }
            MenuItem("ANZEIGE", value = if (isDark) "DUNKEL" else "HELL") {
                viewModel.toggleTheme()
            }
            MenuItem("VERSION", value = UpdateCheck.CURRENT_VERSION) {
                navigateTo(::UpdateScreen)
            }
            lastCrash?.let { report ->
                MenuItem("LETZTER FEHLER") {
                    navigateTo({ CrashScreen(it, report) }) { viewModel.clearCrash() }
                }
            }
            if (loaded && library.songs.isEmpty()) {
                HintText(
                    "Noch keine Songs. Tippe auf IMPORT, um dein Songbook-Pro-Backup vom iPad zu übertragen."
                )
            }
          }
        }
    }
}
