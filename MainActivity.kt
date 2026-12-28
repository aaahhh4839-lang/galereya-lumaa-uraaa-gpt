package com.luma.gallery

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage

private data class Photo(val uri: Uri, val date: Long, val isVideo: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        setContent { LumaApp() }
    }
}

@Composable
private fun LumaApp() {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    var photos by remember { mutableStateOf<List<Photo>>(emptyList()) }
    var selected by remember { mutableStateOf<Photo?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    var permissionGranted by remember { mutableStateOf(activity.hasMediaPermission()) }

    val permissions = remember {
        if (Build.VERSION.SDK_INT >= 34) arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        ) else if (Build.VERSION.SDK_INT >= 33) arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO
        ) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionGranted = result.values.any { it }
        if (permissionGranted) photos = activity.loadPhotos() 
    }

    fun refresh() { photos = activity.loadPhotos() }
    LaunchedEffect(permissionGranted) { if (permissionGranted) refresh() }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Color(0xFF08090C), surface = Color(0xFF111318),
        primary = Color(0xFFF4F4F6), onBackground = Color(0xFFF4F4F6),
        onSurface = Color(0xFFF4F4F6)
    )) {
        Box(Modifier.fillMaxSize().background(Color(0xFF08090C))) {
            if (selected != null) {
                PhotoViewer(photo = selected!!, onBack = { selected = null })
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 22.dp, end = 20.dp, top = 24.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("LIBRARY", color = Color(0xFF92949D), fontSize = 10.sp, letterSpacing = 2.4.sp, fontWeight = FontWeight.SemiBold)
                            Text("Recent", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
                            Text(if (permissionGranted) "${photos.size} items" else "Your photos, in one place", color = Color(0xFF858892), fontSize = 13.sp)
                        }
                        GlassIconButton(Icons.Rounded.Search) { }
                    }
                    if (!permissionGranted) {
                        Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Collections, null, tint = Color.White, modifier = Modifier.size(42.dp))
                            Spacer(Modifier.height(18.dp))
                            Text("Your library starts here", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text("Allow access to photos and videos to see your library.", color = Color(0xFF9A9DA7), fontSize = 14.sp)
                            Spacer(Modifier.height(22.dp))
                            Button(onClick = { permissionLauncher.launch(permissions) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) { Text("Allow access") }
                        }
                    } else if (photos.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No photos yet", color = Color(0xFF858892), fontSize = 15.sp)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(start = 2.dp, end = 2.dp, bottom = 116.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(photos, key = { it.uri.toString() }) { photo ->
                                AsyncImage(
                                    model = photo.uri,
                                    contentDescription = if (photo.isVideo) "Video" else "Photo",
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(2.dp)).clickable { selected = photo },
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }
                        }
                    }
                }
                GlassNavigationBar(tab = tab, onSelect = { tab = it }, modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 22.dp, vertical = 22.dp))
            }
        }
    }
}

@Composable
private fun GlassIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = .09f)).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun GlassNavigationBar(tab: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val items = listOf(Icons.Rounded.Collections, Icons.Rounded.Album, Icons.Rounded.FavoriteBorder, Icons.Rounded.Settings)
    Row(
        modifier.height(68.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(Color(0xDDE7EAF2), Color(0xA61B1D24))))
            .padding(7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, icon ->
            val active = tab == index
            val scale by animateFloatAsState(if (active) 1f else .92f, spring(stiffness = Spring.StiffnessMedium), label = "tabScale")
            Box(
                Modifier.weight(1f).fillMaxHeight().scale(scale).clip(RoundedCornerShape(22.dp))
                    .background(if (active) Color.White.copy(alpha = .22f) else Color.Transparent)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = if (active) Color.White else Color(0xFFB7BAC4), modifier = Modifier.size(23.dp))
            }
        }
    }
}

@Composable
private fun PhotoViewer(photo: Photo, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AsyncImage(model = photo.uri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
        Box(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), contentAlignment = Alignment.CenterStart) {
            Box(Modifier.clip(CircleShape).background(Color(0x66000000)).clickable(onClick = onBack).padding(horizontal = 17.dp, vertical = 11.dp)) {
                Text("‹  Library", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

private fun ComponentActivity.hasMediaPermission(): Boolean {
    val permissions = if (Build.VERSION.SDK_INT >= 34) listOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    else if (Build.VERSION.SDK_INT >= 33) listOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
    else listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    return permissions.any { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }
}

private fun ComponentActivity.loadPhotos(): List<Photo> {
    val result = mutableListOf<Photo>()
    val collection = MediaStore.Files.getContentUri("external")
    val projection = arrayOf(MediaStore.Files.FileColumns._ID, MediaStore.Files.FileColumns.MEDIA_TYPE, MediaStore.Files.FileColumns.DATE_ADDED)
    val selection = "${MediaStore.Files.FileColumns.MEDIA_TYPE}=? OR ${MediaStore.Files.FileColumns.MEDIA_TYPE}=?"
    val args = arrayOf(MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString(), MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString())
    val sort = "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
    contentResolver.query(collection, projection, selection, args, sort)?.use { cursor: Cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
        val typeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
        val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)
        while (cursor.moveToNext()) {
            val id = cursor.getLong(idCol)
            val type = cursor.getInt(typeCol)
            val date = cursor.getLong(dateCol)
            val base = if (type == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            result += Photo(ContentUris.withAppendedId(base, id), date, type == MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO)
        }
    }
    return result
}
