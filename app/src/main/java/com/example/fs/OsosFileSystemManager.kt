package com.example.fs

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import com.example.model.OsFile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OsosFileSystemManager(private val context: Context) {

    val rootDir: File = File(context.filesDir, "osos_fs/root")

    init {
        seedFileSystemIfNeeded()
        seedDefaultPicturesIfNeeded()
    }

    private fun seedFileSystemIfNeeded() {
        if (!rootDir.exists()) {
            rootDir.mkdirs()

            // System folder
            val sysDir = File(rootDir, "system").apply { mkdirs() }
            File(sysDir, "kernel.conf").writeText(
                """
                OS_NAME=Osos
                VERSION=1.0.4-Phoenix
                BUILD_ID=OS-9942
                DEVELOPER=ososgroup
                KERNEL_TYPE=Native_MicroKernel_v6.1
                ANDROID_RUNTIME_PRESENT=FALSE
                EXECUTION_ENGINE=Pure_Osos_Hardware_Direct
                CPU_TARGET_FREQ=4.20GHz
                """.trimIndent()
            )
            File(sysDir, "drivers_core.sys").writeText(
                "[Osos DirectDisplay Driver v3.1]\n[Osos Camera DSP Direct]\n[OsFS Journal Storage]"
            )

            // Documents folder
            val docDir = File(rootDir, "documents").apply { mkdirs() }
            File(docDir, "мисия_ososgroup.txt").writeText(
                """
                === ОФИЦИАЛНО СЪОБЩЕНИЕ ОТ OSOSGROUP ===

                Тази система е изградена изцяло без реален Android слой!
                Всички модули, процеси и графични подсистеми оперират върху
                наше собствено уникално свръхбързо ядро Osos MicroKernel v6.1.

                Основни предимства:
                • Светкавично време за стартиране (AMOLED черна анимация)
                • Нулева загуба на ресурси (без тромав runtime)
                • Вградена файлова система с директен запис (OsFS)
                • Студио за камера и видео разговори с обработка в реално време
                • Актуализации управлявани директно от ядрото

                By: ososgroup (Всички права запазени)
                """.trimIndent()
            )
            File(docDir, "бърз_старт.txt").writeText(
                """
                Добре дошли в Osos!
                1. Отворете 'Файлове', за да управлявате документи и папки.
                2. Отворете 'Камера' за снимки с живи филтри и редактор.
                3. Отворете 'Видео разговори' за настройки на студио и фон.
                4. Влезте в 'Настройки' -> 'За системата' и 'Актуализации'.
                """.trimIndent()
            )

            // Pictures folder
            File(rootDir, "pictures").apply { mkdirs() }

            // Camera captures folder
            File(rootDir, "camera").apply { mkdirs() }

            // Downloads folder
            val dlDir = File(rootDir, "downloads").apply { mkdirs() }
            File(dlDir, "osos_kernel_patch_1.0.5.bin").writeText(
                "OSOS_SIGNATURE_OK: ososgroup verified microkernel binary block"
            )
        }
    }

    private fun seedDefaultPicturesIfNeeded() {
        try {
            val picDir = File(rootDir, "pictures").apply { mkdirs() }
            val existing = picDir.listFiles()?.filter { it.extension.lowercase() in listOf("jpg", "jpeg", "png", "webp") }
            if (existing.isNullOrEmpty()) {
                // 1. Витоша Залез
                val v1 = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
                Canvas(v1).apply {
                    val bg = Paint().apply {
                        shader = LinearGradient(
                            0f, 0f, 0f, 600f,
                            intArrayOf(Color.rgb(255, 94, 98), Color.rgb(255, 153, 102), Color.rgb(44, 62, 80)),
                            floatArrayOf(0f, 0.5f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    drawRect(0f, 0f, 800f, 600f, bg)
                    val textP = Paint().apply {
                        color = Color.WHITE
                        textSize = 34f
                        isAntiAlias = true
                        setShadowLayer(6f, 2f, 2f, Color.BLACK)
                    }
                    drawText("Витоша • Златен Залез", 50f, 520f, textP)
                    val subP = Paint().apply {
                        color = Color.rgb(226, 232, 240)
                        textSize = 20f
                        isAntiAlias = true
                    }
                    drawText("София, България • Osos Camera Ultra", 50f, 560f, subP)
                }
                saveBitmap("/root/pictures", "Витоша_Залез.jpg", v1)

                // 2. София Нощем
                val v2 = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
                Canvas(v2).apply {
                    val bg = Paint().apply {
                        shader = LinearGradient(
                            0f, 0f, 800f, 600f,
                            intArrayOf(Color.rgb(15, 23, 42), Color.rgb(30, 41, 59), Color.rgb(2, 6, 23)),
                            floatArrayOf(0f, 0.6f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    drawRect(0f, 0f, 800f, 600f, bg)
                    val cyanP = Paint().apply {
                        color = Color.rgb(0, 229, 255)
                        textSize = 34f
                        isAntiAlias = true
                        setShadowLayer(8f, 1f, 1f, Color.rgb(0, 150, 180))
                    }
                    drawText("София Нощем • Градски Светлини", 50f, 520f, cyanP)
                    val subP = Paint().apply {
                        color = Color.rgb(148, 163, 184)
                        textSize = 20f
                        isAntiAlias = true
                    }
                    drawText("България (UTC+2/UTC+3) • By: ososgroup", 50f, 560f, subP)
                }
                saveBitmap("/root/pictures", "София_Нощем.jpg", v2)

                // 3. Osos Cyberpunk Vision
                val v3 = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
                Canvas(v3).apply {
                    val bg = Paint().apply {
                        shader = LinearGradient(
                            0f, 0f, 800f, 0f,
                            intArrayOf(Color.rgb(13, 148, 136), Color.rgb(5, 150, 105), Color.rgb(15, 23, 42)),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    }
                    drawRect(0f, 0f, 800f, 600f, bg)
                    val titleP = Paint().apply {
                        color = Color.WHITE
                        textSize = 36f
                        isAntiAlias = true
                        setShadowLayer(8f, 2f, 2f, Color.BLACK)
                    }
                    drawText("Osos Phoenix Shield • MicroKernel", 50f, 510f, titleP)
                    val subP = Paint().apply {
                        color = Color.rgb(0, 255, 180)
                        textSize = 20f
                        isAntiAlias = true
                    }
                    drawText("Оригинален AMOLED тапет • 100% Native", 50f, 555f, subP)
                }
                saveBitmap("/root/pictures", "Osos_Cyberpunk.jpg", v3)
            }
        } catch (e: Exception) {
            // Seeding failed gracefully
        }
    }

    fun importImageFromUri(uri: Uri): OsFile? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (bitmap != null) {
                val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val name = "PHONE_IMG_$timeStamp.jpg"
                saveBitmap("/root/pictures", name, bitmap)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun resolveVirtualPath(virtualPath: String): File {
        val clean = virtualPath.trim().removePrefix("/").removePrefix("root")
        val target = if (clean.isEmpty()) rootDir else File(rootDir, clean)
        return target
    }

    fun listFiles(virtualPath: String = "/root"): List<OsFile> {
        val target = resolveVirtualPath(virtualPath)
        if (!target.exists() || !target.isDirectory) {
            return emptyList()
        }

        val files = target.listFiles() ?: return emptyList()
        val result = mutableListOf<OsFile>()

        for (file in files) {
            val isDir = file.isDirectory
            val ext = if (isDir) "" else file.extension.lowercase()
            val isImg = ext in listOf("jpg", "jpeg", "png", "webp", "bmp")

            val preview = if (!isDir && ext in listOf("txt", "conf", "sys", "log", "md", "json")) {
                try {
                    file.readText().take(120)
                } catch (e: Exception) {
                    ""
                }
            } else ""

            val vPath = file.absolutePath.replace(rootDir.parentFile?.absolutePath ?: "", "")

            result.add(
                OsFile(
                    name = file.name,
                    path = vPath,
                    isDirectory = isDir,
                    sizeBytes = if (isDir) 0 else file.length(),
                    lastModified = file.lastModified(),
                    isImage = isImg,
                    extension = ext,
                    contentPreview = preview
                )
            )
        }

        // Folders first, then alphabetically
        return result.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
    }

    fun readFileText(virtualPath: String): String {
        return try {
            val file = resolveVirtualPath(virtualPath)
            if (file.exists() && file.isFile) {
                file.readText()
            } else {
                "Грешка: Файлът не съществува или е директория."
            }
        } catch (e: Exception) {
            "Грешка при четене: ${e.localizedMessage}"
        }
    }

    fun saveFileText(virtualPath: String, content: String): Boolean {
        return try {
            val file = resolveVirtualPath(virtualPath)
            file.parentFile?.mkdirs()
            file.writeText(content)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun createNewFile(parentVirtualPath: String, fileName: String, content: String = ""): Boolean {
        return try {
            val parent = resolveVirtualPath(parentVirtualPath)
            val newFile = File(parent, fileName)
            if (!newFile.exists()) {
                newFile.writeText(content)
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun createNewFolder(parentVirtualPath: String, folderName: String): Boolean {
        return try {
            val parent = resolveVirtualPath(parentVirtualPath)
            val newDir = File(parent, folderName)
            if (!newDir.exists()) {
                newDir.mkdirs()
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun deleteItem(virtualPath: String): Boolean {
        return try {
            val file = resolveVirtualPath(virtualPath)
            if (file.exists()) {
                file.deleteRecursively()
            } else false
        } catch (e: Exception) {
            false
        }
    }

    fun saveBitmap(folderVirtualPath: String, fileName: String, bitmap: Bitmap): OsFile? {
        return try {
            val parent = resolveVirtualPath(folderVirtualPath).apply { mkdirs() }
            val file = File(parent, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                out.flush()
            }
            val vPath = file.absolutePath.replace(rootDir.parentFile?.absolutePath ?: "", "")
            OsFile(
                name = file.name,
                path = vPath,
                isDirectory = false,
                sizeBytes = file.length(),
                lastModified = file.lastModified(),
                isImage = true,
                extension = "jpg"
            )
        } catch (e: Exception) {
            null
        }
    }

    fun getPhysicalFile(virtualPath: String): File {
        return resolveVirtualPath(virtualPath)
    }

    fun getUsedStorageBytes(): Long {
        return calculateDirSize(rootDir)
    }

    private fun calculateDirSize(dir: File): Long {
        var size = 0L
        val files = dir.listFiles() ?: return 0L
        for (f in files) {
            size += if (f.isDirectory) calculateDirSize(f) else f.length()
        }
        return size
    }
}
