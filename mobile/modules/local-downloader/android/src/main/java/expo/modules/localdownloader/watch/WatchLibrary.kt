package expo.modules.localdownloader.watch

import expo.modules.localdownloader.memes.MemeStore
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * The watch library: installed add-ons, and what has been watched and where it stopped
 * (`shared/watch/CONTRACT.md`, "The library").
 *
 * One file, sealed by a [MemeStore.Sealer] the module backs with a Keystore key that needs
 * no prompt, as the memes index is. What someone watches is as private as what they save, and
 * an add-on's URL often carries an account token, so nothing in here is ever written in the
 * clear or logged.
 */
class WatchLibrary(private val file: File, private val sealer: MemeStore.Sealer) {

  data class Addon(val base: String, val manifest: JSONObject, val enabled: Boolean = true)

  data class Progress(val videoId: String, val positionMs: Long, val durationMs: Long, val at: Long)

  /** Where one video stopped. */
  data class Place(val positionMs: Long, val durationMs: Long, val at: Long)

  data class Item(
    /** The add-on's id for the title. */
    val id: String,
    val type: String,
    val name: String,
    val poster: String?,
    val addedAt: Long,
    /** Videos finished; for a movie, its own id. */
    val watched: Set<String> = emptySet(),
    val progress: Progress? = null,
    /**
     * Where every video started and not finished stopped, by its id: [progress] is only the
     * last one played, and going to another episode and back must not lose the place. As many
     * as there are; a video leaves when it is finished.
     */
    val places: Map<String, Place> = emptyMap(),
    /** The add-on and binge group last played from, to pick the same source next time. */
    val addon: String? = null,
    val bingeGroup: String? = null,
    /** Added by hand, not only by being watched. */
    val saved: Boolean = false,
  )

  /**
   * A torrent being downloaded (CONTRACT.md, "Downloading"). Its name and files are as private
   * as anything else here, so they live in this encrypted file, never in a log.
   */
  data class Torrent(
    val infoHash: String,
    val name: String,
    /** The files chosen; empty until the user has chosen. */
    val wanted: List<Int>,
    /** "public" or "private". */
    val destination: String,
    val addedAt: Long,
    /** Files already filed (public) or encrypted into the vault (private). */
    val taken: Set<Int> = emptySet(),
    /** "choosing", "downloading" or "done". */
    val state: String = "choosing",
  )

  private data class State(
    val addons: MutableList<Addon>,
    val items: MutableList<Item>,
    var languages: List<String> = DEFAULT_LANGUAGES,
    val torrents: MutableList<Torrent> = mutableListOf(),
  )

  private val lock = Any()
  private var cache: State? = null

  // ---- reading -----------------------------------------------------------------------------

  fun addons(): List<Addon> = synchronized(lock) { read().addons.toList() }

  fun items(): List<Item> = synchronized(lock) { read().items.toList() }

  fun item(id: String): Item? = synchronized(lock) { read().items.firstOrNull { it.id == id } }

  /** Started and not finished, newest first. */
  fun continueWatching(): List<Item> = items().filter { it.progress != null }.sortedByDescending { it.progress!!.at }

  /** Subtitle and audio languages, most preferred first, as ISO 639-2 codes. */
  fun languages(): List<String> = synchronized(lock) { read().languages }

  fun setLanguages(codes: List<String>) = write { state ->
    state.languages = codes.mapNotNull { Addons.language(it) }.distinct().ifEmpty { DEFAULT_LANGUAGES }
  }

  // ---- torrents ---------------------------------------------------------------------------

  fun torrents(): List<Torrent> = synchronized(lock) { read().torrents.toList() }

  fun torrent(infoHash: String): Torrent? = synchronized(lock) { read().torrents.firstOrNull { it.infoHash == infoHash } }

  /** Adds or replaces a torrent's record. */
  fun putTorrent(torrent: Torrent) = write { state ->
    val at = state.torrents.indexOfFirst { it.infoHash == torrent.infoHash }
    if (at >= 0) state.torrents[at] = torrent else state.torrents.add(torrent)
  }

  fun removeTorrent(infoHash: String) = write { state -> state.torrents.removeAll { it.infoHash == infoHash } }

  // ---- add-ons -----------------------------------------------------------------------------

  /** Installs an add-on, or refreshes its manifest if it is already there, keeping its place. */
  fun install(base: String, manifest: JSONObject) = write { state ->
    val at = state.addons.indexOfFirst { it.base == base }
    if (at >= 0) state.addons[at] = state.addons[at].copy(manifest = manifest)
    else state.addons.add(Addon(base, manifest))
  }

  fun uninstall(base: String) = write { state -> state.addons.removeAll { it.base == base } }

  fun setEnabled(base: String, enabled: Boolean) = write { state ->
    val at = state.addons.indexOfFirst { it.base == base }
    if (at >= 0) state.addons[at] = state.addons[at].copy(enabled = enabled)
  }

  /** Moves an add-on to [position]: catalogs show, and streams are listed, in this order. */
  fun move(base: String, position: Int) = write { state ->
    val at = state.addons.indexOfFirst { it.base == base }
    if (at < 0) return@write
    val addon = state.addons.removeAt(at)
    state.addons.add(position.coerceIn(0, state.addons.size), addon)
  }

  // ---- the library -------------------------------------------------------------------------

  /** A title as it should be remembered: from its meta or a catalog preview. */
  data class Title(val id: String, val type: String, val name: String, val poster: String?)

  /**
   * Where playback is. Near the end counts as watched: the video joins [Item.watched] and its
   * place is forgotten. A film then leaves "continue watching". A series stays, with its
   * progress on the episode just finished, so the title opens at the one after it: an
   * episode watched to the end must not take the series off, while one left after a minute
   * keeps it on.
   */
  fun recordProgress(
    title: Title,
    videoId: String,
    positionMs: Long,
    durationMs: Long,
    addon: String?,
    bingeGroup: String?,
    now: Long = System.currentTimeMillis(),
  ) = write { state ->
    val existing = state.items.firstOrNull { it.id == title.id }
    val base = existing ?: Item(title.id, title.type, title.name, title.poster, now)
    val finished = durationMs > 0 && positionMs >= durationMs * FINISHED_AT
    val updated = base.copy(
      name = title.name.ifBlank { base.name },
      poster = title.poster ?: base.poster,
      watched = if (finished) base.watched + videoId else base.watched,
      progress = if (finished && base.type == "movie") null else Progress(videoId, positionMs, durationMs, now),
      places = if (finished) base.places - videoId else base.places + (videoId to Place(positionMs, durationMs, now)),
      addon = addon ?: base.addon,
      bingeGroup = bingeGroup ?: base.bingeGroup,
    )
    if (existing == null) state.items.add(updated) else state.items[state.items.indexOf(existing)] = updated
  }

  fun setWatched(title: Title, videoId: String, watched: Boolean, now: Long = System.currentTimeMillis()) = write { state ->
    val existing = state.items.firstOrNull { it.id == title.id }
    val base = existing ?: Item(title.id, title.type, title.name, title.poster, now)
    val updated = base.copy(
      watched = if (watched) base.watched + videoId else base.watched - videoId,
      // A series marked watched where it stood stays on, as if it had been watched to the end.
      progress = base.progress?.takeUnless { watched && it.videoId == videoId && base.type == "movie" },
      places = if (watched) base.places - videoId else base.places,
    )
    if (existing == null) state.items.add(updated) else state.items[state.items.indexOf(existing)] = updated
  }

  fun setSaved(title: Title, saved: Boolean, now: Long = System.currentTimeMillis()) = write { state ->
    val existing = state.items.firstOrNull { it.id == title.id }
    when {
      existing != null -> state.items[state.items.indexOf(existing)] = existing.copy(saved = saved)
      saved -> state.items.add(Item(title.id, title.type, title.name, title.poster, now, saved = true))
    }
  }

  /** Off "continue watching", without marking anything watched. */
  fun dismissProgress(id: String) = write { state ->
    val at = state.items.indexOfFirst { it.id == id }
    if (at >= 0) state.items[at] = state.items[at].copy(progress = null)
  }

  fun remove(id: String) = write { state -> state.items.removeAll { it.id == id } }

  // ---- storage -----------------------------------------------------------------------------

  private fun <T> write(change: (State) -> T): T = synchronized(lock) {
    val state = read()
    val result = change(state)
    val sealed = sealer.seal(pad(encode(state).toString().toByteArray(Charsets.UTF_8)), ASSOCIATED_DATA)
    file.parentFile?.mkdirs()
    // Beside the file and renamed, so an interrupted write cannot leave half a library.
    val temp = File(file.parentFile, "${file.name}.tmp")
    temp.writeBytes(sealed)
    if (!temp.renameTo(file)) {
      file.delete()
      temp.renameTo(file)
    }
    cache = state
    result
  }

  private fun read(): State {
    cache?.let { return it }
    val state = if (file.isFile) {
      decode(JSONObject(String(unpad(sealer.open(file.readBytes(), ASSOCIATED_DATA)), Charsets.UTF_8)))
    } else {
      State(mutableListOf(), mutableListOf())
    }
    cache = state
    return state
  }

  companion object {
    private val ASSOCIATED_DATA = "watch/library/v1".toByteArray(Charsets.UTF_8)

    /** At or past this share of a video, it counts as watched. */
    const val FINISHED_AT = 0.92

    /** Turkish, then English, until the user says otherwise (CONTRACT.md). */
    val DEFAULT_LANGUAGES = listOf("tur", "eng")

    private fun encode(state: State): JSONObject = JSONObject()
      .put("version", 1)
      .put("addons", JSONArray().apply {
        state.addons.forEach { put(JSONObject().put("url", it.base).put("manifest", it.manifest).put("enabled", it.enabled)) }
      })
      .put("items", JSONArray().apply {
        state.items.forEach { item ->
          put(JSONObject()
            .put("id", item.id).put("type", item.type).put("name", item.name).put("poster", item.poster ?: JSONObject.NULL)
            .put("addedAt", item.addedAt).put("watched", JSONArray(item.watched.sorted()))
            .put("progress", item.progress?.let {
              JSONObject().put("videoId", it.videoId).put("positionMs", it.positionMs).put("durationMs", it.durationMs).put("at", it.at)
            } ?: JSONObject.NULL)
            .put("places", JSONObject().apply {
              item.places.toSortedMap().forEach { (videoId, place) ->
                put(videoId, JSONObject().put("positionMs", place.positionMs).put("durationMs", place.durationMs).put("at", place.at))
              }
            })
            .put("stream", JSONObject().put("addon", item.addon ?: JSONObject.NULL).put("bingeGroup", item.bingeGroup ?: JSONObject.NULL))
            .put("saved", item.saved))
        }
      })
      .put("languages", JSONArray(state.languages))
      .put("torrents", JSONArray().apply {
        state.torrents.forEach { t ->
          put(JSONObject().put("infoHash", t.infoHash).put("name", t.name).put("wanted", JSONArray(t.wanted))
            .put("destination", t.destination).put("addedAt", t.addedAt).put("taken", JSONArray(t.taken.sorted()))
            .put("state", t.state))
        }
      })

    private fun decode(json: JSONObject): State {
      val addons = mutableListOf<Addon>()
      val a = json.optJSONArray("addons") ?: JSONArray()
      for (i in 0 until a.length()) {
        val o = a.optJSONObject(i) ?: continue
        addons.add(Addon(o.optString("url"), o.optJSONObject("manifest") ?: JSONObject(), o.optBoolean("enabled", true)))
      }
      val items = mutableListOf<Item>()
      val list = json.optJSONArray("items") ?: JSONArray()
      for (i in 0 until list.length()) {
        val o = list.optJSONObject(i) ?: continue
        val p = o.optJSONObject("progress")
        val s = o.optJSONObject("stream")
        items.add(Item(
          id = o.optString("id"), type = o.optString("type"), name = o.optString("name"),
          poster = if (o.isNull("poster")) null else o.optString("poster").ifBlank { null },
          addedAt = o.optLong("addedAt"),
          watched = o.optJSONArray("watched")?.let { w -> (0 until w.length()).map { w.optString(it) }.toSet() }.orEmpty(),
          progress = p?.let { Progress(it.optString("videoId"), it.optLong("positionMs"), it.optLong("durationMs"), it.optLong("at")) },
          // A library written before there were places has the one in its progress.
          places = (o.optJSONObject("places")?.let { all ->
            all.keys().asSequence().mapNotNull { videoId ->
              all.optJSONObject(videoId)?.let { videoId to Place(it.optLong("positionMs"), it.optLong("durationMs"), it.optLong("at")) }
            }.toMap()
          } ?: emptyMap()).let { places ->
            if (p == null || places.containsKey(p.optString("videoId"))) places
            else places + (p.optString("videoId") to Place(p.optLong("positionMs"), p.optLong("durationMs"), p.optLong("at")))
          },
          addon = s?.takeUnless { it.isNull("addon") }?.optString("addon")?.ifBlank { null },
          bingeGroup = s?.takeUnless { it.isNull("bingeGroup") }?.optString("bingeGroup")?.ifBlank { null },
          saved = o.optBoolean("saved"),
        ))
      }
      val languages = json.optJSONArray("languages")?.let { l -> (0 until l.length()).mapNotNull { l.optString(it).ifBlank { null } } }
      val torrents = mutableListOf<Torrent>()
      val t = json.optJSONArray("torrents") ?: JSONArray()
      for (i in 0 until t.length()) {
        val o = t.optJSONObject(i) ?: continue
        val hash = o.optString("infoHash")
        if (hash.isBlank()) continue
        fun ints(key: String) = o.optJSONArray(key)?.let { a -> (0 until a.length()).map { a.optInt(it) } }.orEmpty()
        torrents.add(Torrent(
          infoHash = hash,
          name = o.optString("name"), wanted = ints("wanted"),
          destination = o.optString("destination", "public"), addedAt = o.optLong("addedAt"),
          taken = ints("taken").toSet(), state = o.optString("state", "downloading"),
        ))
      }
      return State(addons, items, languages?.ifEmpty { null } ?: DEFAULT_LANGUAGES, torrents)
    }

    /** Padded before sealing, so the file's size does not count what was watched. */
    private fun pad(content: ByteArray): ByteArray {
      val bucket = 4096
      val out = ByteArray(((content.size + 4) / bucket + 1) * bucket)
      out[0] = (content.size ushr 24).toByte()
      out[1] = (content.size ushr 16).toByte()
      out[2] = (content.size ushr 8).toByte()
      out[3] = content.size.toByte()
      content.copyInto(out, 4)
      return out
    }

    private fun unpad(padded: ByteArray): ByteArray {
      val length = ((padded[0].toInt() and 0xff) shl 24) or ((padded[1].toInt() and 0xff) shl 16) or
        ((padded[2].toInt() and 0xff) shl 8) or (padded[3].toInt() and 0xff)
      require(length in 0..(padded.size - 4)) { "the watch library is damaged" }
      return padded.copyOfRange(4, 4 + length)
    }
  }
}
