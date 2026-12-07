package com.avatarmix.client

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class SavedSkin(val id: String, val name: String, val time: Long, val slim: Boolean)

class Store(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("avatarmix", Context.MODE_PRIVATE)
    private val dir = File(ctx.filesDir, "skins").apply { mkdirs() }

    var accent: Int
        get() = prefs.getInt("accent", 0)
        set(v) { prefs.edit().putInt("accent", v).apply() }

    private fun file(kind: String, id: String) = File(dir, "${kind}_$id.png")

    fun list(kind: String): List<SavedSkin> {
        val arr = try { JSONArray(prefs.getString(kind, "[]")) } catch (e: Exception) { JSONArray() }
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            SavedSkin(o.getString("id"), o.optString("name", "Skin"), o.optLong("time"), o.optBoolean("slim"))
        }
    }

    private fun write(kind: String, items: List<SavedSkin>) {
        val arr = JSONArray()
        items.forEach {
            arr.put(JSONObject().put("id", it.id).put("name", it.name).put("time", it.time).put("slim", it.slim))
        }
        prefs.edit().putString(kind, arr.toString()).apply()
    }

    fun add(kind: String, name: String, bmp: Bitmap, slim: Boolean, limit: Int = 40): List<SavedSkin> {
        val id = UUID.randomUUID().toString().take(8)
        file(kind, id).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val all = listOf(SavedSkin(id, name.ifBlank { "AvatarMix" }, System.currentTimeMillis(), slim)) + list(kind)
        all.drop(limit).forEach { file(kind, it.id).delete() }
        val keep = all.take(limit)
        write(kind, keep)
        return keep
    }

    fun remove(kind: String, id: String): List<SavedSkin> {
        file(kind, id).delete()
        val items = list(kind).filter { it.id != id }
        write(kind, items)
        return items
    }

    fun clear(kind: String) {
        list(kind).forEach { file(kind, it.id).delete() }
        write(kind, emptyList())
    }

    fun load(kind: String, id: String): Bitmap? = BitmapFactory.decodeFile(file(kind, id).path)

    fun recent(): List<String> {
        val arr = try { JSONArray(prefs.getString("recent", "[]")) } catch (e: Exception) { JSONArray() }
        return (0 until arr.length()).map { arr.getString(it) }
    }

    fun addRecent(name: String) {
        val l = (listOf(name) + recent().filter { !it.equals(name, true) }).take(6)
        prefs.edit().putString("recent", JSONArray(l).toString()).apply()
    }
}
