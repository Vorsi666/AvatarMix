package com.avatarmix.client

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object McpackBuilder {

    private const val MC_PACKAGE = "com.mojang.minecraftpe"

    fun build(ctx: Context, skin: Bitmap, displayName: String, slim: Boolean): File {
        val title = displayName.ifBlank { "AvatarMix" }.trim()
        val safe = title.filter { it.isLetterOrDigit() }.ifEmpty { "Skin" }.take(24)
        val serialize = "AvatarMix_$safe"

        val manifest = JSONObject()
            .put("format_version", 1)
            .put(
                "header", JSONObject()
                    .put("name", title)
                    .put("uuid", UUID.randomUUID().toString())
                    .put("version", JSONArray(listOf(1, 0, 0)))
            )
            .put(
                "modules", JSONArray().put(
                    JSONObject()
                        .put("type", "skin_pack")
                        .put("uuid", UUID.randomUUID().toString())
                        .put("version", JSONArray(listOf(1, 0, 0)))
                )
            )

        val skins = JSONObject()
            .put(
                "skins", JSONArray().put(
                    JSONObject()
                        .put("localization_name", safe)
                        .put("geometry", if (slim) "geometry.humanoid.customSlim" else "geometry.humanoid.custom")
                        .put("texture", "skin.png")
                        .put("type", "free")
                )
            )
            .put("serialize_name", serialize)
            .put("localization_name", serialize)

        val lang = "skinpack.$serialize=$title\nskin.$serialize.$safe=$title\n"
        val png = ByteArrayOutputStream().also { skin.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()

        val dir = File(ctx.cacheDir, "mcpack").apply { mkdirs() }
        val file = File(dir, "$serialize.mcpack")
        ZipOutputStream(file.outputStream()).use { z ->
            fun add(name: String, data: ByteArray) {
                z.putNextEntry(ZipEntry(name))
                z.write(data)
                z.closeEntry()
            }
            add("manifest.json", manifest.toString(2).toByteArray())
            add("skins.json", skins.toString(2).toByteArray())
            add("skin.png", png)
            add("texts/languages.json", "[\"en_US\"]".toByteArray())
            add("texts/en_US.lang", lang.toByteArray())
        }
        return file
    }

    private fun uriFor(ctx: Context, file: File) =
        FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)

    fun openInMinecraft(ctx: Context, file: File): Boolean {
        val uri = uriFor(ctx, file)
        ctx.grantUriPermission(MC_PACKAGE, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val i = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/octet-stream")
            setPackage(MC_PACKAGE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            ctx.startActivity(i)
            true
        } catch (e: ActivityNotFoundException) {
            false
        }
    }

    fun share(ctx: Context, file: File) {
        val i = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uriFor(ctx, file))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(i, "Bagikan .mcpack").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
