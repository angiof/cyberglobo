# CyberGlobo - Esempi di Utilizzo Pratico

Questo documento contiene esempi pratici completi per integrare **CyberGlobo** nell'app VsMobile.

---

## 📱 Esempio 1: Globe di Amici (Friend List)

### Scenario
Mostrare tutti gli amici dell'utente in un globo 3D, con possibilità di cliccare su un amico per vedere i dettagli.

### Codice Completo

```kotlin
package com.example.vsmobile.ui.friends

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.vsmobile.BuildConfig
import com.example.vsmobile.data.FriendItem
import com.example.vsmobile.friends.FriendsViewModel
import com.vsmobile.cyberglobo.CyberGlobo

@Composable
fun FriendsGlobeScreen(
    viewModel: FriendsViewModel = viewModel(),
    onFriendClick: (FriendItem) -> Unit,
    onBackToList: () -> Unit
) {
    val friends by viewModel.friendsFlow.collectAsState(initial = emptyList())
    val isLoading by viewModel.isLoading.collectAsState(initial = false)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A)) // Dark background
    ) {
        // Back button (top-left)
        IconButton(
            onClick = onBackToList,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.List,
                contentDescription = "Back to list",
                tint = Color.White
            )
        }

        // Loading or Globe
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF00E5FF)
                )
            }
            friends.isEmpty() -> {
                Text(
                    text = "No friends available",
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            else -> {
                CyberGlobo(
                    items = friends,
                    imageUrl = { friend ->
                        // Convert relative URLs to absolute
                        when {
                            friend.imageUrl.isNullOrBlank() -> null
                            friend.imageUrl.startsWith("http", ignoreCase = true) -> friend.imageUrl
                            else -> BuildConfig.BASE_URL.trimEnd('/') + friend.imageUrl
                        }
                    },
                    size = 420.dp,
                    imageSize = 55.dp,
                    rotationDuration = 18000, // 18 seconds per rotation (slow and smooth)
                    dragSensitivity = 0.15f,
                    alphaEnabled = true,
                    backgroundColor = Color.Transparent,
                    onImageClick = { friend ->
                        onFriendClick(friend)
                    },
                    placeholderContent = {
                        CircularProgressIndicator(
                            color = Color(0xFF00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    errorContent = {
                        Icon(
                            painter = painterResource(R.drawable.bot), // Fallback icon
                            contentDescription = "Error",
                            tint = Color.Gray
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Info text (bottom)
        Text(
            text = "Drag to rotate • Tap to view details",
            color = Color.White.copy(alpha = 0.5f),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
        )
    }
}
```

### Integrazione in Fragment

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
                var showGlobe by remember { mutableStateOf(false) }

                if (showGlobe) {
                    FriendsGlobeScreen(
                        viewModel = viewModel,
                        onFriendClick = { friend ->
                            // Navigate to friend detail
                            findNavController().navigate(
                                FriendsFragmentDirections.actionFriendsToDetail(friend.id)
                            )
                        },
                        onBackToList = {
                            showGlobe = false
                        }
                    )
                } else {
                    // Your existing FriendsList composable
                    FriendsList(
                        // ... existing params
                        onToggleGlobe = { showGlobe = true }
                    )
                }
            }
        }
    }
}
```

---

## 📱 Esempio 2: Globe con Timer Auto-Dismiss

### Scenario
Mostrare il globo per 10 secondi, poi tornare automaticamente alla lista.

```kotlin
@Composable
fun FriendsGlobeWithTimer(
    friends: List<FriendItem>,
    durationSeconds: Int = 10,
    onDismiss: () -> Unit
) {
    // Auto-dismiss dopo timer
    LaunchedEffect(Unit) {
        delay(durationSeconds * 1000L)
        onDismiss()
    }

    // Countdown timer display
    var remainingSeconds by remember { mutableStateOf(durationSeconds) }
    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        CyberGlobo(
            items = friends,
            imageUrl = { friend -> friend.imageUrl },
            modifier = Modifier.fillMaxSize()
        )

        // Countdown display (top-right)
        Text(
            text = "Closing in ${remainingSeconds}s",
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
    }
}
```

### Uso

```kotlin
var showGlobe by remember { mutableStateOf(false) }

if (showGlobe) {
    FriendsGlobeWithTimer(
        friends = friendsList,
        durationSeconds = 10,
        onDismiss = { showGlobe = false }
    )
}
```

---

## 📱 Esempio 3: Globe con Filtri (VIP, Legendary, Normal)

### Scenario
Mostrare solo amici filtrati per tipo (VIP, Legendary, Normal).

```kotlin
@Composable
fun FilteredFriendsGlobe(
    friends: List<FriendItem>,
    viewModel: FriendsViewModel = viewModel()
) {
    var selectedFilter by remember { mutableStateOf<FriendType?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Filter chips (top)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == null,
                onClick = { selectedFilter = null },
                label = { Text("All") }
            )
            FilterChip(
                selected = selectedFilter == FriendType.LEGENDARY,
                onClick = { selectedFilter = FriendType.LEGENDARY },
                label = { Text("Legendary") }
            )
            FilterChip(
                selected = selectedFilter == FriendType.VIP,
                onClick = { selectedFilter = FriendType.VIP },
                label = { Text("VIP") }
            )
            FilterChip(
                selected = selectedFilter == FriendType.NORMAL,
                onClick = { selectedFilter = FriendType.NORMAL },
                label = { Text("Normal") }
            )
        }

        // Filtered globe
        val filteredFriends = remember(friends, selectedFilter) {
            if (selectedFilter == null) {
                friends
            } else {
                friends.filter { it.friendType == selectedFilter }
            }
        }

        if (filteredFriends.isEmpty()) {
            Text(
                text = "No friends in this category",
                color = Color.White,
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize()
            )
        } else {
            CyberGlobo(
                items = filteredFriends,
                imageUrl = { friend -> friend.imageUrl },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
```

---

## 📱 Esempio 4: Globe con Colori Personalizzati per Tier

### Scenario
Colorare diversamente le immagini in base al friendType (Legendary = oro, VIP = cyan, Normal = grigio).

```kotlin
@Composable
fun TieredFriendsGlobe(
    friends: List<FriendItem>,
    onFriendClick: (FriendItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A0A0A),
                        Color(0xFF1A1A2E)
                    )
                )
            )
    ) {
        CyberGlobo(
            items = friends,
            imageUrl = { friend -> friend.imageUrl },
            size = 450.dp,
            imageSize = 50.dp,
            alphaEnabled = true,
            onImageClick = onFriendClick,
            placeholderContent = {
                // No placeholder (transparent loading)
                Box(Modifier.size(50.dp))
            },
            errorContent = { throwable ->
                // Colored error based on tier would require custom rendering
                // For now, use default
                Icon(
                    painter = painterResource(R.drawable.bot),
                    contentDescription = "Error",
                    tint = Color.Gray
                )
            },
            modifier = Modifier.fillMaxSize()
        )

        // Legend (bottom)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendItem(color = Color(0xFFFFD700), label = "Legendary")
            LegendItem(color = Color(0xFF00E5FF), label = "VIP")
            LegendItem(color = Color.Gray, label = "Normal")
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}
```

---

## 📱 Esempio 5: Globe con Statistiche

### Scenario
Mostrare statistiche degli amici (totale, online, offline) insieme al globo.

```kotlin
@Composable
fun FriendsGlobeWithStats(
    friends: List<FriendItem>
) {
    val onlineCount = remember(friends) {
        friends.count { it.status?.equals("active", ignoreCase = true) == true }
    }
    val offlineCount = remember(friends) {
        friends.size - onlineCount
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Globe
        CyberGlobo(
            items = friends,
            imageUrl = { friend -> friend.imageUrl },
            modifier = Modifier.fillMaxSize()
        )

        // Stats card (top)
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.1f)
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                StatItem(label = "Total", value = friends.size.toString())
                StatItem(label = "Online", value = onlineCount.toString(), color = Color.Green)
                StatItem(label = "Offline", value = offlineCount.toString(), color = Color.Gray)
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.bodySmall
        )
    }
}
```

---

## 📱 Esempio 6: Globe con Search (Filtra per Nome)

### Scenario
Aggiungere una barra di ricerca per filtrare gli amici nel globo.

```kotlin
@Composable
fun SearchableFriendsGlobe(
    friends: List<FriendItem>
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredFriends = remember(friends, searchQuery) {
        if (searchQuery.isBlank()) {
            friends
        } else {
            friends.filter { friend ->
                friend.name.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Search bar
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search friends...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        // Globe with filtered results
        if (filteredFriends.isEmpty()) {
            Text(
                text = "No friends found",
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize()
            )
        } else {
            CyberGlobo(
                items = filteredFriends,
                imageUrl = { friend -> friend.imageUrl },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
```

---

## 🎨 Esempio 7: Globe con Tema Cyberpunk Completo

### Scenario
Applicare un tema cyberpunk completo (sfondo, glow effects, neon colors).

```kotlin
@Composable
fun CyberpunkFriendsGlobe(friends: List<FriendItem>) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F0520), // Deep purple
                        Color(0xFF1A0F2E), // Dark purple
                        Color(0xFF0A0A0A)  // Black
                    )
                )
            )
    ) {
        // Neon grid background (optional, custom drawing)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 50.dp.toPx()
            for (i in 0 until size.width.toInt() step spacing.toInt()) {
                drawLine(
                    color = Color(0xFF00E5FF).copy(alpha = 0.1f),
                    start = Offset(i.toFloat(), 0f),
                    end = Offset(i.toFloat(), size.height),
                    strokeWidth = 1f
                )
            }
            for (i in 0 until size.height.toInt() step spacing.toInt()) {
                drawLine(
                    color = Color(0xFF00E5FF).copy(alpha = 0.1f),
                    start = Offset(0f, i.toFloat()),
                    end = Offset(size.width, i.toFloat()),
                    strokeWidth = 1f
                )
            }
        }

        // Globe with glow
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(500.dp)
                .blur(30.dp) // Outer glow
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00E5FF).copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        CyberGlobo(
            items = friends,
            imageUrl = { friend -> friend.imageUrl },
            size = 450.dp,
            imageSize = 55.dp,
            rotationDuration = 20000,
            alphaEnabled = true,
            backgroundColor = Color.Transparent,
            modifier = Modifier.fillMaxSize()
        )

        // Title (top)
        Text(
            text = "⚡ CYBER FRIENDS ⚡",
            color = Color(0xFF00E5FF),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp)
                .drawBehind {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF00E5FF).copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        )
                    )
                }
        )
    }
}
```

---

## 📝 Note Finali

### Consigli Generali

1. **Performance**: Per liste con 100+ amici, considera di limitare il numero di immagini visibili o usa thumbnails più piccole
2. **Accessibility**: Aggiungi `contentDescription` significative per screen readers
3. **Error Handling**: Gestisci sempre il caso di lista vuota e errori di rete
4. **State Management**: Usa `StateFlow` o `LiveData` dal ViewModel per gestire lo stato degli amici
5. **Memory**: Coil gestisce automaticamente il caching, ma monitora l'uso di memoria su dispositivi low-end

### Testing

Testa sempre su:
- Dispositivi reali (emulatori possono avere performance diverse)
- Diverse versioni Android (minSdk 24+)
- Liste vuote, liste con 1 elemento, liste grandi (100+)
- Connessioni di rete lente/assenti

---

**Per ulteriori domande, consulta il README.md principale o contatta il team mobile!** 🚀
