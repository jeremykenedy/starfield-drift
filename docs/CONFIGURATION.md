# Configuration

Open Starfield Drift from the TV launcher and use the remote to set preferences. Choices persist locally and are applied at the next screensaver start.

| Setting | Choices | Default |
| --- | --- | --- |
| Star density | Sparse (540 stars), balanced (1,080), dense (1,860), packed (3,300), random | Balanced |
| Drift speed | Slow, natural, fast, random | Natural |
| Star colors | Natural, cool blue, warm amber, random | Natural |
| Star brightness | Dim, standard, bright, random | Standard |
| Meteors | Off, occasional, frequent, random | Occasional |
| Randomize all settings each start | Off, on | Off |

Per-setting random choices are selected once when each dream starts. Randomize all selects the original density, motion, palette, brightness and meteor choices at the same time. Camera and rendering choices stay as saved.

Star brightness changes rendered star luminance. It does not alter the television's display brightness.

## Host application settings contract

The settings provider authority is `com.jeremykenedy.starfielddrift.settings`:

- `content://com.jeremykenedy.starfielddrift.settings/schema` returns setting keys, titles, types, defaults, choices, and random support.
- `content://com.jeremykenedy.starfielddrift.settings/settings` returns current key/value pairs.

Update one supported choice through `ContentResolver.update()` on the `settings` URI with `ContentValues` named `key` and `value`. Unsupported keys and values throw `IllegalArgumentException`. Boolean values are the strings `true` or `false`. Query the schema rather than assuming new options exist.

The provider exposes visual preferences only. It does not expose device or account data and it does not make network requests.

## Optional clock

`show_clock` is an explicit boolean with default `false`, choices `true|false`, and `randomAllowed=false`. It enables a gently moving local-time overlay. Scene randomization preserves the chosen clock visibility.

## Camera and rendering controls

New controls are explicit choices. They are saved locally and listed in the settings provider schema. The original randomize switch selects the original scene controls. Camera and rendering choices stay as saved.

| Control | Choices | Default |
| --- | --- | --- |
| Camera travel | cruise, orbit, warp | cruise |
| Field of view | cinema, wide, ultrawide | wide |
| Nebula intensity | off, soft, rich | soft |
| Star trails | off, short, long | short |
| Scintillation | off, subtle, sparkle | subtle |
| Frame rate | eco, balanced, smooth | balanced |
| Field depth | shallow, deep, vast | deep |
| Star glow | off, soft, radiant | soft |

Eco requests 20 frames per second, Balanced requests 30, and Smooth requests 60. Actual performance depends on the TV. Use Eco if the frame pacing is uneven. The scene stops requesting frames while its Activity or dream is paused.
