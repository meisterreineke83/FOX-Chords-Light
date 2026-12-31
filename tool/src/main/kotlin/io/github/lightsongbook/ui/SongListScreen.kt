package io.github.lightsongbook.ui

import io.github.lightsongbook.core.Wheel
import android.view.KeyEvent
import com.thelightphone.sdk.ui.lightClickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewModelScope
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.gridUnitsAsDp
import io.github.lightsongbook.core.Song
import io.github.lightsongbook.core.SongbookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SongListViewModel : LightViewModel<Unit>() {
    val query = MutableStateFlow("")

    val results: StateFlow<List<Song>> = combine(SongbookRepository.library, query) { library, q ->
        library.search(q)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SongbookRepository.library.value.sortedSongs)
}

class SongListScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, SongListViewModel>(sealedActivity) {

    // side wheel: scroll the list
    override fun onKeyDown(keyCode: Int, event: KeyEvent) = Wheel.press(keyCode) || super.onKeyDown(keyCode, event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent) = Wheel.direction(keyCode) != null || super.onKeyUp(keyCode, event)

    override val viewModelClass: Class<SongListViewModel>
        get() = SongListViewModel::class.java

    override fun createViewModel() = SongListViewModel()

    @Composable
    override fun Content() {
        val results by viewModel.results.collectAsState()
        val query by viewModel.query.collectAsState()
        val withAudio by remember { songsWithAudio(Prefs(lightContext.dataStore)) }.collectAsState(emptySet())

        ToolScaffold(
            title = "Songs",
            onBack = { goBack() },
            rightButton = LightBarButton.LightIcon(
                icon = LightIcons.SEARCH,
                onClick = {
                    askText("Suche", query, "SUCHEN", search = true) { viewModel.query.value = it.trim() }
                },
            ),
        ) {
            if (query.isNotEmpty()) {
                LightText(
                    text = "„$query“  ✕",
                    variant = LightTextVariant.Detail,
                    modifier = Modifier
                        .lightClickable { viewModel.query.value = "" }
                        .padding(horizontal = 1f.gridUnitsAsDp(), vertical = 0.5f.gridUnitsAsDp()),
                )
            }
            if (results.isEmpty()) {
                HintText(if (query.isEmpty()) "Noch keine Songs importiert." else "Keine Treffer.")
            } else {
                WheelLazyList(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    uniformItemHeightGridUnits = LIST_ROW_UNITS,
                ) {
                    items(results, key = { it.id }) { song ->
                        TwoLineRow(
                            title = song.title,
                            detail = song.artist,
                            hasAudio = song.id in withAudio,
                            onClick = {
                                val ids = results.map { it.id }
                                val request = SongRequest.fromList(ids, ids.indexOf(song.id))
                                navigateTo({ SongScreen(it, request) })
                            },
                        )
                    }
                }
            }
        }
    }
}
