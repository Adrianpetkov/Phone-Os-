package com.example.fs

import android.content.Context
import android.graphics.Bitmap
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
