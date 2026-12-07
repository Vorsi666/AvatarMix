package com.avatarmix.client.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avatarmix.client.AppViewModel
import com.avatarmix.client.Preview
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedScreen(vm: AppViewModel, kind: String, onUse: () -> Unit) {
    val ctx = LocalContext.current
    val list = if (kind == "fav") vm.favorites else vm.history
    val title = if (kind == "fav") "Favorit" else "Riwayat"
    val fmt = remember { SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID")) }

    if (list.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Belum ada isi di $title", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { vm.clearAll(kind) }) { Text("Hapus semua") }
                }
            }
            items(list, key = { it.id }) { s ->
                GlassCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val bmp = remember(s.id) { vm.thumb(kind, s.id) }
                        val pv = remember(bmp) {
                            if (bmp != null && bmp.width == 64 && bmp.height == 64) Preview.render(bmp, false, 4) else null
                        }
                        if (pv != null) PixelImage(pv, Modifier.height(80.dp).width(40.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name, fontWeight = FontWeight.Bold, maxLines = 1)
                            Hint(fmt.format(Date(s.time)))
                            Hint(if (s.slim) "Slim" else "Klasik")
                        }
                        IconButton(onClick = { vm.useSaved(kind, s); onUse() }) {
                            Icon(Icons.Default.Edit, "Pakai di Mixer")
                        }
                        IconButton(onClick = { vm.exportSaved(ctx, kind, s) }) {
                            Icon(Icons.Default.Download, "Buka di Minecraft")
                        }
                        if (kind != "fav") {
                            IconButton(onClick = { vm.favSaved(kind, s) }) {
                                Icon(Icons.Default.Favorite, "Favorit")
                            }
                        }
                        IconButton(onClick = { vm.removeSaved(kind, s.id) }) {
                            Icon(Icons.Default.Delete, "Hapus")
                        }
                    }
                }
            }
        }
    }
}
