# Explainstone and Songmelyn (NeoForge 1.21.1)

Turn Minecraft into your own sound system: place speakers, import your favourite `.ogg`
tracks, and fill a base, a station or an entire server with synchronized music.

## What makes it fun

- **Bring your own music.** Import `.ogg` files straight from your computer — no resource
  pack, no file editing, no bundled soundtrack required.
- **Real playlists.** Sequence, repeat one or shuffle; skip, pause, resume and drag the
  progress bar to seek.
- **Redstone-ready.** A lever, button or pressure plate starts and stops the music.
  Triggering is edge-based, so breaking a neighbouring block will not cut the song.
- **Broadcast across your base.** A transmitter sends its playlist to every receiving
  speaker on the same frequency (`350.000` – `350.999`). It has its own global volume and
  a timer that can stop the broadcast after 1, 3 or 10 minutes.
- **Everyone hears the same moment.** Playback is synchronized by the server, so late
  joiners, players walking back into range and world reloads all continue at the right
  spot instead of restarting the song.
- **Actual 3D sound.** Music comes from where the speaker is: behind it is quieter, walls
  muffle the sound, enclosed rooms get reverb, and turning around swaps left and right.
- **You can see it playing.** Note particles rise from speakers, and louder speakers emit
  more of them.
- **Made for big builds.** Playlists, shuffle order and pause position survive reloads;
  large playlists are supported, and walking past a speaker only downloads the current
  and next tracks.

## Blocks

| Block | What it does |
|---|---|
| **Explainstone** (six stone styles) | The classic speaker. |
| **Songmelyn** | Wall-mounted classroom speaker with the same features. |
| **Broadcast Transmitter** | Plays a playlist and broadcasts it on a frequency. |

## Quick start

1. Place a speaker and right-click it.
2. Click **Import ogg…** and pick your music.
3. Press **Play**, or wire the speaker to redstone.
4. For a base-wide system: set the transmitter and the speakers to the same frequency,
   switch the speakers to the **Receive** tab, then start the transmitter.

## Good to know

- **Requirements:** Minecraft 1.21.1, NeoForge 21.1.248 or newer, Java 21.
- **No music is included.** Every speaker starts empty; you import your own tracks.
- **Multiplayer:** install the mod on both the client and the server.
- **Importing:** your system's file dialog is used when available, otherwise an in-game
  file browser opens. Default limits are 10 MiB and 10 minutes per track, 500 tracks per
  playlist.
- **Settings:** server and client options live in two generated, commented config files.
  The server file is synced to players automatically.

## For developers

```bash
./gradlew build      # jar in build/libs/
./gradlew runClient  # development client
./gradlew runServer  # development server
```

Author: GINKA_3L96WW1 · [Original repo](https://github.com/3L96WW1/explainstone-and-songmelyn/) · MPL-2.0
