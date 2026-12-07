package com.avatarmix.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.avatarmix.client.ui.Accents
import com.avatarmix.client.ui.AppBackground
import com.avatarmix.client.ui.AvatarMixTheme
import com.avatarmix.client.ui.McGreen
import com.avatarmix.client.ui.MixerScreen
import com.avatarmix.client.ui.RbBlue
import com.avatarmix.client.ui.RobloxScreen
import com.avatarmix.client.ui.SavedScreen
import com.avatarmix.client.ui.SettingsScreen

private data class TabItem(val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("Mixer", Icons.Default.Tune),
    TabItem("Roblox", Icons.Default.Face),
    TabItem("Favorit", Icons.Default.Favorite),
    TabItem("Riwayat", Icons.Default.History),
    TabItem("Setelan", Icons.Default.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: AppViewModel = viewModel()
            AvatarMixTheme {
                val base = MaterialTheme.colorScheme
                MaterialTheme(
                    colorScheme = base.copy(primary = Accents[vm.accent.coerceIn(0, Accents.lastIndex)])
                ) {
                    AppBackground { Root(vm) }
                }
            }
        }
    }
}

@Composable
private fun Root(vm: AppViewModel) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val snack = remember { SnackbarHostState() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.importSkin(uri)
    }

    LaunchedEffect(vm.message) {
        val m = vm.message
        if (m != null) {
            snack.showSnackbar(m)
            vm.message = null
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snack) },
        bottomBar = {
            NavigationBar(containerColor = Color(0xE60B0F14)) {
                tabs.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.icon, t.label) },
                        label = { Text(t.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = McGreen)) { append("Avatar") }
                    withStyle(SpanStyle(color = RbBlue)) { append("Mix") }
                },
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> MixerScreen(vm) { picker.launch("image/*") }
                    1 -> RobloxScreen(vm) { tab = 0 }
                    2 -> SavedScreen(vm, "fav") { tab = 0 }
                    3 -> SavedScreen(vm, "his") { tab = 0 }
                    else -> SettingsScreen(vm)
                }
            }
        }
    }
}
