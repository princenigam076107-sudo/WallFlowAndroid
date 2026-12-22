package com.wallflow.app.ui

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wallflow.app.data.WallFlowState
import com.wallflow.app.data.WallpaperCategory
import com.wallflow.app.data.WallpaperInterval
import com.wallflow.app.data.WallpaperItem
import com.wallflow.app.data.WallpaperPreferences
import com.wallflow.app.data.WallpaperRenderer
import com.wallflow.app.data.WallpaperTarget
import com.wallflow.app.worker.WallpaperApplier
import com.wallflow.app.worker.WallpaperScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallFlowScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { WallpaperPreferences(context) }
    val state by prefs.stateFlow.collectAsState(initial = WallFlowState())

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(WallpaperCategory.ALL) }
    var previewItem by remember { mutableStateOf<WallpaperItem?>(null) }

    val allItems = remember(state.customUris) {
        WallpaperApplier.allAvailable(state.customUris)
    }

    val filteredItems = remember(allItems, selectedCategory) {
        if (selectedCategory == WallpaperCategory.ALL) allItems
        else allItems.filter { it.category == selectedCategory }
    }

    // Modern Android Photo Picker for adding user's own gallery photos
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val saved = mutableListOf<String>()
            uris.forEach { uri ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                saved.add(uri.toString())
            }
            scope.launch {
                prefs.addCustomUris(saved)
                Toast.makeText(
                    context,
                    "${saved.size} photo(s) added to Gallery & Queue",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Prince Wallpaper", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (state.autoEnabled) "Auto-Change Active" else "Wallpaper Changer",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.autoEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Add Photos")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Gallery Photo")
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.GridView, contentDescription = "Gallery") },
                    label = { Text("Gallery") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Auto-Change") },
                    label = { Text("Auto-Change") }
                )
            }
        }
    ) { innerPadding ->
        if (selectedTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WallpaperCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                // Wallpaper Grid
                if (filteredItems.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "No photos here yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Tap + to pick photos from your phone gallery",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredItems, key = { it.id }) { item ->
                            WallpaperCard(
                                item = item,
                                isFavorite = item.id in state.favorites,
                                inQueue = item.id in state.queue,
                                isActive = item.id == state.currentId,
                                onClick = { previewItem = item },
                                onToggleFav = { scope.launch { prefs.toggleFavorite(item.id) } },
                                onToggleQueue = { scope.launch { prefs.toggleQueue(item.id) } }
                            )
                        }
                    }
                }
            }
        } else {
            AutoChangerTab(
                state = state,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                onToggleAuto = { enabled ->
                    scope.launch {
                        prefs.setAutoEnabled(enabled)
                        if (enabled) {
                            WallpaperScheduler.schedule(context, state.intervalMinutes)
                            Toast.makeText(
                                context,
                                "Auto-Change ON (${state.intervalMinutes} min)",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            WallpaperScheduler.cancel(context)
                            Toast.makeText(context, "Auto-Change paused", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onSelectInterval = { interval ->
                    scope.launch {
                        prefs.setIntervalMinutes(interval.minutes)
                        if (state.autoEnabled) {
                            WallpaperScheduler.schedule(context, interval.minutes)
                        }
                    }
                },
                onSelectTarget = { target ->
                    scope.launch { prefs.setTarget(target) }
                },
                onToggleShuffle = { shuffle ->
                    scope.launch { prefs.setShuffle(shuffle) }
                },
                onChangeNow = {
                    scope.launch(Dispatchers.IO) {
                        val pool = allItems.filter { it.id in state.queue }.ifEmpty { allItems }
                        val next = pool.filter { it.id != state.currentId }.ifEmpty { pool }.random()
                        val ok = WallpaperApplier.apply(context, next, state.target)
                        if (ok) prefs.setCurrentId(next.id)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                context,
                                if (ok) "Applied: ${next.title}" else "Failed to set wallpaper",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )
        }
    }

    // Apply Wallpaper Preview Dialog
    previewItem?.let { item ->
        ApplyWallpaperDialog(
            item = item,
            onDismiss = { previewItem = null },
            onApply = { target ->
                scope.launch(Dispatchers.IO) {
                    val ok = WallpaperApplier.apply(context, item, target)
                    if (ok) prefs.setCurrentId(item.id)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            context,
                            if (ok) "Set on ${target.label}" else "Could not apply wallpaper",
                            Toast.LENGTH_SHORT
                        ).show()
                        previewItem = null
                    }
                }
            }
        )
    }
}

@Composable
private fun WallpaperCard(
    item: WallpaperItem,
    isFavorite: Boolean,
    inQueue: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
    onToggleFav: () -> Unit,
    onToggleQueue: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember(item.id) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.id) {
        bitmap = withContext(Dispatchers.IO) {
            WallpaperRenderer.loadBitmap(context, item, width = 360, height = 640)
        }
    }

    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 16f)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .then(
                if (isActive) Modifier.border(2.5.dp, MaterialTheme.colorScheme.primary, shape)
                else Modifier
            )
            .clickable(onClick = onClick)
    ) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top action pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (inQueue) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.5f))
                    .clickable(onClick = onToggleQueue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (inQueue) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = "Queue",
                    tint = if (inQueue) MaterialTheme.colorScheme.onPrimary else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(onClick = onToggleFav),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color(0xFFEF4444) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Bottom gradient title
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = item.title,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.category.label,
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun AutoChangerTab(
    state: WallFlowState,
    modifier: Modifier = Modifier,
    onToggleAuto: (Boolean) -> Unit,
    onSelectInterval: (WallpaperInterval) -> Unit,
    onSelectTarget: (WallpaperTarget) -> Unit,
    onToggleShuffle: (Boolean) -> Unit,
    onChangeNow: () -> Unit
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Automatic Wallpaper Rotation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.autoEnabled)
                            "Active · ${state.queue.size} wallpapers in queue"
                        else
                            "Paused · Runs in background using WorkManager",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(checked = state.autoEnabled, onCheckedChange = onToggleAuto)
            }
        }

        // Interval Picker
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Change Interval", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WallpaperInterval.entries.forEach { interval ->
                        FilterChip(
                            selected = state.intervalMinutes == interval.minutes,
                            onClick = { onSelectInterval(interval) },
                            label = { Text(interval.label) }
                        )
                    }
                }
                Text(
                    "Note: Android WorkManager allows a minimum background interval of 15 minutes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Target Screen Picker
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Apply Automatically To", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WallpaperTarget.entries.forEach { target ->
                        FilterChip(
                            selected = state.target == target,
                            onClick = { onSelectTarget(target) },
                            label = { Text(target.label) }
                        )
                    }
                }
            }
        }

        // Shuffle toggle
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shuffle, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Shuffle Queue", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Pick random wallpaper instead of sequential order",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(checked = state.shuffle, onCheckedChange = onToggleShuffle)
            }
        }

        Button(
            onClick = onChangeNow,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Change Wallpaper Now")
        }
    }
}

@Composable
private fun ApplyWallpaperDialog(
    item: WallpaperItem,
    onDismiss: () -> Unit,
    onApply: (WallpaperTarget) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set \"${item.title}\"") },
        text = { Text("Choose which screen you want to apply this wallpaper to:") },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { onApply(WallpaperTarget.BOTH) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Home & Lock Screen")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onApply(WallpaperTarget.HOME) }, modifier = Modifier.weight(1f)) {
                        Text("Home Only")
                    }
                    OutlinedButton(onClick = { onApply(WallpaperTarget.LOCK) }, modifier = Modifier.weight(1f)) {
                        Text("Lock Only")
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Cancel")
                }
            }
        }
    )
}
