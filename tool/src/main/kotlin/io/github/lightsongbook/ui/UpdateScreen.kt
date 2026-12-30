package io.github.lightsongbook.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightScrollView
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.gridUnitsAsDp
import io.github.lightsongbook.core.UpdateCheck
import io.github.lightsongbook.core.Wheel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class UpdateViewModel(dataStore: DataStore<Preferences>) : LightViewModel<Unit>() {
    private val prefs = Prefs(dataStore)

    sealed class State {
        object Checking : State()
        object Offline : State()
        data class Result(val latest: String) : State()
    }

    val state = MutableStateFlow<State>(State.Checking)

    init {
        check()
    }

    fun check() {
        state.value = State.Checking
        viewModelScope.launch(Dispatchers.IO) {
            val latest = UpdateCheck.fetchLatest()
            if (latest != null) prefs.saveUpdateCheck(latest, System.currentTimeMillis())
            state.value = if (latest == null) State.Offline else State.Result(latest)
        }
    }
}

/** Shows whether a newer version is on GitHub and how to install it. */
class UpdateScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, UpdateViewModel>(sealedActivity) {

    override val viewModelClass: Class<UpdateViewModel>
        get() = UpdateViewModel::class.java

    override fun createViewModel() = UpdateViewModel(lightContext.dataStore)

    @Composable
    override fun Content() {
        val state by viewModel.state.collectAsState()

        ToolScaffold(
            title = "Version",
            onBack = { goBack() },
            bottomBar = listOf(LightBarButton.Text(text = "NEU PRÜFEN", onClick = { viewModel.check() })),
        ) {
            LightScrollView(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 1f.gridUnitsAsDp()),
            ) {
                Line("Installiert: ${UpdateCheck.CURRENT_VERSION}", LightTextVariant.Copy)
                Wheel.lastUnknownKey?.let { Line("Zuletzt unbekannte Taste: $it") }
                when (val s = state) {
                    UpdateViewModel.State.Checking -> Line("Frage GitHub …")
                    UpdateViewModel.State.Offline -> Line("GitHub ist gerade nicht erreichbar. Ist WLAN oder mobiles Internet an?")
                    is UpdateViewModel.State.Result -> if (UpdateCheck.isNewer(s.latest)) {
                        Line("Neu auf GitHub: ${s.latest}", LightTextVariant.Copy)
                        Line(
                            "Installieren: in Bright Market aktualisieren, oder die APK von " +
                                "${UpdateCheck.RELEASES_PAGE} über den Tool Manager hochladen. " +
                                "Songs, Setlists und MP3s bleiben erhalten."
                        )
                    } else {
                        Line("Das ist die neueste Version.")
                    }
                }
            }
        }
    }

    @Composable
    private fun Line(text: String, variant: LightTextVariant = LightTextVariant.Paragraph) {
        LightText(
            text = text,
            variant = variant,
            modifier = Modifier.padding(bottom = 1f.gridUnitsAsDp()),
        )
    }
}
