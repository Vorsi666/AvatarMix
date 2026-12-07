package com.avatarmix.client.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.avatarmix.client.AppViewModel
import com.avatarmix.client.Part
import com.avatarmix.client.PartMode
import com.avatarmix.client.Preview
import com.avatarmix.client.SkinMixer

@Composable
fun MixerScreen(vm: AppViewModel, onImport: () -> Unit) {
    val ctx = LocalContext.current
    var back by remember { mutableStateOf(false) }
    val res = vm.result
    val cfg = vm.cfg
    val u = vm.user

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Pratinjau ----
        GlassCard(Modifier.fillMaxWidth()) {
            if (res != null) {
                val pv = remember(res, back) { Preview.render(res, back, 10) }
                val tex = remember(res) { SkinMixer.upscale(res, 3) }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelImage(pv, Modifier.height(230.dp).clickable { back = !back })
                    PixelImage(tex, Modifier.size(140.dp))
                }
                Hint(if (back) "Tampak belakang · ketuk karakter untuk memutar" else "Tampak depan · ketuk karakter untuk memutar")
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (u != null) {
                    AsyncImage(
                        model = u.headshotUrl,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(u.displayName, fontWeight = FontWeight.Bold)
                        Hint("@${u.name} · Roblox")
                    }
                } else {
                    Hint("Belum ada avatar Roblox. Buka tab Roblox untuk mencari username.")
                }
            }
        }

        // ---- Sumber skin ----
        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Skin Minecraft")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onImport, modifier = Modifier.weight(1f)) {
                    IconLabel(Icons.Default.Upload, "Upload")
                }
                OutlinedButton(onClick = { vm.resetBase() }, modifier = Modifier.weight(1f)) {
                    IconLabel(Icons.Default.Refresh, "Bawaan")
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.mcName,
                onValueChange = { vm.mcName = it },
                label = { Text("Username Minecraft Java") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = { vm.searchMinecraft() },
                enabled = !vm.loading && vm.mcName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Ambil skin dari username")
            }
        }

        // ---- Campur per bagian ----
        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Campur per bagian")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PartMode.values().forEach { m ->
                    OutlinedButton(
                        onClick = { vm.setAll(m) },
                        modifier = Modifier.weight(1f),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
                    ) { Text("Semua ${m.label}", fontSize = 10.sp, maxLines = 1) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Part.values().forEach { part ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(part.label, Modifier.weight(0.8f), fontSize = 13.sp)
                    ModeSelector(
                        selected = cfg.modes[part] ?: PartMode.BLEND,
                        onSelect = { vm.setMode(part, it) },
                        modifier = Modifier.weight(2f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { vm.randomize() }, modifier = Modifier.fillMaxWidth()) {
                IconLabel(Icons.Default.Shuffle, "Acak kombinasi")
            }
        }

        // ---- Pengaturan ----
        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Pengaturan mixer")
            Spacer(Modifier.height(6.dp))
            SliderRow("Kekuatan warna Roblox", cfg.strength) { vm.updateCfg(cfg.copy(strength = it)) }
            SwitchRow("Wajah Roblox asli di skin", cfg.faceEnabled) { vm.updateCfg(cfg.copy(faceEnabled = it)) }
            if (cfg.faceEnabled) {
                SliderRow("Opasitas wajah", cfg.faceOpacity) { vm.updateCfg(cfg.copy(faceOpacity = it)) }
            }
            SwitchRow("Pertahankan overlay (jaket, topi)", cfg.keepOverlays) { vm.updateCfg(cfg.copy(keepOverlays = it)) }
            SwitchRow("Lengan Slim (model Alex)", cfg.slim) { vm.updateCfg(cfg.copy(slim = it)) }
        }

        // ---- Ekspor ----
        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Ekspor ke Minecraft")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.skinName,
                onValueChange = { vm.skinName = it },
                label = { Text("Nama skin pack") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = { vm.export(ctx, true) }, modifier = Modifier.fillMaxWidth()) {
                IconLabel(Icons.Default.PlayArrow, "Buka di Minecraft")
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.export(ctx, false) }, modifier = Modifier.weight(1f)) {
                    IconLabel(Icons.Default.Share, ".mcpack")
                }
                OutlinedButton(onClick = { vm.saveGallery(ctx) }, modifier = Modifier.weight(1f)) {
                    IconLabel(Icons.Default.Save, "PNG")
                }
                OutlinedButton(onClick = { vm.addFavorite() }, modifier = Modifier.weight(1f)) {
                    IconLabel(Icons.Default.Favorite, "Fav")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
