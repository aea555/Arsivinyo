# Changelog

All notable changes to this project are documented here. Format based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versioning follows [SemVer](https://semver.org/spec/v2.0.0.html) with `-beta.N` prerelease suffixes.

## [Unreleased]

## [4.2.0-beta.7] — A series stays in Continue watching

Both apps: a series no longer leaves Continue watching when an episode ends. The phone is
4.2.0-beta.7 and the Mac 4.1.6.

### Fixed
- Phone and Mac: a series left Continue watching each time an episode was watched to the
  end, while a title left after a minute stayed for good. Finishing an episode cleared the
  series' place, and the place is what keeps a title there. A series now stays, at the
  episode just finished, and opens at the one after it: on the phone with its streams, on
  the Mac at its season. Its poster shows no bar while it waits. An episode marked watched
  by hand keeps the series there too. A film watched to the end still leaves.

### Added
- Phone: a long press on a title in Continue watching takes it off, after asking. Nothing is
  marked watched. The Mac has this on its right-click menu already.

## [4.2.0-beta.6] — Private downloads from the notification ask for the vault

One fix. The Mac is unchanged, and stays 4.1.5.

### Fixed
- Phone: a private download started from the notification while the vault was locked
  downloaded the whole video and then failed to write it into the vault. Nothing asked for
  the unlock: only a download started from the app was checked. The notification's capture
  screen now shows the vault's unlock prompt before it starts a private download, for a link
  from the clipboard and one typed into the notification's "Add URL" field. The download then
  holds the vault open until the video is in. Refused, the screen says so and keeps the link.
  "Add URL" now opens that screen, because from Android 12 a notification action handled in
  the background may not show a prompt.

## [4.2.0-beta.5] — Two-part episodes, and a paused picture

Both apps: the next episode after a two-part one, and a paused video without its controls.
The phone is 4.2.0-beta.5 and the Mac 4.1.5.

### Fixed
- Phone and Mac: Next Episode could start the same video again from its beginning, under the
  next episode's name. A two-part episode is often one file ("S04E01-E02"), and the add-on
  gives both parts that file, so the second part opened the file already playing. An
  episode in the same file as the one playing is now passed over, to the one beyond it, going
  forward and going back.

### Changed
- Phone and Mac: the player's controls no longer stay on screen while a video is paused.
  They fade as they do while it plays, and a tap on the phone or a click on the Mac hides
  them and another brings them back, as moving the pointer does on the Mac. They stay while a
  menu is open, while an error is shown, and at the end of a video, where the next episode
  is chosen.

## [4.2.0-beta.4] — Videos into the vault from the gallery

One fix, and the vault's messages made visible. The Mac is unchanged, and stays 4.1.4.

### Fixed
- Phone: a video imported into the vault from the gallery was never saved, and nothing
  said so. The photo picker covers the app, which is the app going to the background, and
  the vault locks there: it was locked by the time the video was chosen. The import now
  holds the vault open from the picker until the video is in (for at most ten minutes
  while the picker is open). The picker opens from the app itself, as the memes import
  does, and no longer from a screen of its own, which the picker's result could miss.
- Phone: the vault screen showed its messages only while the vault was empty or locked,
  so with videos in it, no failure of an import, a delete or a copy to the gallery was
  ever seen. They show above the list now, until tapped away. A failed import is also
  written to the failure log, by its kind only.

## [4.2.0-beta.3] — The screen turns when you say

The player no longer turns the screen by a video's shape: a button chooses how it is held.
The Mac is unchanged, and stays 4.1.4.

### Changed
- Phone: the player no longer turns the screen for a video's shape. It turned landscape for
  a wide video and upright for a tall one, with no way to say otherwise, and turned again
  under the viewer each time a queue went from one kind to the other. A button in the
  player now chooses, for every video and every player, and the choice is kept: the screen
  follows the phone as it is turned (where Android's auto-rotate is on), or stays in
  landscape, or stays upright. It follows the phone until chosen otherwise.

## [4.2.0-beta.2] — The app closing as it opens

One fix, for a fault older than the beta: the app could close a moment after it was opened.
The Mac is unchanged, and stays 4.1.4.

### Fixed
- Phone: the app could close about two seconds after it was opened, several times in a row
  ("Context.startForegroundService() did not then call Service.startForeground()"). The
  download notification's service could be stopped before it had gone to the foreground:
  by a start that asked it to stop, and by its stopping itself outright while another
  start, asking it to run, was still on its way. Every start now takes it to the
  foreground first, and it stops by the start that asked.

## [4.2.0-beta.1] — One player for videos and music, and whole playlists

The phone has a video library, and one player for it and for music: it stays over every
screen as a bar, and a video goes from the bar to the whole screen and back without
stopping. A playlist or an album is downloaded whole. A beta: the music player was replaced
outright and has had little use yet. The Mac is unchanged, and stays 4.1.4.

### Added
- Phone: a video library. "Videos" on the home screen lists every video the app saved, newest
  first, each with a picture, its length, who posted it and how far it was watched. A tap
  plays it in the same player as Watch's: it plays on with the screen off and in
  picture-in-picture, and resumes where it stopped. The list as shown is the queue: the
  player's buttons go to the video before and after, and at the end of one the next begins,
  with the screen off and in picture-in-picture too. A headset's and the lock screen's
  previous and next buttons work on it. A video taller than it is wide plays upright.
  Closing the player does not stop the video: it becomes small, in a bar at the bottom of
  every screen (above the home screen's navigation), and plays on there, picture and all.
  The bar pauses it, goes to the next and stops it, and its top edge is the line to seek
  on; a tap makes it the whole screen again, at
  once, since it is the same player resized. Another player starting (Watch, the vault,
  music) pauses it: one thing sounds at a time.
- Phone: repeat, in every player. A button in the player goes from off to this video again
  and again, and for a queue of the library, round the queue first. A Watch or vault
  player forgets it as it closes; the library's keeps it until the app does.
- Phone: back and forward 10 seconds in Android's own media control (the lock screen, the
  notification shade), for Watch and the library. From Android 13 the system draws that
  control from what the app declares, and left the standard rewind and fast forward out.
  In a queue the control is always back 10, previous, play, next, forward 10. A long press
  selects, to rename a video or delete it from the phone.

- Phone: playlists and albums. An address that is a playlist's or an album's own (YouTube,
  YouTube Music, a SoundCloud set, a Bandcamp album) downloads everything in it: the app
  reads the list, says how many it holds and asks, and each entry becomes a download of its
  own in the background queue, as songs with audio mode on and as videos without. One that
  fails does not stop the rest. As songs, they are gathered into a music playlist named
  after the album, in the album's order. The same album downloaded again fills the playlist
  it made before, and fetches only the songs that playlist no longer has; another playlist that only has the same name is left alone, and the new
  one is named apart from it ("Name (2)"). A
  video opened from a playlist is still that one video, and a channel is not taken as a
  playlist. The versions a preset makes of each song on download join the playlist with
  it. A playlist's address taken from the notification, the share sheet or another device
  is downloaded whole too, without being asked about: there is no screen there to ask on.

### Changed
- Phone: the player's controls dim the picture while they are up, so they can be read over
  a bright one.
- Phone: music plays in the same player as the library's videos. A song has the same bar at
  the bottom of every screen, with its cover in it, and the bar opens the large music
  player; the music screen's own small player is gone. A song and a video cannot sound at
  once: starting one replaces the other. The notification and the lock screen show the
  cover, and have back and forward 10 seconds. "Previous" goes by where the song is, not by
  how fast it is pressed twice: within its first three seconds it goes to the song before,
  after that to the song's beginning. The player the music had before
  (react-native-track-player) is removed.
- Phone: a downloaded video is saved to `Movies/Arsivinyo`, where it went to `DCIM`. The
  videos already in `DCIM` stay there, and are in the library as well.

### Fixed
- Phone: the vault could refuse to open with `PRIVATE_INDEX_UNREADABLE` after its time had
  run out: after a private download, say, with the vault not looked at for some minutes.
  Nothing was wrong with the vault. A session whose window had passed still said it was
  open until something asked it for the key, so the prompt, having succeeded, did not open
  it again, and the listing that followed was refused; and "locked" was reported as a
  listing that could not be read. The session's state is true to the clock now, and a
  locked vault says it is locked.
- Phone: a private download failed at its end with `PRIVATE_STORAGE_WRITE_FAILED` when the
  vault had locked by then. The vault is asked for as the download starts, and the download
  holds it open until it is done. One started from the share sheet has no screen to ask on,
  and still needs the vault open.

## [4.1.4] — A place in every episode, and cookies the easy way

Every episode keeps where it stopped, and the stream cache keeps the last few played. Cookies
come from a sign-in on the phone and from a browser on the Mac. The source is under the MIT
License. Both apps are 4.1.4.

### Added
- Mac: cookies from a browser. In Settings › Cookies, "From Browser" reads the cookies of
  Chrome, Safari, Firefox, Brave or Edge on this Mac and keeps, for every known site the
  browser is signed in to, a profile named after the browser, made the default. Only those
  sites' cookies are taken. macOS keeps a browser's data from other apps and gives no way to
  ask for it, so Arsivinyo has to be added to Full Disk Access once, by hand: when it is
  refused, the app says so and offers to open that page and to show itself in Finder, to be
  dragged into the list. Chrome then asks for the Keychain once.
- Phone: signing in for cookies. In the cookie settings a platform has "Sign in": its site
  opens in a window of the app, and once signed in the session is kept as that platform's
  cookie profile, encrypted like an imported file and made the default. Signing in again
  replaces it. The window's own copy of the session is wiped as it closes. For Instagram,
  Facebook, X, Reddit and TikTok; not YouTube, where Google refuses a sign-in from inside an
  app, and a cookie file is still the way.

### Changed
- The source is licensed under the MIT License, where it was GPL-3.0-or-later; versions up to
  4.1.3 stay as they were released. The built apps still include mpv and FFmpeg under GPLv3,
  so an APK or a disk image is distributed on GPLv3's terms.

### Fixed
- Both players: going to another episode and back lost the place in the first. The library
  kept one position for a whole series, the last episode's, and an episode reached by the
  player's buttons started from the beginning. Every episode started and not finished keeps
  its own place now, as many as there are, and is resumed from it however it is reached.
  The phone's player also writes the place down as it leaves an episode for another.

### Changed
- Both apps: the stream cache keeps the torrent that is playing and the three played before
  it whatever its size limit, so going back an episode does not fetch it again.

## [4.1.3] — Playing on out of sight, and the player's rough edges

On the phone, Watch plays on with the screen off and in picture-in-picture, the player goes
from episode to episode without leaving, and music no longer costs a tenth of a processor
core behind the app. On both apps, subtitles' size and weight can be set, and memes are an
experimental feature, off until turned on. Both apps are 4.1.3: the phone from 4.1.0, the Mac
from 4.1.2.

### Added
- Watch on the phone: a video plays on with the screen off or another app in front, as sound
  only, with a notification and the lock screen to pause and seek from; a headset's buttons
  work too. A call or another player pauses it, as does pulling the headphones out. Vault
  videos still pause when out of sight, and are named nowhere.
- Watch on the phone: picture-in-picture. Leaving the app while a video plays shrinks it into
  the small window (by itself from Android 12; the player also has a button), and closing
  that window pauses the video.

- Both players: subtitles' size (four steps) and weight (bold or not), in the subtitles menu,
  kept for every video from then on. The size they had is the smallest; they are a step
  larger to begin with. A styled (ASS) subtitle is scaled as well, but keeps the weight it
  was made with.
- Both players: buttons for the episode before and the one after, beside the seek buttons,
  for a series. The episode playing carries on until the other is found. The Mac's came a
  commit after the phone's, in the same version.

### Fixed
- Phone: once music had played, the app's timers went on running behind it for as long as it
  lived: its main thread woke on every frame of the screen (123 times a second at 120 Hz,
  about a tenth of a processor core, measured), and every timer in the app kept firing
  unseen. React Native keeps timers going while a headless task runs; the music player's
  service starts one, which is over at once, and in the new architecture React Native has
  no module through which JavaScript can say so (it is only in the old one's list), so the
  task counted as running for good. The app brings that module itself. "Previous" on the
  lock screen no longer waits on a timer: one press restarts the song at once, a second
  within a third of a second goes to the song before.
- Phone music: left open on the full player, the app came back from the background, or from
  the screen being off, seconds behind the song. Timers go on running behind the app while
  music plays, so the player kept reading the position four times a second and animating
  the bar unseen (about half a processor core, measured), and each of those updates waited
  to be drawn until the app came back. It reads the position only while it is in front.
- Phone music: tapping a few songs one after another could show the list's first song as
  the one playing for a moment before the one tapped. Every tap emptied the queue, filled
  it with the whole list and then skipped to the song, so the player was on the first song
  in between, and taps close together ran into each other. A tap in the list that is
  already queued only skips to the song; a new list is queued around the song tapped, which
  plays from the start; and taps wait their turn, only the last of those waiting played.
- Phone music: in a playlist, the bar for selected songs broke "1 selected" into a letter a
  line. A playlist adds a button to the bar, and the count was the one part of the row that
  could give way. The bar is two rows now, the count above the actions.
- Phone music: the bar that shows a preset being applied covered the mini player. Both sat
  at the same place at the bottom. A message, the preset bar and the mini player (or the
  selection bar) are stacked now, one above the other.
- Both players: skipping ten seconds forward near the end of a video went back instead, to
  the last keyframe, and the end had to be watched again before the next episode could be
  chosen. A skip was a keyframe seek, and past the end the nearest keyframe is behind. Skips
  are exact now, so one past the end ends the video.
- Phone player: the next episode showed the title's page for a moment, upright, before the
  player came back. The player closed and the page opened it again. The player now finds the
  next episode's stream and plays it itself, without closing; when it cannot (another add-on,
  a stream that has to be chosen), the page still does.
- Phone player: the status bar could come back over a playing video and stay there until the
  next one. The bars were hidden once, as the player opened, and nothing hid them again when
  the system brought them back. They are hidden again whenever the window returns or they
  show by themselves.
- Phone player: after "next episode" the screen could be left upright with the bars showing,
  or the rest of the app left in landscape afterwards. Each player put back the orientation
  it had found, and the new player can be on screen before the old one has left; the old one
  leaving then undid the new one's fullscreen. Fullscreen is kept by count now, and only the
  last player to leave restores the screen.

### Changed
- Memes are an experimental feature now, opted into in Settings on each app and off until
  then. Off, a download no longer joins the collection, nothing asks for tags, and the app
  shows no way into Memes. What the collection already holds is kept, backups still carry
  it, and a paired device can still send to it; turning the option on shows all of it again.
- Phone player: the position of a Watch video is written to the library by the player
  itself, not by the screen: React Native runs no timers while the app is out of sight, where
  the video now plays on.

## [Mac 4.1.2] — Downloads on any Mac

The Mac app carries its own download engine. The Mac app alone moves to 4.1.2; the phone
stays at 4.1.0.

### Fixed
- Mac: downloads worked only on the Mac the app was built on. The engine was looked for in
  the repository, with Python and ffmpeg from Homebrew; elsewhere the app said the engine
  was not set up. The app carries its own now: Python, yt-dlp, curl_cffi, ffmpeg and
  ffprobe, each binary signed. A yt-dlp picked in Settings is kept in Application Support.

### Added
- Mac: `scripts/dmg.sh` packages the app as a disk image to drag into Applications.

## [Mac 4.1.1] — The player at the end of an episode

Fixes to the Mac player once an episode ends. The Mac app alone moves to 4.1.1; the phone
stays at 4.1.0.

### Fixed
- Mac player: once an episode had ended, the player was stuck on its last frame, even for
  another episode chosen afterwards: closing the window stopped mpv, and SwiftUI keeps the
  window's player when it opens again, so nothing was left to play with. A closed player
  starts mpv again for the next video.
- Mac player: Next Episode did nothing for an add-on whose streams are torrents, such as
  Torrentio: torrents were left out of the choice. It takes the stream of the same binge
  group, else the add-on's first, and says why when there is none. At the end of an
  episode the next one starts by itself after eight seconds, unless cancelled.
- Mac player: the next-episode panel sat over the play and seek buttons; it is in the lower
  corner now. While a video loads the spinner takes the play button's place instead of
  being drawn under it, and the seek bar no longer shows the last video's time.
- Mac player: the next episode, or any video opened in a player already showing one, started
  paused if the one before had ended or been paused. A new video plays.

## [4.1.0] — Sending music and playlists between devices

Music and whole playlists go between paired devices in both directions, a device's playlists
can be browsed and taken, and a track the other device already has is never sent twice. Both
apps carry 4.1.0. `versionCode` → `40100`.

### Added
- Music going to or coming from a paired device shows on every screen of both apps, not
  only in Devices: a bar with the device, "3 of 12" for several, and how far the one in
  flight is; clicking it opens Devices. The phone also shows it in a notification, for when
  the app is in the background. Names of tracks are never shown. Each offer carries its
  place in the batch (`shared/pairing/PROTOCOL.md`).
- Mac: Send Music… offers your playlists as well as tracks.
- Mac: music is sent to a paired device from Devices, with Send Music…, which picks any
  number of tracks from the library. Several go one after another, with how far it is.
- **Sending playlists.** A whole playlist goes to a paired device, Favorites too, and the
  device makes it: on the Mac from the playlist's menu in the sidebar (Send to), on the phone
  from Devices, where a playlist is sent with a tap. Tracks arrive in the playlist's order and
  join the playlist of the same name, made if there is none. A track the other device already
  has is not sent again; it only joins the playlist. Both directions. Browsing a paired
  device shows its playlists above its tracks, and Get takes a whole one.
  `shared/pairing/PROTOCOL.md` has the `playlist` field, the `have` answer, the `playlists`
  listing and `get` by playlist.
- Phone: several tracks sent to a device go one after another, with how far it is.

### Fixed
- Phone: the music library stayed as it was while tracks came in from a paired device, until
  the screen was opened again. It updates as each one arrives, and as a playlist fills.
- A track made with a preset (Slowed + Reverb and the like) showed its artist as unknown,
  on both apps. On the phone, reconciling the library with MediaStore replaced a stored
  artist with MediaStore's "<unknown>" whenever MediaStore had not read the file's tags; it
  now only fills a blank and never takes "<unknown>". On the Mac, FLAC's tags (Vorbis
  comments) were never read, so every FLAC came in without an artist and every render of
  one inherited none. Both apps repair what is already in the library: a render takes its
  source's artist, and an original reads its file again. A track sent between devices
  carries its title and artist, used where the file has none.
- Mac: a playlist's menu in the sidebar showed only New Playlist…: a menu on the Playlists
  section replaced every playlist's own, so Rename, Delete and Send to were never seen. New
  Playlist… is in each playlist's menu now.
- Mac: Music's Send to appeared only while a device was connected, and sent only the first
  of the selected tracks. It lists every paired device, greys the ones not connected, and
  sends them all.
- Mac: Download's Video or Audio went back to Video whenever another section was opened. It
  is kept, and remembered across launches.

## [4.0.0-beta.1] — Device pairing, memes, Watch and torrents, and the Mac app

Two devices pair and send files to each other; memes are collected, tagged and grouped by
face; Watch plays Stremio add-ons' streams and torrents in mpv; and the Mac app reaches the
phone's features with its own native interface. The major version moves because the app is
no longer a downloader alone. The Mac app carries the same version. `versionCode` → `40000`.

### Added
- **Device pairing.** Two devices you own, on the same network, exchanging files directly
  — no cloud, no account, no relay. The desktop app implements the whole protocol:
  discovery over mDNS, a pairing ceremony where both screens show the same six digits, a
  TLS connection, and the four verbs (`list`, `get`, `put`, `download`). Both apps now
  implement it: on the phone there is a **Devices** screen in Settings that lists what is
  on the network, runs the ceremony, and sends or fetches a track. A URL a peer sends is
  shown for you to accept rather than downloaded on its own.
- Each device now has a permanent Ed25519 identity. Its public key *is* the device; the
  SHA-256 of that key is the fingerprint shown when pairing. The vault is deliberately not
  reachable over this channel: it stays confined to the device that made it, and a
  `.avsbck` backup remains the only way to move its contents.
- **Memes.** Every video or image you download, and anything you import from the photo
  picker, joins a collection with the post it came from: platform, account and caption.
  A download is found by a word of its caption with no tagging at all, and "laubalilik",
  "LAUBALİLİK" and "laubalılık" find the same meme. Tags are free and carry any number of
  facets (reaction, vibe, emotion, action, context); people are labels of their own. A
  notification after a download opens the new meme for tagging; the untagged ones wait in
  an inbox and review mode goes through them one by one; a selection is tagged in one go.
  A meme can be moved into the vault, and its labels go with it into a second index under
  the vault's key. Sends to a paired device and backups carry memes with their labels by
  name, so the Mac merges them into its own. `shared/memes/CONTRACT.md` is the contract.
- **Faces in memes.** Every meme is looked at for faces in the background, and the faces of
  one person are grouped. Name a group once and every meme with that face is labelled with
  that person, past and future: sure matches on their own, close ones as "Is this …?". A
  "no" is remembered, and a label added by hand is never taken off. Nothing leaves the
  phone to do this: YuNet and SFace run on the device through ONNX Runtime, from the same
  C++ the Mac runs (`shared/faces`), so a person named on one device is recognised on the
  other once a meme or a backup carries them across. Needs Android 9 or later; adds about
  20 MB to the app. A person can be renamed (to someone else's name, and the two become one)
  or deleted, which takes their name off every meme and leaves their faces unnamed again.

- **Watch.** Catalogs and streams from Stremio add-ons, which work unchanged: install one
  from its address, and its catalogs appear as rows on a board, searchable across add-ons.
  A title's page shows its details, its seasons and episodes, and every add-on's streams for
  the one picked, each add-on answering on its own so a slow one holds nothing up. Direct
  links play as they are; web pages, YouTube and trailers go through yt-dlp first, which
  hands the player the best video up to 1080p and the best audio as two files, so playback
  starts within half a second of the player opening. Continue watching, a list of your
  own, watched marks, and the next episode from the same source. The library and the
  add-on addresses, which often carry an account key, are encrypted at rest. Add-ons can
  be discovered from Stremio's own official and community lists, which the installed
  add-ons publish; configurable ones open their settings page, whose Install link
  (`stremio://`) comes back to Arsivinyo and is installed after asking. Torrent streams
  come in a later phase (`shared/watch/CONTRACT.md`).
- **The player is mpv**, on both apps, for add-on streams and vault videos alike. MKV, HEVC,
  AC3, DTS and styled ASS subtitles play, which the system players could not do; the vault
  plays a private MKV without writing it out in the clear. The controls are Arsivinyo's:
  play, ten seconds either way, a seek bar, audio track, subtitle track, subtitle delay and
  speed; on the phone it is fullscreen in landscape and pauses when the app goes to the
  background. Subtitles come from the file, from the stream, and from add-ons that have
  them (OpenSubtitles, say), in your preferred languages — Turkish, then English, until you
  change them on the add-ons screen. The best one loads by itself when the file has nothing
  as good. Adds about 24 MB of native libraries to the phone app, and needs Android 8 or
  later.
- **Torrents**, on both apps, through one engine (libtorrent, built from source for both):
  - **Streaming.** Torrent streams from add-ons play: the file starts while it downloads, a
    seek fetches what is under it first, and the right file is picked by itself. What was
    streamed stays in a cache (4 GB on the phone, 10 GB on the Mac, a setting), the least
    recently watched going first.
  - **Downloading.** Magnet links and .torrent files, opened from elsewhere, pasted, or a
    stream's "Download" (a long press on the phone, the context menu on the Mac). The files
    are listed with sizes to pick from; each lands in Download/Arsivinyo (the Mac's download
    folder), or is encrypted into the vault as it finishes, its plaintext deleted then. A
    download carries on where it stopped after the app is closed or killed, and shows in the
    download notification as "Downloading 2 torrents", never by name.
  - **Sharing back.** A finished torrent is shared until it has uploaded its size once (a
    setting: never, 0.5, 1 or 2 times), only while the app is open, and on the phone not on
    mobile data unless allowed.
  - **The heads-up.** Before the first torrent, a note that everyone in a torrent sees this
    device's address, recommending a VPN; where torrents are, a notice when none appears to
    be on. Neither stops anything.
- **Recommended add-ons.** One tap on the empty Watch screen, or on the add-ons screen,
  installs a set of public community add-ons: Cinemeta and Streaming Catalogs for what to
  watch, Torrentio, TorrentsDB and ThePirateBay+ for streams over torrents, and OpenSubtitles
  for subtitles. Only missing ones are installed, and a configured add-on from the same host
  is kept. Both apps; the set is in `shared/watch/CONTRACT.md`.
- While a torrent stream opens, both apps show what it is doing under the spinner: "Finding
  peers… 12 connected" while its file list comes, then its peers and speed until the first
  frame. Opening takes 5 to 70 s depending on the swarm; a bare spinner looked like a hang.
- Mac: rows of posters in Watch have buttons that page them sideways, for a mouse wheel,
  which cannot scroll them.
- **Mac themes.** The phone's colour themes, in Settings › General. "Mac", the default, is a
  regular Mac app. A theme colours all of it: the window, the sidebar and its icons, the
  toolbar, forms, the accent, and tables striped in the theme's two tones as Finder stripes
  them. No public API colours a table's stripes, so the app answers one private NSTableView
  method with the theme's colours; with "Mac" it is untouched.

### Changed
- The app is named **Arsivinyo**, not "Arsivinyo Local", and its deep-link scheme is
  `arsivinyo://`. "Local" described a downloader with no backend, which stops being the
  distinguishing fact now that a desktop app and device pairing are planned. The
  `applicationId` is untouched at `com.arsivinyo.local`, so the vault, the music library
  and settings survive the upgrade.
- The repository is `Arsivinyo`, and this app now lives in `mobile/` so `desktop/` and
  `shared/` can join it. npm commands run from `mobile/`.

### Fixed
- Mac player: the player window could not go full screen. A SwiftUI Window scene is made
  with full screen turned off, and turns it off again whenever it updates the window, so the
  green button only zoomed it; the player turns it back on each time. It goes full screen now,
  from the green button, a button in the controls, F or a double click; Esc leaves it.
- Mac player: a window made bigger after a video started showed the picture at its old size
  in a corner. MPVKit's MoltenVK context sizes mpv's output only when the video's parameters
  change, so once a resize settles, and only when mpv draws at another size, the player
  converts the picture to a pixel format it is not in and back, and mpv draws at the new
  size: measured, 1280×720 in a 3200×1736 layer before, 3200×1736 after, decoded in hardware
  or in software, and the same in and out of full screen.
- Mac: Watch had no search field. It was attached around Watch's own navigation stack, where
  the split view's toolbar never showed it; it is on the stack's root now.
- Mac: the vault's lock is in the toolbar only where the vault is used (Download, Torrents,
  Memes, Vault), not on Music, Watch or Devices.
- Phone player: subtitles lost their spaces and drew ı, ş and ğ apart from their words.
  libass has no fonts of its own on Android; the app now ships Noto Sans for it.
- Subtitles from add-ons ran late when they were made for another release. Within a
  language, one whose release name matches the file being played now comes first, on both
  apps, and the subtitle delay is at the top of the phone's subtitles menu.
- Phone player: menus close with their close button, a tap beside them, or a back swipe. The
  ±10 s buttons look like what they do, and a double tap on the left or right of the picture
  seeks. The spinner takes the pause button's place, in the middle of the screen. While a
  video plays, a back swipe asks for a second one before it closes the player.
- Phone: the keyboard covered the add-on filter in Discover. The screen now makes room for it
  and brings the filter to the top when it is focused.
- Mac: the presets list in Settings had a hover highlight cut off at a fixed width. Presets is
  one form now, with a picker for the preset, and the system draws the highlight.
- Torrent downloads from a magnet stalled while their files were chosen, and on the phone
  never got their file list: the waiting torrent lost its peers. It now fetches nothing but
  its file list until the files are chosen, then starts afresh and finds its peers at once.
- Mac: denying the Keychain's prompt for the watch library's or the memes index's key made
  the app replace that key, which left what it sealed unreadable. Only a key that is not
  there is made anew now; a refusal is an error. A library its key cannot open is moved
  aside, kept, and a fresh one starts, instead of failing every add-on and torrent. The app
  is signed with an Apple Development identity (a free Personal Team), kept in a keychain of
  the app's own that `mac/scripts/bundle.sh` signs from: the Keychain recognises the app by its
  Team ID, so it no longer asks again after every build, whoever runs the build. Links opened from elsewhere (magnet:, stremio://)
  go to the open window instead of opening a second one.
- The wheel verifier no longer reports a failure of `unzip` as a corrupt wheel. One
  condition covered both, so a transient tool failure accused the wheel while its
  checksum passed.

## [2.6.0-beta.1] — Concurrent downloads, and an audio save that finishes

Downloads no longer run one at a time, and saving a long audio track no longer takes
hours. `versionCode` → `20600`.

### Added
- **Downloads run at the same time.** A download used to hold the whole pipeline from the
  first network byte to the last write, so the CPU was idle through a ten-minute transfer
  and the network was idle through a five-minute transcode. Each stage now takes a permit
  from its own gate and gives it back before asking for the next, which lets one download
  be written to disk while others are still arriving. Waiting downloads are admitted
  shortest-first, so a three-minute song shared during a long download does not sit behind
  it, with aging so a long one cannot be starved indefinitely.
- **A Kotlin typecheck that needs no Gradle** — `npm run typecheck:kotlin`. The existing
  test script can only compile sources with no Android dependency; this covers the rest by
  putting `android.jar` and the already-extracted AAR classes on the compiler classpath.

### Changed
- **The queue limit is gone.** Sharing a fourth link was refused with "queue is full",
  because a hard-coded three bounded a list of URL strings that had nothing to do with how
  much the app could handle. There is no separate waiting list any more: a share becomes a
  download immediately and waits at a scheduler gate. What remains is a runaway guard far
  above anything reachable by hand.
- The notification reports how many downloads are running and their combined progress,
  rather than picking one to represent them all, and its stop button stops all of them.
- The home screen tracks each download separately, with its own progress bar, rate and
  cancel button, instead of one set of fields that two downloads would fight over.
- **Five downloads work at once instead of three.** Each FFmpeg process is single-threaded,
  so this is also how many of the phone's eight cores a batch of long transcodes can put to
  work; at three, a queue of four took two passes to clear while five cores sat idle.
- **An M4A download asks for a source that is already AAC**, so yt-dlp copies the stream
  into the container instead of re-encoding it. The bundled FFmpeg encodes FLAC at about
  143x realtime but AAC at only 23x, so an eight-hour track cost roughly 21 minutes of
  transcoding where a remux costs seconds. It also stops a needless quality loss: the
  previous selection took YouTube's Opus stream and re-encoded it to AAC, a second
  generation of lossy compression to arrive at a similar bitrate.

### Fixed
- **Saving a long audio track took hours.** The download was copied into the music library,
  the local copy deleted, and the preset renderer then copied the identical bytes back out
  of the library to get a file FFmpeg could open — every one of those crossings going
  through MediaProvider's FUSE layer, which charges per write syscall. Renders now read the
  downloaded file directly, and when *keep original* is off the original is never filed at
  all, since it only existed to be deleted afterwards. A track that could not be rendered
  is still filed, so a failed render never costs the audio.
- The copy into the music library uses a 1 MB buffer, matching the vault. At the previous
  64 KB a one-gigabyte track cost about 17,000 round trips into MediaProvider instead of
  about 1,100.
- The music library's lock no longer covers the file copy, only the index write. A save
  used to freeze every other library operation — including plain reads — for its whole
  duration.
- Progress is reported for every download. The watcher checked whether its task was *the*
  active one, which at most one download could be, so the others showed no progress at all.
- Two downloads can no longer be attributed each other's diagnostics. The Python worker
  kept them in one module-level dictionary that every result payload was built from, so a
  second download could overwrite the first's URL and attempt trace, and starting one wiped
  the other's trace mid-flight.
- Orphaned staged downloads are swept at startup. These are whole media files, so one left
  behind by a process death was gigabytes.
- The APK no longer carries the x86_64 FFmpeg binaries. They exist for the opt-in emulator
  build and were being packaged into every phone build, which cost 14.4 MB of a 94 MB APK.

## [2.5.0-beta.1] — Encrypted whole-app backup and restore

Export the vault, the music library, the preferences and the cookie profiles into one
encrypted `.avsbck` file, and restore them on any device. `versionCode` → `20500`.

### Added
- **Whole-app backup and restore.** A single `.avsbck` container holds four independent
  sections — private vault, music library, preferences, cookie profiles — each encrypted
  separately and each selectable on both export and import. The file goes wherever the
  system file picker points; nothing is uploaded anywhere.
- **Argon2id for the key, AES-GCM for the content.** A backup can sit on storage for years,
  which is the threat model where an attacker gets unlimited offline guesses, so the key
  derivation is memory-hard: every guess costs an attacker the same 64 MB it costs the
  device. The content uses the same streaming cipher that already protects the vault, in
  1 MB segments, so a multi-gigabyte video is never held in memory.
- **Password or passphrase.** A password needs 14 characters and no particular symbols —
  length protects far better than character classes, and `Password1!` satisfies every
  classic rule while being trivially guessable. A passphrase is 4 to 12 words with a
  separator of your choosing, and can be generated from a 256-word list at exactly 8 bits
  per word using the platform's cryptographic random source.
- **The import describes a file before asking for anything.** The header is plaintext, so
  the screen can show what a backup holds and which kind of secret it wants. Item names and
  metadata live inside the encrypted region, so a backup reveals roughly how much it holds
  and nothing about what.
- **Duplicates are skipped by content, not by name.** Restoring twice is safe, and an
  interrupted restore is finished by simply running it again.
- **A backup keeps running in the background.** It holds the foreground service like a
  download does, and the screen reattaches to a job that started before it was opened.

### Changed
- An export overlaps reading with encrypting instead of doing them in turn, which cut a
  13 GB export from 79.8 s to 47.6 s on the reference device.

### Notes
- Restoring never overwrites: a cookie profile already on the device is left alone, so a
  restore cannot replace a session you have signed into since the backup was made.
- Vault videos and cookie profiles are re-encrypted for the backup rather than copied. Their
  stored form is bound to the device keystore and would be unreadable anywhere else —
  including on the same phone after reinstalling.

## [2.4.0-beta.1] — Audio presets (native C++ DSP)

Apply Slowed + Reverb, Nightcore or Bass Boost to any track, and download audio losslessly. `versionCode` → `20400`.

### Added
- **Audio presets, rendered by a native C++ DSP module.** A new `libaudiopresets.so` owns the signal processing: a fractional resampler for the rate control, a Schroeder-Moorer reverb, RBJ shelving EQ, and a lookahead limiter. The bundled FFmpeg is used only for container and codec work — it decodes to raw float on a pipe, the DSP processes it, and a second FFmpeg encodes the result. The rate control resamples without pitch correction, so tempo and pitch move together; that is what makes "slowed" sound slowed rather than time-stretched.
- **Three built-in presets** — Slowed + Reverb, Nightcore, Bass Boost — plus **user-created presets** with a name and eleven sliders. Built-ins can be adjusted and restored to their shipped values; user presets can be renamed, changed and deleted. Every destructive action confirms first.
- **Apply to one track or many.** Long-press to select, then the wand button. A single track is just a batch of one, so both use the same path.
- **Auto-applied presets on download.** Choose in Settings what an audio download produces: the original, and/or one track per selected preset. One download can therefore create several library entries. At least one option must stay selected.
- **Batch renders survive the app being stopped.** The queue is written to disk after every job and the foreground service is held for the duration, so a swipe from recents — or a real process death — does not lose the remaining work.
- **Track metadata**, in a sheet from the library (single selection only) and as a section below the player controls. Shows format, quality tier, duration, size, date, and file name; a rendered track also names its preset and its source track.
- **A badge on rendered tracks**, read from the recorded `presetId` rather than the title, so it survives a rename.

### Changed
- **Audio downloads are now 16-bit FLAC with TPDF dither** instead of M4A/AAC 256k, with a **"Lossless downloads"** setting to switch back. Every source is already lossy, so encoding to AAC again stacked a second generation of loss for no benefit; FLAC keeps exactly what the decoder produced at roughly 3x the size. Sample rate is no longer pinned — a 48 kHz source stays at 48 kHz rather than being resampled to 44.1 kHz.
- **A preset render matches the quality tier of its source.** A lossless source gives FLAC; a lossy source gives AAC at 320k, above the downloader's 256k because that render is a second generation. FLAC recovers nothing a lossy encoder discarded, so inflating an already-lossy track would triple its size for no gain.
- The music library shows each track's format, with lossless called out in the accent colour.
- `ConfirmModal` moved into `src/components` and is now shared by the library and settings.

### Fixed
- Chaquopy could not build on a host whose default Python is 3.13 or newer: its bundled pip imports the `cgi` module, which Python removed. The plugin now finds a suitable interpreter for pip, independently of the Python the app targets.
- Sheets did not scroll and their sliders did not respond to a drag, because a `Pressable` ancestor took the touch responder. Affects every sheet, not only the preset editor.
- The dim layer behind a sheet did not cover the screen once the keyboard opened.

### Internal
- 82 host checks for the C++ DSP and render pipeline (`npm run test:dsp`), and 30 for the preset rules (`npm run test:presets`). One test compares the parameter ranges against the clamps in `preset_params.cpp`, where a mismatch would otherwise silently disable a slider's range.
- The Python tests no longer report success when the module fails to import — that previously hid a real defect behind `OK (skipped=N)`.
- The local changes that make ffmpeg-kit build the `ffmpeg`/`ffprobe` executables are saved as a patch in `modules/local-downloader/ffmpeg-build/`, with the upstream tag and commit recorded. The binaries themselves stay out of the repository.

## [2.3.0-beta.1] — Audio downloads + in-app music player

Audio downloads and a full music player with playlists and background playback. `versionCode` → `20300`.

### Added
- **Download as audio.** A new "Audio mode" toggle on the home screen routes downloads through yt-dlp's best-audio path (`bestaudio/best` + `FFmpegExtractAudio`), writes title/artist metadata tags, and saves a cover-art thumbnail. Files are saved as **M4A/AAC** and land in the public **`Music/Arsivinyo`** folder (survives uninstall, visible to other apps). Audio mode disables the vault toggle — audio is never vaulted in this release. (M4A rather than MP3 because the bundled FFmpeg ships without an MP3 encoder; AAC sources are remuxed losslessly, others re-encoded at 256k. Cover art is stored as a sidecar thumbnail rather than embedded into the file, because that same FFmpeg has no image encoder to transcode the source `.webp` cover.)
- **Human-readable audio filenames.** A dedicated audio sanitizer (`_sanitize_audio_title`) preserves spaces and Unicode (only stripping filesystem-illegal characters), so "This song is amazing" stays `This song is amazing.m4a` instead of being underscore-slugged. Same timestamp-to-now behavior as video saves.
- **In-app music player** (`react-native-track-player`) with background playback, lock-screen / notification transport controls, headset-button support, and audio-focus handling. Symmetric transport row (previous · −10s · play/pause · +10s · next), a **drag-or-tap seek bar** (Animated-value driven so scrubbing stays smooth), and repeat (off/all/one). Large artwork + title clearly shown.
- **Favorites.** A special, non-deletable **Favorites** playlist (reserved id `favorites`, pinned to the top of the Playlists tab). Bulk favorite/unfavorite from the Songs tab and any playlist via a smart heart toggle (favorites unless every selected song already is, in which case it unfavorites — so inside Favorites it only ever unfavorites), plus a heart toggle on the player screen for the current track. Fully local (an entry in `sounds/index.json`).
- **Music library screen** (`app/sounds.tsx`): a **Songs / Playlists** segmented layout — "Songs" is the full library (search, sort by newest/oldest/title/duration), "Playlists" is a vertical list of playlists you tap to open (with a back arrow). Multi-select with confirmation-gated batch delete and add-to-playlist, a persistent mini-player bar, the currently-playing track shown with an accent outline, and bulk import of existing audio files via a multi-select SAF picker.
- **Playlists** (many-to-many): create / rename / delete (via a per-playlist overflow menu), add songs by per-row **＋** button or multi-select batch, and remove from a playlist. Destructive/important actions confirm via modal.
- **Thumbnails** for every track, extracted from embedded cover art (`MediaMetadataRetriever`) and cached as sidecar JPEGs for fast display.
- Native music API on `LocalDownloaderModule` (`listSounds`, `importSounds`, `deleteSounds`, `renameSound`, playlist CRUD) backed by a new `sounds/index.json` (song cache + playlists), reconciled against MediaStore on each load so externally-deleted tracks drop out cleanly.
- New `SoundsImportActivity` (multi-select `audio/*` SAF picker), injected into the manifest by the local-downloader plugin.
- All new UI fully localized in EN + TR (other 8 locales fall back to English).

### Changed
- The music library requires **Android 10+ (API 29)** — it uses the MediaStore scoped-storage owner model to read/write `Music/Arsivinyo` with **no new permissions** (the app still blocks all `READ_MEDIA_*` / external-storage permissions). On older devices the feature degrades with a clear message.
- App entry is now `index.js` (registers the track-player playback service before expo-router boots).
- **`react-native-track-player` upgraded to the 5.x New-Architecture nightly.** The 4.1.2 stable can start playback but its commands and remote events don't reach the player under the New Architecture's bridgeless mode (controls were inert); the 5.x TurboModule build fixes this. The old `patches/react-native-track-player+4.1.2.patch` is removed.
- **Player UX:** tapping a song row now just starts playback (open the full player via the mini-player or the notification); the play button restarts a track that has finished (when not looping); **previous** restarts the current track on a single press and skips to the previous track on a double press (in-app button and notification alike).
- The notification-tap deep link (`notification.click`) is routed to the player via `app/+native-intent.ts` instead of hitting expo-router's "Unmatched Route" 404.

### Fixed
- **Audio import was immediately cancelled.** The SAF import activities had `android:noHistory="true"`, so Android finished them the moment the full-screen document picker appeared — firing their cancel path and dropping the real selection. Removed `noHistory` from both import activities (kept on the share-capture activity) and made the plugin's manifest writer replace attributes so the removal actually applies on prebuild.

### Deferred
- Encrypted vault export/import bundle (`.avbundle`) — still deferred to a later release; unchanged by this work.
- Shuffle, sleep timer, playback speed, duplicate detection, "re-adopt library after reinstall" (SAF), and in-playlist drag-reorder were scoped out of v1 as optional QoL.

## [2.2.0-beta.3]

### Added
- **GPL-3.0 license.** The project is now formally open source under GPL-3.0-or-later (`LICENSE` + `package.json` license field). Derivatives that are distributed must also be GPL with source available.
- **Release signing config plugin** (`plugins/withReleaseSigning.js`). Release builds can now be signed with a private keystore (credentials read from Gradle properties), falling back to debug signing when absent. See README "Release signing".
- **Signing verification helper** (`scripts/verify-signing.ps1`, `npm run verify:signing`). Prints the APK file SHA-256 + signing-cert SHA-256 and confirms an APK was signed with your release key (prefers `apksigner`, falls back to `keytool`).

### Removed
- **In-app ads.** Vestigial banner/interstitial scaffolding carried over from the old server-side version of the app — the `BannerAd` component, its home-screen render, and the unused download-count/interstitial helpers in `services/storage.ts`. No ad SDK was present; this clears the leftover stubs. Removing them also tightens the privacy story for an off-store, sideloaded app (nothing phones home from the RN/Java layer).

### Changed
- README expanded with vault internals, versioning, and release-signing sections; documents the loopback-cleartext gotcha.

## [2.2.0-beta.2]

### Fixed
- **Vault videos failed to play and thumbnails failed to load in release builds.** The vault streams v4 playback and thumbnails from an in-process loopback HTTP server (`http://127.0.0.1:<port>`). Android 9+ blocks cleartext traffic by default in non-debuggable builds, so every vault item failed in the release APK while working in debug (debug permits cleartext for Metro). Added `usesCleartextTraffic: true` via `expo-build-properties` so release builds permit the loopback connection. Low risk: the vault is loopback-only and the downloader's network goes through Python/curl-cffi, which isn't governed by Android's cleartext policy.

## [2.2.0-beta.1] — vault organization (tags + folders)

Tags and folders for the private vault, plus batch operations for both.

### Added
- **Tags.** User-defined labels, many per video. Auto-assigned color from a 12-color palette. Filter the vault list by tag (OR semantics — videos matching any selected tag show). Manage tags (create, rename, delete) from the "Manage" chip in the filter row. Cascade-removes from every entry when a tag is deleted.
- **Folders.** Flat hierarchy (no nesting in v1). Each video belongs to 0 or 1 folder. Folder rows appear at root with item-count badges; tap to enter, tap the back chevron in the header to exit. Long-press a folder row to delete (videos inside move to root).
- **Single-video tag + folder edits.** Per-row "Tags" and "Move" buttons open dedicated pickers. Inline "Create new" affordances inside both pickers so users don't have to context-switch to create a tag or folder.
- **Batch tag + folder operations.** Multi-select bar gains Tag and Move icons. Both go through the same confirmation modal pattern as Copy/Delete. Batch tag union-merges with each entry's existing tags (additive, not replace).
- **Per-row tag chips.** Up to 3 visible chips per row + `+N` overflow indicator.
- New `Chip` / `ChipRow` components in [src/components/Chip.tsx](src/components/Chip.tsx) — reusable pill primitive with size variants.
- Native Tag + Folder APIs in `LocalDownloaderModule.kt` with `tag` and `folder` biometric auth purposes.
- All UI strings localized in EN + TR (other 8 locales fall back to English).
- Index.json schema bumped to v3 (additive: `tagDefinitions[]`, `folders[]`). v2 indexes auto-upgrade on first write.

### Changed
- `PrivateVideoEntry` gains `tags: List<String>` and `folderId: String?` (both default to empty/null for backward compat).
- `LocalPrivateAuthPurpose` adds `'tag'`, `'folder'`, `'bundleExport'`, `'bundleImport'`.
- `pendingBatch` state in `private-videos.tsx` extends to `'delete' | 'copy' | 'tag' | 'folder' | null`.
- Filter chain composition (memoized): `folder scope → active tag set → search query → sort` — single useMemo, recomputes only when any input actually changes.

### Deferred
- **Encrypted export/import bundle** (originally in this plan) — split off into v2.3.0 to keep the release scope shippable. Stub work for that release: `bundleExport` / `bundleImport` auth purposes already defined, but no UI / native implementation yet.
- Color editing for existing tags (auto-assigned color is permanent in v1; users can delete and re-create to get a new color).
- Folder nesting (flat only in v1).

## [2.1.0-beta.1] — vault hardening (first pass)

Backwards-compatible read of existing v2/v3 vault items. New imports use cipher v4. Opt-in re-encryption migration available in Settings.

### Added
- Cipher v4: Tink `AesGcmHkdfStreaming` with 1 MB segments — per-segment GCM tags give integrity (the prior CTR mode had none) and seekable random-access reads.
- Loopback HTTP server (`127.0.0.1`, ephemeral port, per-session token) for streaming v4 playback. No plaintext temp file is written during playback of v4 items.
- Encrypted thumbnails for vault items, generated at import time via `MediaMetadataRetriever` with ffmpeg-via-Chaquopy fallback for unsupported codecs.
- Rename support for vault items. Title is now decoupled from container extension.
- "Re-encrypt vault to current security" action in Settings — biometric-gated, pause/resume across launches, disk-space and battery pre-flight.
- Diagnostics screen now shows app version, version code, channel, and a "Vault" section (cipher counts, server status, active sessions, last migration result, Tink version).
- `CHANGELOG.md` (this file).
- Versioning convention documented in `CLAUDE.md`.

### Changed
- `app.config.js` is now the single source of truth for both `version` and `android.versionCode`. `expo prebuild` propagates them to `android/app/build.gradle`.
- `LocalPrivateAuthPurpose` gains a `'rename'` value (lighter than `'view'`, which triggers playback cleanup).
- New imports default to cipher v4. v2 and v3 reads remain supported.
- `PrivateVideoEntry` gains `thumbFileName`, `thumbWidth`, `thumbHeight`, `containerExt`, `durationSecExact`, `migrationFailed`.

### Fixed
- `FLAG_SECURE` is now applied before navigation to `private-player`, closing a one-frame screenshot window present in 2.0.x.
- Playback file extension is no longer derived from `entry.title` (would break after rename) — derived from new `containerExt` field, backfilled on first access for legacy entries.
- `android/app/build.gradle` `versionCode` is no longer hardcoded to `1`. It now comes from `app.config.js` `android.versionCode`, allowing Play Store updates.
- `KeyPermanentlyInvalidatedException` from the vault master key path is now caught and surfaced as a recoverable error instead of crashing (occurs when the user changes their device lock).
- `src/config.ts` no longer claims a fake `1.1.0` version when `expoConfig.version` is missing — surfaces `'unknown'` instead.

### Security
- Vault content is now authenticated (chunked AEAD). Tampering with encrypted bytes on disk is now detected at decrypt time.
- Playback of v4 items never decrypts the full file to disk. ExoPlayer streams from the in-process loopback server.

## [2.0.1] — 2025-05-11

Prior baseline. See git history.

## [2.0.0]

Major UX changes. See git history.

## [1.1.1] / [1.0.0]

Historical releases. See git history.
