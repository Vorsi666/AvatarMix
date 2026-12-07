package com.avatarmix.client

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class RobloxColors(
    val head: Int,
    val torso: Int,
    val rightArm: Int,
    val leftArm: Int,
    val rightLeg: Int,
    val leftLeg: Int
)

data class RobloxUser(
    val id: Long,
    val name: String,
    val displayName: String,
    val colors: RobloxColors,
    val headshotUrl: String,
    val bustUrl: String,
    val fullBodyUrl: String
)

object RobloxApi {

    private fun http(url: String, body: String? = null): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 15000
        c.setRequestProperty("Accept", "application/json")
        if (body != null) {
            c.requestMethod = "POST"
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.use { it.write(body.toByteArray()) }
        }
        val code = c.responseCode
        if (code !in 200..299) throw RuntimeException("Roblox API error ($code)")
        return c.inputStream.bufferedReader().use { it.readText() }
    }

    private fun thumb(kind: String, id: Long, size: String): String = try {
        val json = JSONObject(
            http("https://thumbnails.roblox.com/v1/users/$kind?userIds=$id&size=$size&format=Png&isCircular=false")
        )
        json.getJSONArray("data").optJSONObject(0)?.optString("imageUrl", "") ?: ""
    } catch (e: Exception) {
        ""
    }

    private fun hex(s: String?): Int? {
        if (s.isNullOrBlank()) return null
        return try {
            Color.parseColor(if (s.startsWith("#")) s else "#$s")
        } catch (e: Exception) {
            null
        }
    }

    private fun pick(c3: JSONObject?, key3: String, bc: JSONObject?, keyId: String): Int =
        hex(c3?.optString(key3)) ?: brick(bc?.optInt(keyId, 194) ?: 194)

    private fun fetchColors(id: Long): RobloxColors = try {
        val av = JSONObject(http("https://avatar.roblox.com/v1/users/$id/avatar"))
        val c3 = av.optJSONObject("bodyColor3s")
        val bc = av.optJSONObject("bodyColors")
        RobloxColors(
            head = pick(c3, "headColor3", bc, "headColorId"),
            torso = pick(c3, "torsoColor3", bc, "torsoColorId"),
            rightArm = pick(c3, "rightArmColor3", bc, "rightArmColorId"),
            leftArm = pick(c3, "leftArmColor3", bc, "leftArmColorId"),
            rightLeg = pick(c3, "rightLegColor3", bc, "rightLegColorId"),
            leftLeg = pick(c3, "leftLegColor3", bc, "leftLegColorId")
        )
    } catch (e: Exception) {
        val g = 0xFFA3A2A5.toInt()
        RobloxColors(g, g, g, g, g, g)
    }

    suspend fun findUser(username: String): RobloxUser = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("usernames", JSONArray().put(username.trim()))
            .put("excludeBannedUsers", true)
            .toString()
        val data = JSONObject(http("https://users.roblox.com/v1/usernames/users", body))
            .getJSONArray("data")
        if (data.length() == 0) throw RuntimeException("Username tidak ditemukan")
        val u = data.getJSONObject(0)
        val id = u.getLong("id")
        val name = u.getString("name")
        RobloxUser(
            id = id,
            name = name,
            displayName = u.optString("displayName", name),
            colors = fetchColors(id),
            headshotUrl = thumb("avatar-headshot", id, "352x352"),
            bustUrl = thumb("avatar-bust", id, "420x420"),
            fullBodyUrl = thumb("avatar", id, "420x420")
        )
    }

    suspend fun loadBitmap(url: String): Bitmap? = withContext(Dispatchers.IO) {
        if (url.isBlank()) null
        else try {
            URL(url).openStream().use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }

    // Cadangan jika API hanya mengirim ID BrickColor
    private val BRICK = mapOf(
        1 to 0xF2F3F3, 5 to 0xD7C59A, 9 to 0xE8BAC8, 18 to 0xCC8E69, 21 to 0xC4281C,
        23 to 0x0D69AC, 24 to 0xF5CD30, 26 to 0x1B2A35, 28 to 0x287F47, 37 to 0x4B974B,
        38 to 0xA05F35, 101 to 0xDA867A, 102 to 0x6E99CA, 104 to 0x6B327C, 105 to 0xE29B40,
        106 to 0xDA8541, 119 to 0xA4BD47, 125 to 0xEAB892, 135 to 0x74869D, 141 to 0x27462D,
        192 to 0x694028, 194 to 0xA3A2A5, 199 to 0x635F62, 208 to 0xE5E4DF, 217 to 0x7C5C46,
        226 to 0xFDEA8D, 1001 to 0xF8F8F8, 1002 to 0xCDCDCD, 1003 to 0x111111,
        1004 to 0xFF0000, 1005 to 0xFFAF00, 1006 to 0xB480FF, 1007 to 0xA34B4B,
        1008 to 0xC1BE42, 1009 to 0xFFFF00, 1010 to 0x0000FF, 1011 to 0x002060,
        1012 to 0x2154B9, 1013 to 0x04AFEC, 1014 to 0xAA5500, 1015 to 0xAA00AA,
        1016 to 0xFF66CC, 1018 to 0x12EED4, 1019 to 0x00FFFF, 1020 to 0x00FF00,
        1021 to 0x3A7D15, 1022 to 0x7F8E64, 1023 to 0x8C5B9F, 1024 to 0xAFDDFF,
        1025 to 0xFFC9C9, 1026 to 0xB1A7FF, 1027 to 0x9FF3E9, 1028 to 0xCCFFCC,
        1029 to 0xFFFFCC, 1030 to 0xFFCC99, 1031 to 0x6225D1, 1032 to 0xFF00BF
    )

    private fun brick(id: Int): Int = (BRICK[id] ?: 0xA3A2A5) or 0xFF000000.toInt()
}
