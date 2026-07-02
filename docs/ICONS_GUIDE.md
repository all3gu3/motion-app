# App Icons Guide

## Current Icon Configuration

The app currently uses **simple placeholder vector icons** with a music note design. These are XML vector drawables that work on all Android versions.

### What's Included

✅ **Foreground Icon**: Music note with motion waves  
✅ **Background Color**: Blue (#1976D2)  
✅ **All Densities**: mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi  
✅ **Adaptive Icons**: For Android 8.0+ (API 26+)  
✅ **Legacy Icons**: For older Android versions  
✅ **Round Icons**: For launchers that support round icons  

## File Structure

```
app/src/main/res/
├── drawable/
│   └── ic_launcher_foreground.xml    # Adaptive icon foreground (vector)
├── mipmap-anydpi-v26/
│   ├── ic_launcher.xml               # Adaptive icon config
│   └── ic_launcher_round.xml         # Adaptive round icon config
├── mipmap-mdpi/                      # 48x48 dp
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
├── mipmap-hdpi/                      # 72x72 dp
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
├── mipmap-xhdpi/                     # 96x96 dp
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
├── mipmap-xxhdpi/                    # 144x144 dp
│   ├── ic_launcher.xml
│   └── ic_launcher_round.xml
└── mipmap-xxxhdpi/                   # 192x192 dp
    ├── ic_launcher.xml
    └── ic_launcher_round.xml
```

## Customizing Your App Icon

### Option 1: Use Android Studio Image Asset Studio (Recommended)

This is the easiest way to create professional app icons:

1. **Open Image Asset Studio**:
   ```
   Right-click on app → New → Image Asset
   ```

2. **Configure Icon**:
   - **Icon Type**: Launcher Icons (Adaptive and Legacy)
   - **Name**: ic_launcher
   - **Foreground Layer**: 
     - Choose Image or Clip Art
     - Upload your logo/icon
     - Adjust padding (recommended: 25%)
   - **Background Layer**:
     - Color or Image
     - Choose your brand color
   - **Legacy**: Check "Generate Legacy Icon"

3. **Preview and Generate**:
   - Review all densities
   - Click "Next" → "Finish"
   - Android Studio will generate all required files

4. **Clean and Rebuild**:
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

### Option 2: Use Icon Generator Websites

Generate icons online, then add them to your project:

1. **Recommended Sites**:
   - [Android Asset Studio](https://romannurik.github.io/AndroidAssetStudio/icons-launcher.html)
   - [App Icon Generator](https://appicon.co/)
   - [Icon Kitchen](https://icon.kitchen/)

2. **Steps**:
   - Upload your icon/logo
   - Configure colors and padding
   - Download the generated ZIP file
   - Extract and copy files to `app/src/main/res/`
   - Replace existing files

3. **Sync and Build**:
   ```
   File → Sync Project with Gradle Files
   Build → Rebuild Project
   ```

### Option 3: Manual Creation

If you want to manually create PNG icons:

#### Required Sizes

| Density  | Size (px) | Folder          |
|----------|-----------|-----------------|
| mdpi     | 48x48     | mipmap-mdpi     |
| hdpi     | 72x72     | mipmap-hdpi     |
| xhdpi    | 96x96     | mipmap-xhdpi    |
| xxhdpi   | 144x144   | mipmap-xxhdpi   |
| xxxhdpi  | 192x192   | mipmap-xxxhdpi  |

#### Adaptive Icon Layers (API 26+)

For adaptive icons, you need:
- **Foreground**: 108x108 dp with 72x72 dp safe zone (center)
- **Background**: 108x108 dp solid color or image

#### Steps:

1. **Create PNG files** in each required size
2. **Name them**: `ic_launcher.png` and `ic_launcher_round.png`
3. **Place in appropriate folders**:
   ```
   app/src/main/res/mipmap-mdpi/ic_launcher.png
   app/src/main/res/mipmap-hdpi/ic_launcher.png
   app/src/main/res/mipmap-xhdpi/ic_launcher.png
   app/src/main/res/mipmap-xxhdpi/ic_launcher.png
   app/src/main/res/mipmap-xxxhdpi/ic_launcher.png
   ```

4. **Replace XML with PNG references** (if needed)

5. **Clean and rebuild**

### Option 4: Use Vector Drawables (Current Approach)

The current implementation uses vector drawables (XML), which:
- ✅ Scale perfectly to any size
- ✅ Small file size
- ✅ Easy to modify colors
- ✅ No need for multiple PNG files

**To customize the current vector icon:**

1. **Edit** `app/src/main/res/drawable/ic_launcher_foreground.xml`
2. **Modify the paths** to create your desired icon
3. **Change colors** in the `android:fillColor` attributes
4. **Update background color** in `app/src/main/res/values/colors.xml`:
   ```xml
   <color name="ic_launcher_background">#YourColorHere</color>
   ```

## Design Guidelines

### Android Adaptive Icon Guidelines

- **Foreground**: Must fit within 66dp diameter circle (safe zone)
- **Total Canvas**: 108x108 dp
- **Padding**: Leave 21dp padding on each side
- **Background**: Can be solid color or image
- **Shapes**: System can mask to circle, rounded square, or squircle

### Best Practices

1. **Keep it simple**: Icons should be recognizable at small sizes
2. **Use brand colors**: Maintain brand consistency
3. **Test on devices**: Check different launchers and Android versions
4. **Avoid text**: Icons should be symbolic, not textual
5. **High contrast**: Ensure foreground stands out from background
6. **Safe zone**: Keep important elements in the 72dp safe zone

## Current Icon Description

The placeholder icon features:
- **Music Note**: White music note symbol
- **Motion Waves**: Light blue waves suggesting movement
- **Background**: Blue (#1976D2) matching the app theme
- **Style**: Minimalist, modern, vector-based

## Testing Your Icon

### Preview in Android Studio

1. Open `AndroidManifest.xml`
2. Check the icon preview in the design view
3. Or run the app and check the launcher

### Test on Device

```bash
./gradlew installDebug
```

Check:
- App drawer icon
- Home screen icon (after installing)
- Recent apps icon
- Settings → Apps icon

### Test Different Launchers

Test on:
- Stock Android launcher
- Samsung One UI
- Google Pixel launcher
- Third-party launchers (Nova, etc.)

## Troubleshooting

### Issue: Icon Not Updating After Change

**Solutions**:

1. **Clean and rebuild**:
   ```bash
   ./gradlew clean
   ./gradlew installDebug
   ```

2. **Clear app data**:
   ```bash
   adb shell pm clear com.goldentrash.motionmusic
   ```

3. **Uninstall and reinstall**:
   ```bash
   adb uninstall com.goldentrash.motionmusic
   ./gradlew installDebug
   ```

4. **Clear launcher cache**:
   - Settings → Apps → Launcher → Storage → Clear Cache

### Issue: Icon Appears Cut Off

**Cause**: Foreground extends outside safe zone

**Solution**:
- Keep important elements within 72dp diameter circle
- Add more padding (25-30% recommended)

### Issue: Icon Looks Blurry

**Cause**: 
- PNG files are too small
- Wrong density folder

**Solution**:
- Use higher resolution PNGs
- Or use vector drawables (current approach)
- Ensure files are in correct density folders

### Issue: Wrong Icon Shape

**Cause**: Different launchers apply different masks

**Solution**:
- Design for circular safe zone
- Test on multiple launchers
- Use adaptive icons (API 26+)

## Resources

### Design Tools

- **Figma**: Free design tool with Android templates
- **Inkscape**: Free vector graphics editor
- **GIMP**: Free raster graphics editor
- **Adobe Illustrator**: Professional vector tool
- **Sketch**: macOS design tool

### Templates

- [Android Icon Templates](https://developer.android.com/distribute/google-play/resources/icon-design-specifications)
- [Material Design Icons](https://material.io/resources/icons/)
- [Figma Android Icon Template](https://www.figma.com/community/file/857303447149159065)

### Guidelines

- [Android App Icon Guidelines](https://developer.android.com/guide/practices/ui_guidelines/icon_design_adaptive)
- [Material Design: Product Icons](https://material.io/design/iconography/product-icons.html)
- [Adaptive Icons](https://medium.com/google-design/designing-adaptive-icons-515af294c783)

## Color Palette

Current app colors you might want to use:

```xml
<!-- Light Theme -->
<color name="primary">#1976D2</color>
<color name="secondary">#9C27B0</color>
<color name="tertiary">#388E3C</color>

<!-- Dark Theme -->
<color name="primary_dark">#90CAF9</color>
<color name="secondary_dark">#CE93D8</color>
<color name="tertiary_dark">#A5D6A7</color>
```

## Next Steps

1. **For now**: The placeholder icons work perfectly and will appear professional
2. **When ready**: Use Image Asset Studio to create custom icons
3. **Future**: Create branded icons matching your app's identity

The current vector-based icons are production-ready and will work on all devices!

