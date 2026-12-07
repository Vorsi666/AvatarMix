package com.avatarmix.client

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object MojangApi {

    class McSkin(val bitmap: Bitmap, val slim: Boolean, val name: String)

    private fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 15000
        val code = c.responseCode
        if (code == 204 || code == 404) throw RuntimeException("Pemain Minecraft Java tidak ditemukan")
        if (code == 429) throw RuntimeException("Terlalu banyak permintaan, coba lagi sebentar")
        if (code !in 200..299) throw RuntimeException("Mojang API error ($code)")
        return c.inputStream.bufferedReader().use { it.readText() }
    }

    suspend fun fetchSkin(username: String): McSkin = withContext(Dispatchers.IO) {
        val p = JSONObject(
            get("https://api.mojang.com/users/profiles/minecraft/" + URLEncoder.encode(username.trim(), "UTF-8"))
        )
        val id = p.getString("id")
        val name = p.getString("name")
        val prof = JSONObject(get("https://sessionserver.mojang.com/session/minecraft/profile/$id"))
        val props = prof.getJSONArray("properties")
        var value: String? = null
        for (i in 0 until props.length()) {
            val o = props.getJSONObject(i)
            if (o.getString("name") == "textures") value = o.getString("value")
        }
        if (value == null) throw RuntimeException("Data skin tidak ditemukan")
        val tex = JSONObject(String(Base64.decode(value, Base64.DEFAULT)))
        val skin = tex.getJSONObject("textures").optJSONObject("SKIN")
            ?: throw RuntimeException("Pemain ini memakai skin default")
        val url = skin.getString("url").replace("http://", "https://")
        val slim = skin.optJSONObject("metadata")?.optString("model") == "slim"
        val bmp = URL(url).openStream().use { BitmapFactory.decodeStream(it) }
            ?: throw RuntimeException("Gagal membaca skin")
        McSkin(bmp, slim, name)
    }
}
