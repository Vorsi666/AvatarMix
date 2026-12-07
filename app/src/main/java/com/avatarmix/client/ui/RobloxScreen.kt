package com.avatarmix.client.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.avatarmix.client.AppViewModel

@Composable
fun RobloxScreen(vm: AppViewModel, onGoMixer: () -> Unit) {
    val focus = LocalFocusManager.current
    val u = vm.user

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlassCard(Modifier.fillMaxWidth()) {
            SectionTitle("Cari avatar Roblox")
            Hint("Data dan gambar diambil langsung dari API resmi Roblox.")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = vm.robloxName,
                onValueChange = { vm.robloxName = it },
                label = { Text("Username Roblox") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); vm.searchRoblox() })
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { focus.clearFocus(); vm.searchRoblox() },
                enabled = !vm.loading && vm.robloxName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (vm.loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else IconLabel(Icons.Default.Search, "Cari")
            }
            if (vm.recent.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Hint("Pencarian terakhir")
                Spacer(Modifier.height(4.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    vm.recent.forEach { name ->
                        Text(
                            name,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x22FFFFFF))
                                .clickable { vm.robloxName = name; vm.searchRoblox() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        if (u != null) {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = u.headshotUrl,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                    )
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(u.displayName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Hint("@${u.name} · ID ${u.id}")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = u.fullBodyUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(220.dp).weight(1f)
                    )
                    AsyncImage(
                        model = u.bustUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(180.dp).weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Hint("Warna tubuh asli")
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Swatch(u.colors.head, "Kepala")
                    Swatch(u.colors.torso, "Badan")
                    Swatch(u.colors.rightArm, "Tg Ka")
                    Swatch(u.colors.leftArm, "Tg Ki")
                    Swatch(u.colors.rightLeg, "Kk Ka")
                    Swatch(u.colors.leftLeg, "Kk Ki")
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onGoMixer, modifier = Modifier.fillMaxWidth()) {
                    IconLabel(Icons.Default.Tune, "Gabungkan di Mixer")
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
