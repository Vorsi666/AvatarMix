package com.avatarmix.client.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avatarmix.client.AppViewModel

@Composable
fun SettingsScreen(vm: AppViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Warna aksen")
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Accents.forEachIndexed { i, c ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    if (vm.accent == i) 3.dp else 1.dp,
                                    if (vm.accent == i) Color.White else Color(0x55FFFFFF),
                                    CircleShape
                                )
                                .clickable { vm.setAccent(i) }
                        )
                        Hint(AccentNames[i])
                    }
                }
            }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Data")
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { vm.clearAll("his") }, modifier = Modifier.fillMaxWidth()) {
                Text("Hapus riwayat")
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { vm.clearAll("fav") }, modifier = Modifier.fillMaxWidth()) {
                Text("Hapus favorit")
            }
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Cara pakai")
            Spacer(Modifier.height(6.dp))
            Text(
                "1. Cari avatar di tab Roblox.\n" +
                    "2. Di Mixer, pilih skin Minecraft (upload atau username Java) lalu atur campurannya.\n" +
                    "3. Tekan Buka di Minecraft. Minecraft akan mengimpor skin pack.\n" +
                    "4. Di Minecraft, buka menu karakter dan cari skin pack dengan nama yang kamu isi (biasanya di Skin Klasik / Dimiliki).",
                fontSize = 13.sp
            )
        }

        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Tentang")
            Spacer(Modifier.height(6.dp))
            Hint(
                "AvatarMix v1.0. Aplikasi penggemar, bukan produk resmi Mojang, Microsoft, atau Roblox. " +
                    "Gambar dan warna avatar Roblox diambil langsung dari API publik Roblox dan tidak disimpan di dalam aplikasi."
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}
