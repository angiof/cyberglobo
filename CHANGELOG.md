# Changelog

All notable changes to the CyberGlobo library will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.0.0] - 2025-01-30

### 🎉 Initial Release

#### Added
- ✨ **Generic API with Lambda Support**: Flexible `imageUrl: (T) -> String?` for any data type
- 🌐 **3D Sphere Visualization**: Fibonacci sphere algorithm for uniform image distribution
- 🔄 **Infinite Auto-Rotation**: Smooth automatic rotation with configurable speed
- 👆 **Manual Drag Control**: Horizontal drag gesture for manual rotation
- 🎨 **Fully Customizable Parameters**:
  - `size` - Globe diameter (default: 450.dp)
  - `imageSize` - Individual image size (default: 40.dp)
  - `rotationDuration` - Rotation speed in milliseconds (default: 12000ms)
  - `dragSensitivity` - Manual drag sensitivity (default: 0.1355f)
  - `alphaEnabled` - Depth-based alpha fading (default: true)
  - `backgroundColor` - Globe background color (default: Transparent)
- 🖼️ **Coil Integration**: Optimized image loading for Android with automatic caching
- 🎯 **Click Callback**: Optional `onImageClick: ((T) -> Unit)?` for interactive items
- 🛠️ **Custom Placeholders**: Configurable `placeholderContent` and `errorContent` composables
- 📱 **Android Native**: Built specifically for Android Compose (minSdk 24)
- 📚 **Comprehensive Documentation**:
  - Detailed README.md with API reference
  - EXAMPLE_USAGE.md with 7 practical examples
  - GETTING_STARTED.md for quick integration
  - CHANGELOG.md for version tracking

#### Technical Details
- **Image Loading**: Coil 2.7.0
- **Compose BOM**: 2024.12.01
- **Min SDK**: 24
- **Target SDK**: 36
- **Kotlin**: 1.9.0+
- **JVM Target**: 11

#### Performance
- Optimal for 30-80 items
- Supports up to 150 items
- Memory efficient with Coil's automatic caching
- Smooth 60fps animation on modern devices

#### Example Usage
```kotlin
CyberGlobo(
    items = friendsList,
    imageUrl = { friend -> friend.imageUrl },
    size = 400.dp,
    alphaEnabled = true,
    onImageClick = { friend ->
        println("Clicked: ${friend.name}")
    }
)
```

---

## [Unreleased]

### Planned for v2.0
- [ ] Vertical drag rotation support
- [ ] Pinch-to-zoom gesture
- [ ] Velocity-based fling animation
- [ ] Animation presets (wobble, pulse, etc.)
- [ ] Multi-touch rotation control
- [ ] Performance mode for large datasets
- [ ] Custom image shapes (square, star, etc.)
- [ ] Shader effects (metallic, glass, holographic)
- [ ] Accessibility improvements (TalkBack support)
- [ ] Custom content provider (not just images)

### Potential Enhancements
- [ ] Dynamic image count adjustment based on performance
- [ ] Configurable Z-index algorithm
- [ ] Custom projection modes (orthographic, fisheye)
- [ ] Animation pause/resume API
- [ ] Screenshot/export functionality
- [ ] Touch ripple effects on images
- [ ] Integration with Compose animations
- [ ] Support for GIF/animated images

---

## Version History

| Version | Release Date | Key Features |
|---------|--------------|--------------|
| 1.0.0   | 2025-01-30   | Initial release with full feature set |

---

## Migration Guides

### From InfiniteGlobeAnimation (Compose Multiplatform)

If you were using the original `InfiniteGlobeAnimation` from the multiplatform project:

**Old (Kamel, Multiplatform):**
```kotlin
InfiniteGlobeAnimation(
    duration = 12000,
    alphaEnabled = true,
    size = 450.dp,
    images = listOf("url1", "url2", ...)
)
```

**New (CyberGlobo, Android Native):**
```kotlin
CyberGlobo(
    items = listOf("url1", "url2", ...),
    imageUrl = { url -> url },
    rotationDuration = 12000,
    alphaEnabled = true,
    size = 450.dp
)
```

**Key Changes:**
1. Renamed `duration` → `rotationDuration`
2. Changed `images` → `items` with `imageUrl` lambda
3. Replaced Kamel with Coil (Android native)
4. Added `onImageClick` callback support
5. Added customizable placeholders/error content

---

## Breaking Changes

### v1.0.0
- Initial release, no breaking changes

---

## Contributors

- **VsMobile Team** - Initial development and design
- **Based on**: InfiniteGlobeAnimation from compose_concepts project

---

## License

Internal Use Only - © 2025 VsMobile Team
