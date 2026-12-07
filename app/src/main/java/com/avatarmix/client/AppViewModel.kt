package com.avatarmix.client

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)

    var robloxName by mutableStateOf("")
    var mcName by mutableStateOf("")
    var skinName by mutableStateOf("AvatarMix")
    var loading by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)

    var user by mutableStateOf<RobloxUser?>(null)
    var headshot by mutableStateOf<Bitmap?>(null)
    var baseSkin by mutableStateOf(SkinMixer.normalize(SkinMixer.defaultSkin()))
    var cfg by mutableStateOf(MixConfig())
    var result by mutableStateOf<Bitmap?>(null)

    var favorites by mutableStateOf(store.list("fav"))
    var history by mutableStateOf(store.list("his"))
    var recent by mutableStateOf(store.recent())
    var accent by mutableIntStateOf(store.accent)

    init { remix() }

    fun remix() {
        val u = user
        result = if (u == null) SkinMixer.normalize(baseSkin)
        else SkinMixer.mix(baseSkin, u.colors, headshot, cfg)
    }

    fun updateCfg(c: MixConfig) { cfg = c; remix() }

    fun setMode(part: Part, mode: PartMode) =
        updateCfg(cfg.copy(modes = cfg.modes + (part to mode)))

    fun setAll(mode: PartMode) =
        updateCfg(cfg.copy(modes = Part.values().associateWith { mode }))

    fun randomize() {
        val modes = Part.values().associateWith { PartMode.values().random() }
        updateCfg(cfg.copy(modes = modes, strength = 0.3f + Random.nextFloat() * 0.6f))
    }

    @JvmName("setAccentCustom")
    fun setAccent(i: Int) { accent = i; store.accent = i }

    fun searchRoblox() {
        val q = robloxName.trim()
        if (q.isEmpty() || loading) return
        loading = true
        viewModelScope.launch {
            try {
                val u = RobloxApi.findUser(q)
                val h = RobloxApi.loadBitmap(u.headshotUrl)
                user = u
                headshot = h
                store.addRecent(u.name)
                recent = store.recent()
                remix()
                message = "Avatar ${u.displayName} dimuat"
            } catch (e: Exception) {
                message = e.message ?: "Gagal memuat avatar Roblox"
            }
            loading = false
        }
    }

    fun searchMinecraft() {
        val q = mcName.trim()
        if (q.isEmpty() || loading) return
        loading = true
        viewModelScope.launch {
            try {
                val s = MojangApi.fetchSkin(q)
                baseSkin = SkinMixer.normalize(s.bitmap)
                cfg = cfg.copy(slim = s.slim)
                remix()
                message = "Skin ${s.name} dimuat"
            } catch (e: Exception) {
                message = e.message ?: "Gagal memuat skin Minecraft"
            }
            loading = false
        }
    }

    fun importSkin(uri: Uri) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                try {
                    getApplication<Application>().contentResolver.openInputStream(uri)
                        ?.use { BitmapFactory.decodeStream(it) }
                } catch (e: Exception) {
                    null
                }
            }
            val ok = bmp != null && bmp.width >= 64 &&
                (bmp.height == bmp.width || bmp.height * 2 == bmp.width)
            if (!ok || bmp == null) {
                message = "Skin harus PNG 64x64 atau 64x32"
            } else {
                baseSkin = SkinMixer.normalize(bmp)
                remix()
                message = "Skin diimpor"
            }
        }
    }

    fun resetBase() {
        baseSkin = SkinMixer.normalize(SkinMixer.defaultSkin())
        cfg = cfg.copy(slim = false)
        remix()
        message = "Kembali ke skin bawaan"
    }

    // ---------- Ekspor ----------
    private fun launchPack(ctx: Context, skin: Bitmap, name: String, slim: Boolean, open: Boolean) {
        try {
            val file = McpackBuilder.build(ctx, skin, name, slim)
            if (open) {
                if (McpackBuilder.openInMinecraft(ctx, file)) {
                    message = "Mengirim ke Minecraft..."
                } else {
                    message = "Minecraft Bedrock tidak ditemukan, pakai Bagikan"
                    McpackBuilder.share(ctx, file)
                }
            } else {
                McpackBuilder.share(ctx, file)
            }
        } catch (e: Exception) {
            message = "Gagal: ${e.message}"
        }
    }

    fun export(ctx: Context, open: Boolean) {
        val skin = result ?: return
        history = store.add("his", skinName, skin, cfg.slim)
        launchPack(ctx, skin, skinName, cfg.slim, open)
    }

    fun exportSaved(ctx: Context, kind: String, s: SavedSkin) {
        val bmp = store.load(kind, s.id) ?: run { message = "File skin hilang"; return }
        launchPack(ctx, bmp, s.name, s.slim, true)
    }

    fun saveGallery(ctx: Context) {
        val bmp = result ?: return
        if (Build.VERSION.SDK_INT < 29) {
            message = "Simpan PNG butuh Android 10+, gunakan Bagikan"
            return
        }
        try {
            val v = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "AvatarMix_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AvatarMix")
            }
            val uri = ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v)
                ?: throw RuntimeException("tidak bisa membuat file")
            ctx.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            message = "Skin PNG disimpan di Pictures/AvatarMix"
        } catch (e: Exception) {
            message = "Gagal menyimpan: ${e.message}"
        }
    }

    // ---------- Favorit & riwayat ----------
    fun thumb(kind: String, id: String): Bitmap? = store.load(kind, id)

    fun addFavorite() {
        val r = result ?: return
        favorites = store.add("fav", skinName, r, cfg.slim)
        message = "Ditambahkan ke Favorit"
    }

    fun favSaved(kind: String, s: SavedSkin) {
        val bmp = store.load(kind, s.id) ?: return
        favorites = store.add("fav", s.name, bmp, s.slim)
        message = "Ditambahkan ke Favorit"
    }

    fun useSaved(kind: String, s: SavedSkin) {
        val bmp = store.load(kind, s.id) ?: run { message = "File skin hilang"; return }
        baseSkin = SkinMixer.normalize(bmp)
        cfg = cfg.copy(modes = Part.values().associateWith { PartMode.MINECRAFT }, slim = s.slim)
        skinName = s.name
        remix()
        message = "Dimuat sebagai skin dasar"
    }

    fun removeSaved(kind: String, id: String) {
        if (kind == "fav") favorites = store.remove(kind, id) else history = store.remove(kind, id)
    }

    fun clearAll(kind: String) {
        store.clear(kind)
        if (kind == "fav") favorites = emptyList() else history = emptyList()
    }
}
