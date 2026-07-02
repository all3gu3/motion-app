# 🔊 Audio File Placement Instructions

## Where to Place `strum.wav`

### Exact Path

```
app/src/main/res/raw/strum.wav
```

### Full Absolute Path

```
/Users/mx-d.garcia/dev/golden-trash/app/src/main/res/raw/strum.wav
```

## Quick Steps

1. **Locate or Create Your Audio File**:
   - Name it exactly: `strum.wav` (lowercase, no spaces)
   - Format: WAV audio file

2. **Navigate to the Directory**:
   ```bash
   cd /Users/mx-d.garcia/dev/golden-trash/app/src/main/res/raw
   ```

3. **Copy Your File There**:
   ```bash
   cp /path/to/your/strum.wav .
   ```

4. **Verify It's There**:
   ```bash
   ls -la strum.wav
   ```

## What Happens if File is Missing?

- ✅ **App will still build and run**
- ✅ **No crash** - error is handled gracefully
- ❌ **Sound won't play** when proximity threshold is crossed
- ℹ️ Error will be logged to console

## How It's Used in Code

```kotlin
// In SensorMonitorViewModel.kt
mediaPlayer = MediaPlayer.create(context, R.raw.strum)
mediaPlayer?.start()
```

The `R.raw.strum` reference expects the file at:
```
app/src/main/res/raw/strum.wav
```

## File Requirements

- **Name**: Must be `strum.wav` (exact match, lowercase)
- **Format**: WAV audio file
- **Location**: `app/src/main/res/raw/` directory
- **Size**: Keep it reasonable (< 1MB recommended for quick playback)
- **Duration**: Short sound effect recommended (< 2 seconds)

## Directory Structure

```
app/
└── src/
    └── main/
        └── res/
            └── raw/              ← Place strum.wav here
                ├── .gitkeep      (already created)
                └── strum.wav     ← YOUR FILE GOES HERE
```

## Alternative Audio Formats

If you want to use other formats (MP3, OGG, etc.):
1. Place the file in the same `raw/` folder
2. Update the code in `SensorMonitorViewModel.kt`:
   ```kotlin
   mediaPlayer = MediaPlayer.create(context, R.raw.your_filename)
   ```
3. Rebuild the project

## Testing the Sound

After placing the file:
1. Rebuild the project (Gradle sync)
2. Run the app on a device
3. Cover the proximity sensor (top of phone near speaker)
4. Move your hand very close (< 0.50cm)
5. You should hear the `strum.wav` sound play!

## Note

The `raw/` directory is used for:
- Audio files (wav, mp3, ogg)
- Video files
- Any other raw binary files
- Files accessed without resource processing

Files in `raw/` are accessed by filename (without extension) via `R.raw.filename`.

---

**Status**: 📁 Directory created  
**Ready for**: Your `strum.wav` file  
**Impact if missing**: Sound won't play, but app works normally

