# Getting Started with CyberGlobo 🚀

Questa guida ti aiuterà a integrare **CyberGlobo** nel progetto VsMobile in 10 minuti.

---

## ⚡ Quick Start (5 Step)

### Step 1: Copia il Modulo

Copia la cartella `cyberglobo/` nella root del tuo progetto Android (es. `VsMobile/`).

```
VsMobile/
├── app/
├── cyberglobo/       ← Copia qui
│   ├── src/
│   ├── build.gradle.kts
│   └── README.md
└── settings.gradle.kts
```

### Step 2: Includi il Modulo in `settings.gradle.kts`

Aggiungi questa riga in `VsMobile/settings.gradle.kts`:

```kotlin
include(":app")
include(":cyberglobo")  // ← Aggiungi questa linea
```

### Step 3: Aggiungi Dipendenza in `app/build.gradle.kts`

```kotlin
dependencies {
    implementation(project(":cyberglobo"))  // ← Aggiungi questa linea

    // ... altre dipendenze esistenti
}
```

### Step 4: Sync Gradle

In Android Studio:
- Click su **File → Sync Project with Gradle Files**
- Attendi che il sync completi (circa 1-2 minuti)

### Step 5: Usa CyberGlobo!

```kotlin
import com.vsmobile.cyberglobo.CyberGlobo
import com.example.vsmobile.data.FriendItem

@Composable
fun MyScreen(friends: List<FriendItem>) {
    CyberGlobo(
        items = friends,
        imageUrl = { friend -> friend.imageUrl },
        onImageClick = { friend ->
            println("Clicked: ${friend.name}")
        }
    )
}
```

✅ **Fatto!** La libreria è pronta all'uso.

---

## 🧪 Test di Verifica

### Test 1: Build del Modulo

Verifica che il modulo si compili correttamente:

```bash
./gradlew :cyberglobo:build
```

**Output atteso:**
```
BUILD SUCCESSFUL in 10s
```

### Test 2: Esempio Minimo

Crea un file di test `TestCyberGloboScreen.kt`:

```kotlin
package com.example.vsmobile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.vsmobile.cyberglobo.CyberGlobo

@Composable
fun TestCyberGloboScreen() {
    val testImages = List(50) { index ->
        "https://i.pravatar.cc/150?u=$index"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        CyberGlobo(
            items = testImages,
            imageUrl = { url -> url }
        )
    }
}
```

### Test 3: Integrazione con FriendItem

Usa FriendsViewModel esistente:

```kotlin
@Composable
fun FriendsGlobeTest(viewModel: FriendsViewModel) {
    val friends by viewModel.friendsFlow.collectAsState(initial = emptyList())

    CyberGlobo(
        items = friends,
        imageUrl = { friend ->
            when {
                friend.imageUrl.isNullOrBlank() -> null
                friend.imageUrl.startsWith("http") -> friend.imageUrl
                else -> BuildConfig.BASE_URL.trimEnd('/') + friend.imageUrl
            }
        },
        onImageClick = { friend ->
            Log.d("CyberGlobo", "Clicked friend: ${friend.name}")
        }
    )
}
```

---

## 🔧 Troubleshooting

### Errore: "Unresolved reference: cyberglobo"

**Soluzione:**
1. Verifica che `include(":cyberglobo")` sia presente in `settings.gradle.kts`
2. Sync Gradle di nuovo: `File → Sync Project with Gradle Files`
3. Riavvia Android Studio

### Errore: "Cannot resolve symbol 'CyberGlobo'"

**Soluzione:**
1. Verifica che la dipendenza `implementation(project(":cyberglobo"))` sia in `app/build.gradle.kts`
2. Verifica che l'import sia corretto:
   ```kotlin
   import com.vsmobile.cyberglobo.CyberGlobo
   ```
3. Clean & Rebuild: `Build → Clean Project`, poi `Build → Rebuild Project`

### Errore: "Manifest merger failed"

**Soluzione:**
- Il manifest di cyberglobo è minimo e non dovrebbe dare conflitti
- Se necessario, aggiungi `tools:replace="android:label"` nel manifest principale

### Immagini non caricano

**Soluzione:**
1. Verifica permessi internet nel manifest principale:
   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   ```
2. Verifica che le URL siano valide (controlla Logcat per errori Coil)
3. Testa con URL pubbliche (es. `https://i.pravatar.cc/150`)

### Performance scadente

**Soluzione:**
1. Riduci numero di items (< 80 raccomandato)
2. Aumenta `rotationDuration` per rotazione più lenta
3. Disabilita `alphaEnabled` se non necessario
4. Usa thumbnails (immagini 150x150px) invece di immagini full-size

---

## 📚 Prossimi Passi

1. **Leggi la documentazione completa**: [README.md](./README.md)
2. **Esplora esempi pratici**: [EXAMPLE_USAGE.md](./EXAMPLE_USAGE.md)
3. **Integra nel progetto VsMobile**: Segui gli esempi per FriendItem
4. **Personalizza**: Modifica parametri (size, colors, rotation speed)
5. **Test su device reale**: Verifica performance e UX

---

## 🎯 Checklist di Integrazione

- [ ] Modulo `cyberglobo/` copiato nel progetto
- [ ] `settings.gradle.kts` aggiornato con `include(":cyberglobo")`
- [ ] `app/build.gradle.kts` aggiornato con `implementation(project(":cyberglobo"))`
- [ ] Gradle sync completato con successo
- [ ] Build del modulo `:cyberglobo:build` eseguita senza errori
- [ ] Esempio minimo testato e funzionante
- [ ] Integrazione con `FriendItem` testata
- [ ] Parametri personalizzati testati (size, colors, rotation)
- [ ] Click callback testato (se necessario)
- [ ] Performance verificata su device reale

---

## 💡 Suggerimenti Rapidi

### Esempio Rapido: Globe Amici (Copy-Paste Ready)

```kotlin
package com.example.vsmobile.ui.friends

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.vsmobile.BuildConfig
import com.example.vsmobile.data.FriendItem
import com.example.vsmobile.friends.FriendsViewModel
import com.vsmobile.cyberglobo.CyberGlobo

@Composable
fun FriendsGlobeView(
    viewModel: FriendsViewModel,
    onFriendClick: (FriendItem) -> Unit
) {
    val friends by viewModel.friendsFlow.collectAsState(initial = emptyList())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        CyberGlobo(
            items = friends,
            imageUrl = { friend ->
                when {
                    friend.imageUrl.isNullOrBlank() -> null
                    friend.imageUrl.startsWith("http", ignoreCase = true) -> friend.imageUrl
                    else -> BuildConfig.BASE_URL.trimEnd('/') + friend.imageUrl
                }
            },
            size = 400.dp,
            imageSize = 50.dp,
            rotationDuration = 15000,
            alphaEnabled = true,
            onImageClick = onFriendClick,
            modifier = Modifier.fillMaxSize()
        )
    }
}
```

**Uso:**

```kotlin
// In Fragment
ComposeView(requireContext()).apply {
    setContent {
        FriendsGlobeView(
            viewModel = friendsViewModel,
            onFriendClick = { friend ->
                // Navigate to detail
                findNavController().navigate(
                    R.id.action_globe_to_detail,
                    bundleOf("friendId" to friend.id)
                )
            }
        )
    }
}
```

---

## 📞 Supporto

Se hai domande o problemi:

1. **Documentazione completa**: Leggi [README.md](./README.md) per API reference
2. **Esempi pratici**: Vedi [EXAMPLE_USAGE.md](./EXAMPLE_USAGE.md) per scenari comuni
3. **Team Mobile**: Contatta il team su Slack #mobile-dev-support
4. **Issue**: Apri una segnalazione su GitHub/Jira (se configurato)

---

**Pronto a creare un globo incredibile? Let's go! 🌍✨**
