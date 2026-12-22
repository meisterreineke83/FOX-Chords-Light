package io.github.lightsongbook.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightThemeColors
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import io.github.lightsongbook.core.CrashLog
import io.github.lightsongbook.core.SongbookRepository
import io.github.lightsongbook.core.UpdateCheck
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
        val audioFiles by SongbookRepository.audioFiles.collectAsState()
        val update by viewModel.update.collectAsState()
        val gap = Arrangement.spacedBy(0.7f.gridUnitsAsDp())

        ToolScaffold(
            title = "Chords",
            onBack = null,
            rightButton = LightBarButton.LightIcon(
                icon = LightIcons.SETTINGS,
                onClick = { navigateTo({ SettingsScreen(it, viewModel) }) },
                contentDescription = "Einstellungen",
            ),
        ) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 1f.gridUnitsAsDp()),
                verticalArrangement = gap,
            ) {
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = gap) {
                    Tile("Songs", Pictogram.NOTES, library.songs.size) { navigateTo(::SongListScreen) }
                    Tile("Setlists", Pictogram.SETLIST, library.sets.size) { navigateTo(::SetListsScreen) }
                }
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = gap) {
                    Tile("MP3s", Pictogram.HEADPHONES, audioFiles.size) { navigateTo(::AudioListScreen) }
                    Tile("Stimmen", Pictogram.TUNING_FORK, null) { navigateTo(::TunerScreen) }
                }
            }
            // Fixed height, so the buttons do not move when the line appears.
            Box(Modifier.fillMaxWidth().height(2.75f.gridUnitsAsDp()), contentAlignment = Alignment.Center) {
                if (loaded && library.songs.isEmpty()) {
                    Footer("Noch keine Songs – hier importieren") { navigateTo(::ImportScreen) }
                } else if (update != null) {
                    Footer("Update $update verfügbar") { navigateTo(::UpdateScreen) }
                }
            }
        }
    }

    @Composable
    private fun Footer(text: String, onClick: () -> Unit) {
        LightText(
            text = text,
            variant = LightTextVariant.Detail,
            lighten = true,
            maxLines = 1,
            modifier = Modifier.lightClickable(onClick = onClick),
        )
    }

    @Composable
    private fun RowScope.Tile(label: String, pictogram: Pictogram, count: Int?, onClick: () -> Unit) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .border(0.125f.gridUnitsAsDp(), LightThemeTokens.colors.content, RoundedCornerShape(0.7f.gridUnitsAsDp()))
                .lightClickable(role = Role.Button, onClick = onClick),
            verticalArrangement = Arrangement.spacedBy(0.3f.gridUnitsAsDp(), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PictogramView(pictogram, sizeUnits = 5.25f)
            LightText(label, LightTextVariant.Copy, maxLines = 1)
            // An empty line keeps all four symbols at the same height.
            LightText(count?.toString() ?: " ", LightTextVariant.Detail, lighten = true)
        }
    }
}

/** Everything one rarely needs: import, removed songs, light/dark, version. */
class SettingsScreen(
    sealedActivity: SealedLightActivity,
    private val home: HomeViewModel,
) : SimpleLightScreen<Unit>(sealedActivity) {

    @Composable
    override fun Content() {
        val library by home.library.collectAsState()
        val colors by LightThemeController.colors.collectAsState()
        val lastCrash by home.lastCrash.collectAsState()
        val update by home.update.collectAsState()

        ToolScaffold(title = "Einstellungen", onBack = { goBack() }) {
            LightScrollView(modifier = Modifier.weight(1f).fillMaxWidth()) {
                MenuItem("IMPORT") { navigateTo(::ImportScreen) }
                if (library.hiddenSongs.isNotEmpty()) {
                    MenuItem("ENTFERNT", value = library.hiddenSongs.size.toString()) { navigateTo(::HiddenSongsScreen) }
                }
                MenuItem("ANZEIGE", value = if (colors == LightThemeColors.Dark) "DUNKEL" else "HELL") { home.toggleTheme() }
                MenuItem("VERSION", value = UpdateCheck.CURRENT_VERSION) { navigateTo(::UpdateScreen) }
                if (update != null) {
                    MenuItem("UPDATE", value = update) { navigateTo(::UpdateScreen) }
                }
                lastCrash?.let { report ->
                    MenuItem("LETZTER FEHLER") {
                        navigateTo({ CrashScreen(it, report) }) { home.clearCrash() }
                    }
                }
            }
        }
    }
}
