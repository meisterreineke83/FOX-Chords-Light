package io.github.lightsongbook.ui

import androidx.lifecycle.viewModelScope
import android.view.KeyEvent
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.audio.LightAudio
import com.thelightphone.sdk.audio.LightAudioPlayer
import io.github.lightsongbook.core.Audio
import io.github.lightsongbook.core.Wheel
import io.github.lightsongbook.core.ChordPro
import io.github.lightsongbook.core.CrashLog
import io.github.lightsongbook.core.Library
import io.github.lightsongbook.core.SetList
import io.github.lightsongbook.core.Song
import io.github.lightsongbook.core.SongRendering
import io.github.lightsongbook.core.SongbookRepository
import io.github.lightsongbook.core.Transposition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Which songs the song screen can step through, and where to start. */
data class SongRequest(
    val items: List<Item>,
    val startIndex: Int,
    val setId: String? = null,
    val setName: String? = null,
) {
    data class Item(val songId: String, val keyOffset: Int = 0, val capo: Int = 0)

    companion object {
        fun fromList(songIds: List<String>, index: Int) =
            SongRequest(songIds.map { Item(it) }, index.coerceIn(0, (songIds.size - 1).coerceAtLeast(0)))

        fun fromSet(set: SetList, index: Int) = SongRequest(
            items = set.entries.map { Item(it.songId, it.keyOffset, it.capo) },
            startIndex = index,
            setId = set.id,
            setName = set.name,
        )
    }
}

class SongViewModel(
    private val request: SongRequest,
    private val prefs: Prefs,
    private val audio: LightAudio,
) : LightViewModel<Unit>() {

    data class Ui(
        val song: Song,
        val blocks: List<SongRendering.Block>,
        /** e.g. "C" – sounding key, or the shift if the key is unknown */
        val keyLabel: String,
        /** e.g. "Capo 2 (A) · +2 · 3/12" */
        val info: String,
        val hasPrev: Boolean,
        val hasNext: Boolean,
        val nextTitle: String?,
        val isList: Boolean,
        /** set if the song could not be prepared; shown instead of the song */
        val error: String? = null,
    )

    private val index = MutableStateFlow(request.startIndex)

    /** Total shift of the current song; null until loaded from preferences. */
    private val shift = MutableStateFlow<Int?>(null)

    val playing = MutableStateFlow(false)

    /** Player for the practice recording; created when the first song with a recording is shown. */
    val player = MutableStateFlow<LightAudioPlayer?>(null)

    /** File name of the current song's recording, or null. */
    val audioName = MutableStateFlow<String?>(null)

    /** True while the recording is actually playing. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val audioPlaying: StateFlow<Boolean> = player
        .flatMapLatest { it?.isPlaying ?: flowOf(false) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** Settings panel above the song (key, font, scroll, recording) is open. */
    val panelOpen = MutableStateFlow(false)

    /** Only the song text is shown. */
    val fullscreen = MutableStateFlow(false)

    /** True when ▶ started scrolling together with the recording. */
    private var scrollFollowsAudio = false

    /** Playback speed of the recording (pitch stays the same). */
    val audioSpeed = MutableStateFlow(1.0f)

    /** True if any recordings exist, so the screen can offer to assign one. */
    val hasAudioFiles: StateFlow<Boolean> = SongbookRepository.audioFiles
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SongbookRepository.audioFiles.value.isNotEmpty())

    val fontStep: StateFlow<Int> =
        prefs.fontStep.stateIn(viewModelScope, SharingStarted.Eagerly, Prefs.DEFAULT_FONT_STEP)

    val scrollSpeed: StateFlow<Int> =
        prefs.scrollSpeed.stateIn(viewModelScope, SharingStarted.Eagerly, Prefs.DEFAULT_SCROLL_SPEED)

    val ui: StateFlow<Ui?> = combine(SongbookRepository.library, index, shift) { library, i, total ->
        build(library, i, total)
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        loadShift()
        loadAudio()
        // when the recording stops by itself (headphones unplugged, end of the song),
        // stop the scrolling that was started together with it
        viewModelScope.launch {
            var wasPlaying = false
            audioPlaying.collect { now ->
                if (wasPlaying && !now && playing.value && scrollFollowsAudio) {
                    playing.value = false
                    scrollFollowsAudio = false
                }
                wasPlaying = now
            }
        }
    }

    private fun item(i: Int = index.value): SongRequest.Item? = request.items.getOrNull(i)

    private fun baseShift(song: Song, item: SongRequest.Item) = song.keyShift + item.keyOffset

    private fun prefKey(item: SongRequest.Item) =
        request.setId?.let { "set:$it:${item.songId}" } ?: "song:${item.songId}"

    private fun capoFor(song: Song, item: SongRequest.Item) = if (item.capo > 0) item.capo else song.capo

    private fun build(library: Library, i: Int, total: Int?): Ui? {
        val item = item(i) ?: return null
        val song = library.song(item.songId) ?: return null
        return try {
            buildUi(library, i, total, item, song)
        } catch (e: Exception) {
            Ui(
                song = song,
                blocks = emptyList(),
                keyLabel = "",
                info = "",
                hasPrev = i > 0,
                hasNext = i < request.items.size - 1,
                nextTitle = null,
                isList = request.items.size > 1,
                error = CrashLog.describe(e),
            )
        }
    }

    private fun buildUi(library: Library, i: Int, total: Int?, item: SongRequest.Item, song: Song): Ui {
        val base = baseShift(song, item)
        val shiftTotal = total ?: base
        val capo = capoFor(song, item)
        val t = Transposition.of(song, shiftTotal, capo)
        val lines = SongRendering.transpose(ChordPro.parse(song.content), t)

        val delta = shiftTotal - base
        val info = buildList {
            if (capo > 0) add(if (t.shapeKey != null) "Capo $capo (${t.shapeKey})" else "Capo $capo")
            if (song.tempo > 0) add("${song.tempo} BPM")
            if (delta != 0) add(if (delta > 0) "+$delta" else "$delta")
            if (request.items.size > 1) add("${i + 1}/${request.items.size}")
        }.joinToString(" · ")

        val keyLabel = t.soundingKey ?: when {
            shiftTotal > 0 -> "+$shiftTotal"
            shiftTotal < 0 -> "$shiftTotal"
            else -> "±0"
        }
        val nextTitle = item(i + 1)?.let { library.song(it.songId)?.title }

        return Ui(
            song = song,
            blocks = SongRendering.blocks(lines),
            keyLabel = keyLabel,
            info = info,
            hasPrev = i > 0,
            hasNext = i < request.items.size - 1,
            nextTitle = nextTitle,
            isList = request.items.size > 1,
        )
    }

    private fun loadShift() {
        val item = item() ?: return
        viewModelScope.launch {
            val library = SongbookRepository.library.value
            val song = library.song(item.songId) ?: return@launch
            shift.value = prefs.transposition(prefKey(item), baseShift(song, item))
        }
    }

    fun transpose(delta: Int) {
        val item = item() ?: return
        val song = SongbookRepository.library.value.song(item.songId) ?: return
        val base = baseShift(song, item)
        var relative = (shift.value ?: base) + delta - base
        if (relative > 11) relative -= 12
        if (relative < -11) relative += 12
        val total = base + relative
        shift.value = total
        viewModelScope.launch { prefs.setTransposition(prefKey(item), base, total) }
    }

    fun resetTranspose() {
        val item = item() ?: return
        val song = SongbookRepository.library.value.song(item.songId) ?: return
        val base = baseShift(song, item)
        shift.value = base
        viewModelScope.launch { prefs.setTransposition(prefKey(item), base, base) }
    }

    fun changeFont(delta: Int) {
        viewModelScope.launch { prefs.setFontStep(fontStep.value + delta) }
    }

    fun changeSpeed(delta: Int) {
        viewModelScope.launch { prefs.setScrollSpeed(scrollSpeed.value + delta) }
    }

    /** Bottom ▶: scrolling and the recording (if any) start and stop together. */
    fun togglePlaying() {
        val start = !playing.value
        val p = player.value
        val withAudio = p != null && audioName.value != null
        scrollFollowsAudio = start && withAudio
        playing.value = start
        if (withAudio) {
            if (start) p!!.play() else p!!.pause()
        }
    }

    /** Only the scrolling (tap on "SCROLL"). */
    fun toggleScrolling() {
        scrollFollowsAudio = false
        playing.value = !playing.value
    }

    fun togglePanel() {
        panelOpen.value = !panelOpen.value
    }

    fun setFullscreen(on: Boolean) {
        fullscreen.value = on
        if (on) panelOpen.value = false
    }

    fun stopPlaying() {
        playing.value = false
    }

    fun toggleAudio() {
        val p = player.value ?: return
        if (p.isPlaying.value) p.pause() else p.play()
    }

    fun skipAudio(deltaMs: Long) {
        val p = player.value ?: return
        p.seekTo((p.positionMs.value + deltaMs).coerceAtLeast(0L))
    }

    fun changeAudioSpeed(delta: Int) {
        val i = AUDIO_SPEEDS.indexOfFirst { it >= audioSpeed.value - 0.001f }.coerceAtLeast(0)
        val next = AUDIO_SPEEDS[(i + delta).coerceIn(0, AUDIO_SPEEDS.lastIndex)]
        audioSpeed.value = next
        player.value?.speed = next
    }

    /** Short confirmation shown at the end of the song, e.g. "Zu „Gig“ hinzugefügt". */
    val message = MutableStateFlow<String?>(null)

    /** First tap on "SONG ENTFERNEN" arms it, the second removes. */
    val removeArmed = MutableStateFlow(false)

    fun addToSet(setId: String) {
        val song = currentSong() ?: return
        SongbookRepository.addToSet(setId, song.id)
        val name = SongbookRepository.library.value.set(setId)?.name ?: "Setlist"
        message.value = "Zu „$name“ hinzugefügt"
    }

    fun createSetWithCurrent(name: String) {
        val song = currentSong() ?: return
        if (name.isBlank()) return
        SongbookRepository.createSet(name, song.id)
        message.value = "Neue Setlist „${name.trim()}“ angelegt"
    }

    /** Returns true when the song was removed and the screen should close. */
    fun removeTapped(): Boolean {
        if (!removeArmed.value) {
            removeArmed.value = true
            return false
        }
        val song = currentSong() ?: return false
        player.value?.stop()
        SongbookRepository.hideSong(song.id)
        return true
    }

    /** Songs the recording picker needs: the current song's id and title. */
    fun currentSong(): Song? = item()?.let { SongbookRepository.library.value.song(it.songId) }

    /** @param fileName null = automatic, "" = none, otherwise the file to use */
    fun assignAudio(fileName: String?) {
        val song = currentSong() ?: return
        viewModelScope.launch {
            prefs.setAudioAssignment(song.id, fileName)
            loadAudio()
        }
    }

    private fun loadAudio() {
        val song = currentSong() ?: return
        viewModelScope.launch {
            val assigned = prefs.audioAssignment(song.id)
            val name = when {
                assigned == null -> Audio.match(song, SongbookRepository.audioFiles.value)
                assigned.isEmpty() -> null
                else -> assigned
            }
            val file = name?.let { SongbookRepository.audioFile(it) }
            if (currentSong()?.id != song.id) return@launch // user moved on meanwhile
            audioName.value = file?.name
            val existing = player.value
            if (file == null) {
                existing?.stop()
                return@launch
            }
            val p = existing ?: audio.newPlayer().also { player.value = it }
            p.setSource(file)
            p.speed = audioSpeed.value
        }
    }

    override fun onCleared() {
        player.value?.release()
        player.value = null
        super.onCleared()
    }

    fun next() = goTo(index.value + 1)

    fun previous() = goTo(index.value - 1)

    private fun goTo(i: Int) {
        if (i !in request.items.indices) return
        playing.value = false
        player.value?.stop()
        audioName.value = null
        message.value = null
        removeArmed.value = false
        shift.value = null
        index.value = i
        loadShift()
        loadAudio()
    }

    /** Wheel steps (+1 down, -1 up) for the song screen to scroll by. */
    val wheel = MutableSharedFlow<Int>(extraBufferCapacity = 32)

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val dir = Wheel.direction(keyCode) ?: run {
            Wheel.lastUnknownKey = keyCode
            return super.onKeyDown(keyCode, event)
        }
        wheel.tryEmit(dir)
        return true
    }

    override fun onKeyMultiple(keyCode: Int, repeatCount: Int, event: KeyEvent): Boolean {
        val dir = Wheel.direction(keyCode) ?: return super.onKeyMultiple(keyCode, repeatCount, event)
        repeat(repeatCount.coerceIn(1, 10)) { wheel.tryEmit(dir) }
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        Wheel.direction(keyCode) != null || super.onKeyUp(keyCode, event)

    override fun onScreenHide(screen: SimpleLightScreen<Unit>) {
        super.onScreenHide(screen)
        playing.value = false
        player.value?.pause()
    }
}

/** Playback speeds for the practice recording. */
val AUDIO_SPEEDS = listOf(0.5f, 0.6f, 0.7f, 0.75f, 0.8f, 0.85f, 0.9f, 0.95f, 1.0f, 1.1f, 1.25f)
