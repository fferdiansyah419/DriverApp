package com.driverassistant.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private val Bg = Color(0xFF10131B)
private val Panel = Color(0xFF1A202B)
private val Panel2 = Color(0xFF232B38)
private val Accent = Color(0xFFFF6B35)
private val Mint = Color(0xFF54D6B2)
private val Muted = Color(0xFF9AA6B6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DriverAssistantApp() }
    }
}

data class SavedPoint(val name: String, val detail: String)

@Composable
fun DriverAssistantApp() {
    var tab by remember { mutableStateOf(0) }
    var mode by remember { mutableStateOf("ShopeeFood") }
    var points by remember { mutableStateOf(listOf(SavedPoint("Area kuliner", "Titik rekomendasi pribadi"), SavedPoint("Titik mangkal 1", "Lokasi tersimpan"))) }
    var gpsText by remember { mutableStateOf("Izin lokasi belum diberikan") }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) {
            val lm = context.getSystemService(LocationManager::class.java)
            val loc: Location? = try {
                @Suppress("MissingPermission")
                lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            } catch (_: Exception) { null }
            gpsText = if (loc != null) "${"%.5f".format(loc.latitude)}, ${"%.5f".format(loc.longitude)}" else "Izin aktif · menunggu pembacaan lokasi baru"
        } else gpsText = "Izin lokasi ditolak"
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                val labels = listOf("Beranda", "Peta", "Titik", "GPS")
                val icons = listOf(Icons.Default.Home, Icons.Default.Map, Icons.Default.Bookmark, Icons.Default.MyLocation)
                labels.forEachIndexed { i, label ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(icons[i], null) }, label = { Text(label, fontSize = 11.sp) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = Accent, selectedTextColor = Accent, indicatorColor = Panel2, unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    0 -> HomeScreen(mode, { mode = it }, gpsText, onNavigate = { tab = it })
                    1 -> MapScreen(mode, onOpenMaps = { openMaps(context, it) })
                    2 -> PointsScreen(points, onAdd = { points = points + SavedPoint("Titik ${points.size + 1}", "Ditambahkan dari Driver Assistant") }, onOpen = { openMaps(context, it.name) })
                    else -> GpsScreen(gpsText, onRequest = { permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }, onSettings = { context.startActivity(Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)) })
                }
            }
        }
    }
}

@Composable
fun Header(subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(Accent, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.DeliveryDining, null, tint = Color.White) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text("DRIVER ASSISTANT", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp); Text(subtitle, color = Muted, fontSize = 12.sp) }
            Icon(Icons.Default.NotificationsNone, null, tint = Muted)
        }
    }
}

@Composable
fun HomeScreen(mode: String, onMode: (String) -> Unit, gps: String, onNavigate: (Int) -> Unit) {
    Header("Teman kerja di jalan")
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Halo, Driver! 👋", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Siapkan perjalananmu hari ini.", color = Muted, fontSize = 13.sp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("MODE AKTIVITAS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ShopeeFood", "Paket").forEach { label ->
                            FilterChip(selected = mode == label, onClick = { onMode(label) }, label = { Text(label) }, leadingIcon = { Icon(if (label == "Paket") Icons.Default.Inventory2 else Icons.Default.Restaurant, null) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Accent, selectedLabelColor = Color.White, selectedLeadingIconColor = Color.White))
                        }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel2), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.MyLocation, null, tint = Mint); Spacer(Modifier.width(8.dp)); Text("STATUS GPS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.height(9.dp)); Text(gps, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Aktifkan izin lokasi untuk melihat posisi perangkat.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        item { Text("Akses cepat", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Lihat peta", Icons.Default.Map, Modifier.weight(1f)) { onNavigate(1) }
                QuickTile("Titik favorit", Icons.Default.Bookmark, Modifier.weight(1f)) { onNavigate(2) }
                QuickTile("Cek GPS", Icons.Default.GpsFixed, Modifier.weight(1f)) { onNavigate(3) }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, null, tint = Accent, modifier = Modifier.size(25.dp)); Spacer(Modifier.width(12.dp))
                    Column { Text("Tips aman", fontWeight = FontWeight.Bold); Text("Pilih tempat mangkal yang legal, aman, dan tidak mengganggu lalu lintas.", color = Muted, fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
fun QuickTile(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 18.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, null, tint = Accent, modifier = Modifier.size(25.dp)); Spacer(Modifier.height(8.dp)); Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
fun MapScreen(mode: String, onOpenMaps: (String) -> Unit) {
    Header("Peta & area pilihan")
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Area potensial", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Pilih area untuk membukanya di aplikasi peta. Daftar ini bukan data keramaian order real-time.", color = Muted, fontSize = 12.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel2), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Map, null, tint = Accent, modifier = Modifier.size(48.dp)); Spacer(Modifier.height(8.dp)); Text("Peta perangkat", fontWeight = FontWeight.Bold); Text("Gunakan Google Maps untuk melihat kondisi dan rute terkini.", color = Muted, fontSize = 12.sp)
                Button(onClick = { onOpenMaps("restoran dan pusat kuliner") }, colors = ButtonDefaults.buttonColors(containerColor = Accent)) { Icon(Icons.Default.OpenInNew, null); Spacer(Modifier.width(6.dp)); Text("Cari area kuliner") }
            }
        }
        Text("Pencarian cepat", fontWeight = FontWeight.Bold)
        listOf("Restoran dan pusat kuliner", "Pusat perbelanjaan", "Area perkantoran", "SPBU dan tempat istirahat").forEach { item -> Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).clickable { onOpenMaps(item) }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Place, null, tint = Accent); Spacer(Modifier.width(12.dp)); Text(item, Modifier.weight(1f)); Icon(Icons.Default.ChevronRight, null, tint = Muted) } }
    }
}

@Composable
fun PointsScreen(points: List<SavedPoint>, onAdd: () -> Unit, onOpen: (SavedPoint) -> Unit) {
    Header("Lokasi tersimpan")
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Titik favorit", fontSize = 23.sp, fontWeight = FontWeight.Bold); Text("Simpan lokasi mangkal pilihanmu.", color = Muted, fontSize = 12.sp) }; Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = Accent)) { Icon(Icons.Default.Add, null); Text("Tambah") } }
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(points) { point -> Card(Modifier.fillMaxWidth().clickable { onOpen(point) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Bookmark, null, tint = Accent); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(point.name, fontWeight = FontWeight.Bold); Text(point.detail, color = Muted, fontSize = 11.sp) }; Icon(Icons.Default.Navigation, null, tint = Mint) } } } }
    }
}

@Composable
fun GpsScreen(gps: String, onRequest: () -> Unit, onSettings: () -> Unit) {
    Header("Informasi lokasi perangkat")
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("GPS Manager", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Box(Modifier.size(54.dp).background(Panel2, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.GpsFixed, null, tint = Mint, modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.height(14.dp)); Text("POSISI PERANGKAT", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text(gps, fontSize = 16.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(14.dp))
                Button(onClick = onRequest, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Accent)) { Text("Izinkan & periksa lokasi") }
                OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text("Pengaturan lokasi Android") }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel2), shape = RoundedCornerShape(16.dp)) { Text("Privasi: lokasi hanya dibaca setelah izin diberikan. Aplikasi ini tidak mengubah GPS yang dikirim ke Shopee Driver dan tidak menjanjikan prediksi order.", Modifier.padding(16.dp), color = Muted, fontSize = 12.sp) }
    }
}

private fun openMaps(context: android.content.Context, query: String) {
    val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(query))
    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
}
