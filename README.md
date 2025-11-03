# CyberGlobo 🌍

![License](https://img.shields.io/badge/license-Internal-blue.svg)
![Platform](https://img.shields.io/badge/platform-Android-green.svg)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-1.9.0-blue.svg)

**CyberGlobo** is a stunning 3D-like infinite rotating globe component for Android Jetpack Compose. It displays a collection of images arranged on a virtual sphere with realistic perspective, depth effects, and smooth animations.

Perfect for showcasing user avatars, product images, or any visual content in an engaging, interactive way.

---

## ✨ Features

- 🌐 **3D Sphere Illusion**: Realistic depth and perspective using Fibonacci sphere algorithm
- 🔄 **Infinite Rotation**: Smooth automatic rotation with configurable speed
- 👆 **Manual Control**: Drag horizontally to manually rotate the globe
- 🎨 **Fully Customizable**: Control size, colors, rotation speed, image size, and more
- 🖼️ **Flexible Image Loading**: Generic API works with any data type (Users, Friends, Products, etc.)
- 📱 **Optimized for Android**: Uses Coil for efficient image loading with caching
- 💫 **Alpha Fading**: Optional depth-based transparency for enhanced 3D effect
- 🎯 **Click Support**: Optional callback when images are clicked
- 🛠️ **Custom Placeholders**: Define your own loading and error states

---

## 📦 Installation

### 1. Add the Module to Your Project

Copy the `cyberglobo/` module directory into your Android project's root directory.

### 2. Include in `settings.gradle.kts`

```kotlin
include(":app")
include(":cyberglobo") // Add this line
```

### 3. Add Dependency in `app/build.gradle.kts`

```kotlin
dependencies {
    implementation(project(":cyberglobo"))
    // ... other dependencies
}
```

### 4. Sync Project

Click **File → Sync Project with Gradle Files** in Android Studio.

---

## 🚀 Quick Start

### Basic Usage - Simple String URLs

```kotlin
import com.vsmobile.cyberglobo.CyberGlobo

@Composable
fun MyScreen() {
    val imageUrls = listOf(
        "https://example.com/image1.jpg",
        "https://example.com/image2.jpg",
        "https://example.com/image3.jpg"
        // ... more URLs
    )

    CyberGlobo(
        items = imageUrls,
        imageUrl = { url -> url }, // Simply return the URL
        modifier = Modifier.fillMaxSize()
    )
}
```

### Advanced Usage - Custom Data Types (e.g., Friends List)

```kotlin
import com.vsmobile.cyberglobo.CyberGlobo
import com.example.vsmobile.data.FriendItem

@Composable
fun FriendsGlobe(
    friends: List<FriendItem>,
    onFriendClick: (FriendItem) -> Unit
) {
    CyberGlobo(
        items = friends,
        imageUrl = { friend -> friend.imageUrl }, // Extract URL from FriendItem
        size = 400.dp,
        imageSize = 50.dp,
        alphaEnabled = true,
        backgroundColor = Color.Black.copy(alpha = 0.5f),
        onImageClick = { friend ->
            onFriendClick(friend)
        },
        modifier = Modifier.fillMaxSize()
    )
}
```

---

## 📖 API Reference

### `CyberGlobo` Composable

```kotlin
@Composable
fun <T> CyberGlobo(
    items: List<T>,
    imageUrl: (T) -> String?,
    modifier: Modifier = Modifier,
    size: Dp = 450.dp,
    imageSize: Dp = 40.dp,
    rotationDuration: Int = 12000,
    dragSensitivity: Float = 0.1355f,
    alphaEnabled: Boolean = true,
    backgroundColor: Color = Color.Transparent,
    placeholderContent: @Composable () -> Unit = { /* CircularProgressIndicator */ },
    errorContent: @Composable (Throwable?) -> Unit = { /* Text("(•_•)") */ },
    onImageClick: ((T) -> Unit)? = null
)
```

### Parameters

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `items` | `List<T>` | **Required** | The list of items to display on the globe. Can be any type (FriendItem, User, String, etc.) |
| `imageUrl` | `(T) -> String?` | **Required** | Lambda to extract the image URL from each item. Return `null` for placeholder. |
| `modifier` | `Modifier` | `Modifier` | Modifier for the globe container |
| `size` | `Dp` | `450.dp` | Diameter of the globe (affects the spherical layout size) |
| `imageSize` | `Dp` | `40.dp` | Size of individual images displayed on the globe |
| `rotationDuration` | `Int` | `12000` | Duration in milliseconds for one full automatic rotation (12 seconds) |
| `dragSensitivity` | `Float` | `0.1355f` | Sensitivity of manual drag rotation. Higher values = more sensitive |
| `alphaEnabled` | `Boolean` | `true` | Enable depth-based alpha fading (images fade based on distance from viewer) |
| `backgroundColor` | `Color` | `Color.Transparent` | Background color of the globe container |
| `placeholderContent` | `@Composable () -> Unit` | `CircularProgressIndicator` | Composable shown while images are loading |
| `errorContent` | `@Composable (Throwable?) -> Unit` | `Text("(•_•)")` | Composable shown when image loading fails |
| `onImageClick` | `((T) -> Unit)?` | `null` | Optional callback invoked when an image is clicked. Receives the clicked item. |

---

## 🎨 Customization Examples

### 1. Fast Rotation with Large Images

```kotlin
CyberGlobo(
    items = userList,
    imageUrl = { user -> user.avatarUrl },
    rotationDuration = 5000, // 5 seconds per rotation (faster)
    imageSize = 60.dp, // Larger images
    size = 500.dp
)
```

### 2. Static Globe (No Auto-Rotation, Manual Only)

```kotlin
CyberGlobo(
    items = productList,
    imageUrl = { product -> product.imageUrl },
    rotationDuration = Int.MAX_VALUE, // Effectively disables auto-rotation
    dragSensitivity = 0.2f // More sensitive manual control
)
```

### 3. Custom Placeholder and Error Handling

```kotlin
CyberGlobo(
    items = friends,
    imageUrl = { friend -> friend.imageUrl },
    placeholderContent = {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.Cyan)
        }
    },
    errorContent = { throwable ->
        Icon(
            painter = painterResource(R.drawable.ic_error),
            contentDescription = "Error loading image",
            tint = Color.Red
        )
    }
)
```

### 4. Dark Cyberpunk Theme with Glow

```kotlin
Box(
    modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)
) {
    CyberGlobo(
        items = friends,
        imageUrl = { friend -> friend.imageUrl },
        backgroundColor = Color(0xFF0A0A0A), // Very dark gray
        alphaEnabled = true,
        imageSize = 45.dp,
        modifier = Modifier
            .align(Alignment.Center)
            .blur(2.dp) // Optional: Subtle blur effect
    )
}
```

### 5. Clickable Images with Navigation

```kotlin
val navController = rememberNavController()

CyberGlobo(
    items = friends,
    imageUrl = { friend -> friend.imageUrl },
    onImageClick = { friend ->
        navController.navigate("friendDetail/${friend.id}")
    }
)
```

### 6. Disable Alpha Fade (Solid Images)

```kotlin
CyberGlobo(
    items = items,
    imageUrl = { it.url },
    alphaEnabled = false // All images fully opaque
)
```

### 7. High Drag Sensitivity for Precise Control

```kotlin
CyberGlobo(
    items = items,
    imageUrl = { it.url },
    dragSensitivity = 0.3f // 2x more sensitive than default
)
```

---

## 🔧 Integration with VsMobile App

### Example: Friends List Globe

Here's how to integrate CyberGlobo with the VsMobile `FriendItem` data class:

#### 1. Add Dependency in `app/build.gradle.kts`

```kotlin
dependencies {
    implementation(project(":cyberglobo"))
    // ... existing dependencies
}
```

#### 2. Create a Composable Function

```kotlin
package com.example.vsmobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.vsmobile.BuildConfig
import com.example.vsmobile.data.FriendItem
import com.vsmobile.cyberglobo.CyberGlobo

@Composable
fun FriendsGlobeScreen(
    friends: List<FriendItem>,
    onFriendClick: (FriendItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black), // Dark background
        contentAlignment = Alignment.Center
    ) {
        if (friends.isEmpty()) {
            Text(
                text = "No friends available",
                color = Color.White.copy(alpha = 0.7f)
            )
        } else {
            CyberGlobo(
                items = friends,
                imageUrl = { friend ->
                    // Convert relative URLs to absolute if needed
                    when {
                        friend.imageUrl.isNullOrBlank() -> null
                        friend.imageUrl.startsWith("http", ignoreCase = true) -> friend.imageUrl
                        else -> BuildConfig.BASE_URL.trimEnd('/') + friend.imageUrl
                    }
                },
                size = 400.dp,
                imageSize = 50.dp,
                rotationDuration = 15000, // 15 seconds per rotation
                alphaEnabled = true,
                backgroundColor = Color.Transparent,
                onImageClick = { friend ->
                    onFriendClick(friend)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
```

#### 3. Use in Your Fragment/Activity

```kotlin
class FriendsFragment : Fragment() {
    private val viewModel: FriendsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                val friends by viewModel.friendsFlow.collectAsState(initial = emptyList())

                FriendsGlobeScreen(
                    friends = friends,
                    onFriendClick = { friend ->
                        // Navigate to friend detail
                        findNavController().navigate(
                            R.id.action_friendsGlobe_to_friendDetail,
                            bundleOf("friendId" to friend.id)
                        )
                    }
                )
            }
        }
    }
}
```

#### 4. Optional: Add Toggle for Globe View

```kotlin
@Composable
fun FriendsScreen(friends: List<FriendItem>) {
    var showGlobe by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toggle button
        Button(
            onClick = { showGlobe = !showGlobe },
            modifier = Modifier.align(Alignment.End).padding(16.dp)
        ) {
            Text(if (showGlobe) "List View" else "Globe View")
        }

        // Content
        if (showGlobe) {
            FriendsGlobeScreen(
                friends = friends,
                onFriendClick = { /* ... */ }
            )
        } else {
            FriendsList(friends) // Your existing list view
        }
    }
}
```

---

## 🧪 Testing & Debugging

### Testing Image URLs

You can use placeholder services for testing:

```kotlin
val testImages = List(50) { index ->
    "https://i.pravatar.cc/150?u=$index" // Random avatars
}

CyberGlobo(
    items = testImages,
    imageUrl = { url -> url }
)
```

### Debugging Tips

1. **Images not loading?**
   - Check that your `imageUrl` lambda returns non-null URLs
   - Verify internet permission in `AndroidManifest.xml` (if not already present)
   - Check Logcat for Coil errors

2. **Globe too fast/slow?**
   - Adjust `rotationDuration` (higher = slower)
   - Adjust `dragSensitivity` for manual rotation

3. **Images too small/large?**
   - Change `imageSize` parameter (default: 40.dp)
   - Ensure `size` (globe diameter) is appropriate for your screen

4. **Performance issues?**
   - Reduce number of items (< 100 recommended)
   - Disable `alphaEnabled` if not needed
   - Ensure Coil memory cache is enabled (default behavior)

---

## ⚡ Performance Considerations

### Optimal Item Count

- **Recommended**: 30-80 items
- **Maximum**: 150 items (may impact performance on low-end devices)
- **Minimum**: 10 items for visual appeal

### Image Loading Best Practices

1. **Use Coil's built-in caching** (already enabled in CyberGlobo)
2. **Optimize image sizes**: Use thumbnails (e.g., 150x150px) instead of full-resolution images
3. **Lazy loading**: Coil handles this automatically
4. **Network efficiency**: Backend should serve optimized images

### Memory Management

- CyberGlobo uses Coil's default memory cache (20% of available app memory)
- Images are automatically evicted when memory is low
- No manual cleanup required

---

## 🎯 Use Cases

### 1. Social Apps
- **Friends List**: Display user avatars in 3D globe
- **Stories**: Showcase active stories in an engaging way
- **Group Members**: Visualize group participants

### 2. E-Commerce
- **Product Showcase**: Rotate product images
- **Brand Logos**: Display partner brands
- **Customer Reviews**: Show reviewer avatars

### 3. Gaming
- **Player Roster**: Show team members or opponents
- **Collectibles**: Display unlocked items/characters
- **Leaderboard**: Top players in 3D view

### 4. Education
- **Student Profiles**: Classroom roster
- **Contributors**: Open-source project contributors
- **Alumni**: School alumni showcase

---

## 🛠️ Troubleshooting

### Issue: Globe appears empty

**Solution:**
- Verify `items` list is not empty
- Check `imageUrl` lambda returns valid URLs
- Add logging to debug: `imageUrl = { item -> item.url.also { Log.d("CyberGlobo", "URL: $it") } }`

### Issue: Images are blurry

**Solution:**
- Increase `imageSize` parameter
- Ensure source images have sufficient resolution
- Check Coil's image request quality settings

### Issue: Rotation is jerky/laggy

**Solution:**
- Reduce number of items in `items` list
- Disable `alphaEnabled` for better performance
- Test on a physical device (emulator performance may vary)

### Issue: Drag doesn't work

**Solution:**
- Ensure no parent composables are consuming touch events
- Check `dragSensitivity` is not set to 0
- Verify no `clickable` modifiers are blocking drag gesture

### Issue: Custom placeholder not showing

**Solution:**
- Coil shows placeholder only during initial load
- For debugging, use a slow network throttler to see placeholder
- Check placeholder composable is correctly defined

---

## 📚 Technical Details

### Fibonacci Sphere Algorithm

CyberGlobo uses the **Fibonacci sphere algorithm** to distribute images uniformly on a sphere:

```kotlin
val phi = acos(1 - 2f * (i + 0.5f) / items.size) - (PI / 2)
val theta = (PI * (1 + sqrt(5.0))) * i // golden angle
```

This ensures even spacing without clustering at poles.

### 3D Projection

Each image's 3D position is projected to 2D screen coordinates:

```kotlin
val x = radius * cos(phi) * cos(theta) // X coordinate
val y = radius * sin(phi)              // Y coordinate
val z = radius * cos(phi) * sin(theta) // Z coordinate (depth)
```

### Perspective Scaling

Images appear smaller when farther away (simulating depth):

```kotlin
val scale = 0.3f + 0.7f * ((z / radius + 1f) / 2f)
```

- `scale = 0.3`: Farthest point (back of sphere)
- `scale = 1.0`: Nearest point (front of sphere)

### Alpha Fading (Optional)

When `alphaEnabled = true`, images fade based on depth:

```kotlin
alpha = (scale * 2) - 0.98f
```

Creates a realistic depth-of-field effect.

---

## 🗺️ Roadmap & Future Enhancements

### Planned Features (v2.0)

- [ ] **Vertical Rotation**: Support vertical drag in addition to horizontal
- [ ] **Zoom Control**: Pinch-to-zoom functionality
- [ ] **Velocity Fling**: Continue rotation with momentum after drag
- [ ] **Animation Presets**: Predefined rotation patterns (wobble, pulse, etc.)
- [ ] **Multi-Touch**: Rotate with two fingers for finer control
- [ ] **Performance Mode**: Ultra-low-memory mode for large item counts
- [ ] **Custom Shapes**: Support for non-circular images (squares, stars, etc.)
- [ ] **Shader Effects**: Metallic, glass, or holographic visual effects
- [ ] **Accessibility**: TalkBack support and content descriptions

### Community Requests

Have a feature request? Contact the VsMobile team!

---

## 📄 License

**Internal Use Only**
© 2025 VsMobile Team. All rights reserved.

This library is proprietary and intended for internal use within VsMobile projects only.

---

## 🤝 Support

For questions, bug reports, or feature requests:

- **Team Lead**: [Your Name]
- **Email**: [team@vsmobile.com]
- **Slack**: #mobile-dev-support

---

## 📝 Changelog

### Version 1.0.0 (2025-01-30)

- ✅ Initial release
- ✅ Generic API with lambda support
- ✅ Coil integration for Android
- ✅ Full parameter customization
- ✅ Click callback support
- ✅ Custom placeholder/error handling
- ✅ Optimized performance for 30-100 items

---

## 🎓 Credits

- **Original Concept**: Inspired by `InfiniteGlobeAnimation` from `compose_concepts` project
- **Algorithm**: Fibonacci sphere distribution (mathematical standard)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/) by Instacart
- **Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) by Google

---

**Made with ❤️ by the VsMobile Team**
