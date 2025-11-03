package com.vsmobile.cyberglobo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * CyberGlobo - A 3D-like infinite rotating globe of images for Android Compose.
 *
 * This component displays a collection of items as images arranged on a virtual sphere,
 * creating a 3D illusion with perspective scaling, rotation, and depth effects.
 *
 * @param T The type of items to display (e.g., FriendItem, User, etc.)
 * @param items The list of items to display on the globe
 * @param imageUrl Lambda to extract the image URL from each item. Return null for placeholder.
 * @param modifier Modifier for the globe container
 * @param size The diameter of the globe (default: 450.dp)
 * @param imageSize The size of individual images on the globe (default: 40.dp)
 * @param rotationDuration Duration in milliseconds for one full rotation (default: 12000ms)
 * @param dragSensitivity Sensitivity of manual drag rotation. Higher = more sensitive (default: 0.1355f)
 * @param alphaEnabled Whether to apply fade effect based on depth (default: true)
 * @param backgroundColor Background color of the globe container (default: Color.Transparent)
 * @param imageLoader Optional Coil ImageLoader with custom configuration (e.g., User-Agent, auth headers). If null, uses default from context.
 * @param placeholderContent Composable content shown while images are loading (default: CircularProgressIndicator)
 * @param errorContent Composable content shown when image loading fails (default: Text with "(•_•)")
 * @param onImageClick Optional callback when an image is clicked. Receives the clicked item.
 *
 * @sample
 * ```kotlin
 * CyberGlobo(
 *     items = friendsList,
 *     imageUrl = { friend -> friend.imageUrl },
 *     size = 400.dp,
 *     alphaEnabled = true,
 *     onImageClick = { friend ->
 *         println("Clicked on ${friend.name}")
 *     }
 * )
 * ```
 */
@Composable
fun <T> CyberGlobo(
    items: List<T>,
    imageUrl: (T) -> String?,
    modifier: Modifier = Modifier,
    size: Dp = CyberGloboDefaults.SIZE,
    imageSize: Dp = CyberGloboDefaults.IMAGE_SIZE,
    rotationDuration: Int = CyberGloboDefaults.ROTATION_DURATION,
    dragSensitivity: Float = CyberGloboDefaults.DRAG_SENSITIVITY,
    alphaEnabled: Boolean = CyberGloboDefaults.ALPHA_ENABLED,
    backgroundColor: Color = CyberGloboDefaults.BACKGROUND_COLOR,
    imageLoader: coil.ImageLoader? = null,
    placeholderContent: @Composable () -> Unit = { CyberGloboDefaults.PlaceholderContent() },
    errorContent: @Composable (Throwable?) -> Unit = { CyberGloboDefaults.ErrorContent() },
    onImageClick: ((T) -> Unit)? = null
) {
    // Precompute sphere points using Fibonacci sphere algorithm for uniform distribution
    val spherePoints = remember(items.size) {
        List(items.size) { i ->
            val phi = acos(1 - 2f * (i + 0.5f) / items.size) - (PI / 2)
            val theta = (PI * (1 + sqrt(5.0))) * i // golden angle
            Pair(phi.toFloat(), theta.toFloat())
        }
    }

    // Manual drag state
    val hState = remember { mutableStateOf(0f) }

    // Automatic infinite rotation
    val infiniteTransition = rememberInfiniteTransition(label = "globe_rotation")
    val baseRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(rotationDuration, easing = LinearEasing)
        ),
        label = "rotation"
    )

    // Combined rotation (auto + manual drag)
    val r by remember {
        derivedStateOf {
            baseRotation + hState.value
        }
    }

    val context = LocalContext.current

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                // Draw background
                drawRect(color = backgroundColor)
            }
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    hState.value += (delta * dragSensitivity)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        spherePoints.forEachIndexed { index, (phi, thetaBase) ->
            val radius = size.value
            val theta = -(thetaBase + r.toRadians()) % (2 * PI).toFloat()

            // Project 3D sphere coordinates to 2D plane
            val x = (radius * cos(phi) * cos(theta))
            val y = (radius * sin(phi))
            val z = (radius * cos(phi) * sin(theta))

            // Perspective scaling (simulate depth)
            val scale = 0.3f + 0.7f * ((z / radius + 1f) / 2f)
            val depth = cos(scale)

            val item = items[index]
            val url = imageUrl(item)

            // Debug log per verificare URL
            if (index < 3) { // Log solo prime 3 immagini per non intasare
                android.util.Log.d("CyberGlobo", "Loading image $index: $url")
            }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = x
                        translationY = y
                        scaleX = (scale * 1.95f) - depth
                        scaleY = (scale * 1.95f) - depth
                        if (alphaEnabled) {
                            alpha = (scale * 2) - .98f
                        }
                    }
                    .zIndex(z)
                    .clip(CircleShape)
                    .size(imageSize)
                    .then(
                        if (onImageClick != null) {
                            Modifier.clickable { onImageClick(item) }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Usa SubcomposeAsyncImage per gestire loading/error/success
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(url)
                        .crossfade(true)
                        .build(),
                    imageLoader = imageLoader ?: coil.Coil.imageLoader(context),
                    contentDescription = "Item ${index + 1}",
                    modifier = Modifier.size(imageSize)
                ) {
                    val state = painter.state
                    when (state) {
                        is coil.compose.AsyncImagePainter.State.Loading -> {
                            if (index < 3) {
                                android.util.Log.d("CyberGlobo", "Image $index: Loading...")
                            }
                            placeholderContent()
                        }
                        is coil.compose.AsyncImagePainter.State.Error -> {
                            if (index < 3) {
                                android.util.Log.e("CyberGlobo", "Image $index: Error - ${state.result.throwable.message}")
                            }
                            errorContent(state.result.throwable)
                        }
                        is coil.compose.AsyncImagePainter.State.Success -> {
                            if (index < 3) {
                                android.util.Log.d("CyberGlobo", "Image $index: Success!")
                            }
                            SubcomposeAsyncImageContent()
                        }
                        else -> {
                            placeholderContent()
                        }
                    }
                }
            }
        }
    }
}

/**
 * Default values for CyberGlobo parameters.
 */
object CyberGloboDefaults {
    /** Default globe diameter */
    val SIZE: Dp = 450.dp

    /** Default individual image size */
    val IMAGE_SIZE: Dp = 40.dp

    /** Default rotation duration in milliseconds (12 seconds per rotation) */
    const val ROTATION_DURATION: Int = 12000

    /** Default drag sensitivity for manual rotation */
    const val DRAG_SENSITIVITY: Float = 0.1355f

    /** Default alpha fade effect enabled */
    const val ALPHA_ENABLED: Boolean = true

    /** Default background color (transparent) */
    val BACKGROUND_COLOR: Color = Color.Transparent

    /**
     * Default placeholder content shown while images are loading.
     */
    @Composable
    fun PlaceholderContent() {
        CircularProgressIndicator()
    }

    /**
     * Default error content shown when image loading fails.
     */
    @Composable
    fun ErrorContent() {
        Text("(•_•)")
    }
}

/**
 * Extension function to convert degrees to radians.
 */
private fun Float.toRadians(): Float = (this * (PI / 180.0)).toFloat()
