# Custom Font & Metal Plaque Design - Implementation Guide

## 🎨 What's Been Implemented

### 1. Metal Plaque Design for Sensor Sections ⚙️

The Accelerometer and Gyroscope sections now have a **metal plaque appearance** with:

#### Metal Base Layer
- **Dark blue-grey gradient** simulating metal surface
  - Top: `#37474F` (lighter metal)
  - Middle: `#263238` (medium grey)
  - Bottom: `#1C262B` (darker for depth)
- **Metallic border** with gradient edges
  - Top edge: Lighter (`#546E7A`)
  - Bottom edge: Darker (`#102027`)
- **12dp elevation shadow** for thickness effect
- **20dp rounded corners** for modern look

#### Glass Overlay Layer
- **Semi-transparent blue glass** on top of metal
  - Light blue: `#E3F2FD` (60% opacity)
  - Darker blue: `#BBDEFB` (60% opacity)
- **White border** (40% opacity) for glass edge
- **Highlight bar** at top (horizontal white gradient)
- **16dp rounded corners** (slightly smaller than metal base)

#### Result
Creates a **thick metal plaque with a glass display** mounted on top, perfect for a futuristic/sci-fi aesthetic! 🚀

### 2. Consistent Sensor Ranges 📊

Both sensors now use the same structure:
- **Accelerometer**: -10 to 10 m/s²
- **Gyroscope**: -10 to 10 rad/s
- Symmetric visualization with zero line in center
- Same TimeTiler dimensions and behavior

### 3. Custom Font Integration 🔤

A complete custom font system using **Nasalization** font:

#### Files Created
1. **Typography.kt** - Defines all text styles with custom font
2. **Theme.kt** - Updated to use custom typography
3. **Font directory** - Created at `app/src/main/res/font/`

#### Typography Styles Defined
All Material 3 text styles configured:
- Display (Large, Medium, Small)
- Headline (Large, Medium, Small)
- Title (Large, Medium, Small)
- Body (Large, Medium, Small)
- Label (Large, Medium, Small)

## 📁 Font Installation Instructions

### Where to Place the Font File

**Location**: `/Users/mx-d.garcia/dev/golden-trash/app/src/main/res/font/`

**File name**: `nasalization.otf` (must be exactly this, lowercase)

### Step-by-Step Installation

1. **Locate your font file**
   - Find your `nasalization.otf` file

2. **Copy the file**
   - Copy `nasalization.otf`

3. **Paste into font directory**
   ```
   app/src/main/res/font/nasalization.otf
   ```

4. **Verify the file path**
   - The complete path should be:
   ```
   /Users/mx-d.garcia/dev/golden-trash/app/src/main/res/font/nasalization.otf
   ```

5. **Sync Gradle in Android Studio**
   - Open Android Studio
   - Click: File → Sync Project with Gradle Files
   - Or use: ⌘ + Shift + O (Mac) / Ctrl + Shift + O (Windows)

6. **Rebuild the project**
   ```bash
   ./gradlew clean build
   ```
   - Or in Android Studio: Build → Rebuild Project

7. **Run the app**
   - The font will automatically be applied to all text!

### Important Font File Requirements

Android font files must follow these rules:
- ✅ **Lowercase filename**: `nasalization.otf` (not `Nasalization.otf`)
- ✅ **No spaces**: Use underscores if needed
- ✅ **Valid extensions**: `.otf` or `.ttf`
- ✅ **Resource name compatible**: Only letters, numbers, underscores

### Troubleshooting

**If the font doesn't appear:**

1. **Check filename**
   - Must be exactly: `nasalization.otf` (lowercase)
   - No extra characters or spaces

2. **Check location**
   ```
   app/src/main/res/font/nasalization.otf
   ```

3. **Clean and rebuild**
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

4. **Invalidate caches in Android Studio**
   - File → Invalidate Caches / Restart...
   - Choose "Invalidate and Restart"

5. **Check R.font reference**
   - After syncing, verify `R.font.nasalization` is accessible
   - You can check in `Typography.kt` - it should have no errors

## 🎨 Visual Design Details

### Color Palette

#### Metal Plaque Colors
- Base dark: `#1C262B`
- Base medium: `#263238`
- Base light: `#37474F`
- Border top: `#546E7A`
- Border bottom: `#102027`

#### Glass Overlay Colors
- Glass light blue: `#E3F2FD` @ 60% opacity
- Glass darker blue: `#BBDEFB` @ 60% opacity
- Glass border: White @ 40% opacity
- Glass highlight: White @ 60% opacity

#### Text Colors (on glass)
- Title: `#0D47A1` (deep blue)
- Axis labels: `#1565C0` (medium blue)
- Values: `#0D47A1` (deep blue)

### Dimension Specifications

#### Metal Plaque
- Corner radius: 20dp
- Elevation: 12dp
- Border width: 2dp
- Padding: 16dp

#### Glass Overlay
- Corner radius: 16dp
- Border width: 2dp
- Padding: 16dp
- Top highlight: 3dp height

### Structure Hierarchy

```
Metal Plaque Base (dark grey gradient)
└── Border (metallic gradient)
    └── Glass Overlay (transparent blue gradient)
        └── Border (white semi-transparent)
            └── Content
                ├── Highlight bar (top)
                ├── Title text
                ├── Sensor data
                └── TimeTiler visualizations
```

## 🔧 Technical Implementation

### Files Modified

1. **SensorDataDisplay.kt**
   - Added metal plaque base with gradient
   - Added glass overlay with transparency
   - Added thick borders for depth
   - Updated text colors for glass background
   - Changed gyroscope range to -10 to 10

2. **Typography.kt** (NEW)
   - Created complete typography system
   - All Material 3 text styles defined
   - Nasalization font applied to all styles

3. **Theme.kt**
   - Added `typography = AppTypography` to MaterialTheme

4. **Font directory** (NEW)
   - Created: `app/src/main/res/font/`
   - Ready for `nasalization.otf` file

### Code Structure

#### Metal Plaque Container
```kotlin
Box(
    modifier = Modifier
        .shadow(12.dp)  // Thickness effect
        .clip(RoundedCornerShape(20.dp))
        .background(metalGradient)  // Dark grey metal
        .border(2.dp, metallicBorderGradient)
        .padding(16.dp)
) {
    // Glass overlay inside
}
```

#### Glass Overlay
```kotlin
Box(
    modifier = Modifier
        .clip(RoundedCornerShape(16.dp))
        .background(glassGradient)  // Transparent blue
        .border(2.dp, whiteGlassBorder)
        .padding(16.dp)
) {
    // Content inside
}
```

## 🎯 Usage

### How the Font is Applied

The font is **automatically applied** to all text in the app through:

1. **Theme system** - `AppTypography` is set in `MaterialTheme`
2. **Material 3 Text** - All `Text()` composables use theme typography
3. **Style parameters** - When you specify `fontSize`, `fontWeight`, etc.

### Example

```kotlin
// This text will use Nasalization font automatically
Text(
    text = "Accelerometer",
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold
)

// Because it inherits from AppTypography
```

### Accessing Typography

```kotlin
// Use Material theme typography
Text(
    text = "Title",
    style = MaterialTheme.typography.titleLarge
)

// Or specify custom properties
Text(
    text = "Body",
    style = MaterialTheme.typography.bodyMedium,
    fontSize = 18.sp
)
```

## ✨ Features Summary

### Metal Plaque Sensors ✅
- [x] Dark blue-grey metal base
- [x] Metallic gradient borders
- [x] 12dp thick shadow for depth
- [x] Semi-transparent glass overlay
- [x] White glass borders
- [x] Top highlight for light catching
- [x] Deep blue text for contrast

### Glass Appearance ✅
- [x] 60% transparency
- [x] Blue gradient (light to darker)
- [x] Rounded corners (20dp outer, 16dp inner)
- [x] White border on glass
- [x] Highlight bar at top

### Custom Font System ✅
- [x] Typography.kt with all styles
- [x] Theme.kt updated
- [x] Font directory created
- [x] Documentation provided
- [x] Instructions clear and complete

### Consistent Sensor Ranges ✅
- [x] Both use -10 to 10 range
- [x] Symmetric visualization
- [x] Same TimeTiler structure

## 📊 Before & After

### Before
- Flat surface variant background
- No depth or thickness
- Standard Material colors
- Default system font
- Gyroscope: -10 to 20 range

### After
- **3D metal plaque base**
- **Glass display on top**
- **12dp elevation shadow**
- **Gradient borders for depth**
- **Nasalization custom font**
- **Consistent -10 to 10 ranges**
- **Futuristic sci-fi aesthetic**

## 🎮 Sphere Ball Visualization

The SphereBallVisualization already has glass effect from previous implementation:
- Semi-transparent light blue glass
- Rounded corners (24dp)
- Glass edge gradients
- Shadow and depth
- Matches the aesthetic!

## 📝 Notes

### Font Licensing
- Ensure you have proper license for Nasalization font
- Commercial use may require specific license
- Check font creator's terms

### Performance
- Metal plaque uses Box nesting (3 levels)
- Minimal performance impact on modern devices
- Glass transparency well-optimized in Compose

### Customization
- Colors can be adjusted in `SensorDataDisplay.kt`
- Font can be changed in `Typography.kt`
- Dimensions can be modified in respective files

## 🚀 Next Steps

1. **Place the font file** in `app/src/main/res/font/nasalization.otf`
2. **Sync Gradle** in Android Studio
3. **Build and run** the app
4. **Enjoy** your futuristic metal plaque design with custom font! 🎉

---

**Status**: ✅ **IMPLEMENTATION COMPLETE**  
**Font Setup**: ⏳ **AWAITING FONT FILE**  
**Design**: ✅ **METAL PLAQUE WITH GLASS**  
**Sensors**: ✅ **CONSISTENT STRUCTURE**

**Date**: November 20, 2025  
**Version**: 2.0.0 - Metal Plaque Edition

