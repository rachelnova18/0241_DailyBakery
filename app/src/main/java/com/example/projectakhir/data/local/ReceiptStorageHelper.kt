package com.example.projectakhir.data.local

import android.content.Context
import com.example.projectakhir.data.model.OrderResponse
import java.io.File
import java.io.IOException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class SavedReceiptItem(
    val fileName: String,
    val file: File,
    val lastModified: Long,
    val sizeBytes: Long = 0L
)

object ReceiptStorageHelper {
    private const val RECEIPT_DIR = "receipts"
    private const val MAX_INVOICE_FILE_CHARS = 60
    private const val MAX_RECEIPT_FILE_BYTES = 1L * 1024L * 1024L // Batas aman 1 MB untuk file .txt

    private val JAKARTA_TZ: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")
    private val ID_LOCALE: Locale = Locale("id", "ID")
    private val ISO_DATE_REGEX = Regex("""^(\d{4})-(\d{2})-(\d{2})""")
    private val UNSAFE_FILE_CHARS = Regex("[^A-Za-z0-9_-]")
    private val MULTI_UNDERSCORES = Regex("_+")

    private fun getReceiptsDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, RECEIPT_DIR)
        if (dir.exists() && !dir.isDirectory) {
            throw IOException("Lokasi folder struk tidak valid.")
        }
        if (!dir.exists() && !dir.mkdirs()) {
            throw IOException("Gagal menyiapkan folder struk lokal.")
        }
        return dir
    }

    private fun isInsideReceiptsDir(dir: File, target: File): Boolean {
        return try {
            val dirPrefix = dir.canonicalPath + File.separator
            target.canonicalPath.startsWith(dirPrefix)
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun resolveReceiptFileName(order: OrderResponse): String {
        val sanitized = order.kodeInvoice.trim()
            .replace(UNSAFE_FILE_CHARS, "_")
            .replace(MULTI_UNDERSCORES, "_")
            .trim('_')
            .take(MAX_INVOICE_FILE_CHARS)
        val fallback = if (order.idOrder > 0) {
            "ORDER_${order.idOrder}"
        } else {
            "ORDER_${System.currentTimeMillis()}"
        }
        return "Struk_${sanitized.ifEmpty { fallback }}.txt"
    }

    private fun formatRupiah(amount: Double): String {
        val numberFormat = NumberFormat.getNumberInstance(ID_LOCALE).apply {
            maximumFractionDigits = 0
        }
        return "Rp ${numberFormat.format(amount)}"
    }

    private fun parseUtcIso(raw: String): Date? {
        if (!raw.endsWith("Z", ignoreCase = true)) return null
        val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = parser.parse(raw)
                if (parsed != null) return parsed
            } catch (_: Exception) {
                // lanjut ke pola berikutnya
            }
        }
        return null
    }

    private fun formatPickupDate(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return "-"
        parseUtcIso(trimmed)?.let { date ->
            val out = SimpleDateFormat("dd/MM/yyyy", ID_LOCALE).apply {
                timeZone = JAKARTA_TZ
            }
            return out.format(date)
        }
        val match = ISO_DATE_REGEX.find(trimmed) ?: return trimmed.take(10)
        val (year, month, day) = match.destructured
        return "$day/$month/$year"
    }

    private fun formatStatusLabel(raw: String): String {
        return raw.trim().ifBlank { "-" }.replace("_", " ")
    }

    // REQ-37 & REQ-38: Generate dan simpan file struk .txt lokal secara aman/atomik
    fun saveOrderReceipt(
        context: Context,
        order: OrderResponse,
        buyerName: String
    ): Result<File> {
        var tempFile: File? = null
        var committed = false
        return try {
            val dir = getReceiptsDir(context)
            val fileName = resolveReceiptFileName(order)
            val targetFile = File(dir, fileName)
            if (!isInsideReceiptsDir(dir, targetFile)) {
                return Result.failure(Exception("Lokasi penyimpanan struk tidak valid."))
            }

            val savedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", ID_LOCALE).apply {
                timeZone = JAKARTA_TZ
            }.format(Date())
            val invoiceDisplay = order.kodeInvoice.trim().ifBlank { "Order #${order.idOrder}" }
            val buyerDisplay = buyerName.trim().ifBlank { "Pembeli" }
            val batchDisplay = order.namaBatch?.trim()?.ifBlank { null } ?: "-"

            val content = buildString {
                appendLine("==================================")
                appendLine("     DAILYBAKERY - STRUK ORDER    ")
                appendLine("==================================")
                appendLine("Kode Invoice : $invoiceDisplay")
                appendLine("Nama Pembeli : $buyerDisplay")
                appendLine("Batch PO     : $batchDisplay")
                appendLine("Tgl Ambil    : ${formatPickupDate(order.tanggalPengambilan)}")
                appendLine("Disimpan     : $savedAt WIB")
                appendLine("Status Order : ${formatStatusLabel(order.statusPesanan)}")
                appendLine("Status Bayar : ${formatStatusLabel(order.statusPembayaran)}")
                appendLine("----------------------------------")
                appendLine("Daftar Pesanan:")
                if (order.items.isEmpty()) {
                    appendLine("- (Rincian item tidak tersedia)")
                } else {
                    order.items.forEach { item ->
                        val name = item.namaProduk?.trim()?.ifBlank { null }
                            ?: "Produk #${item.idProduct}"
                        val unitInfo = if (item.hargaSatuan > 0) {
                            " (@${formatRupiah(item.hargaSatuan)})"
                        } else {
                            ""
                        }
                        appendLine("- $name x${item.jumlah}$unitInfo")
                        appendLine("  Subtotal: ${formatRupiah(item.subtotal)}")
                    }
                }
                val cleanNote = order.catatan?.trim().orEmpty()
                if (cleanNote.isNotEmpty()) {
                    appendLine("----------------------------------")
                    appendLine("Catatan      : $cleanNote")
                }
                appendLine("----------------------------------")
                appendLine("TOTAL BAYAR  : ${formatRupiah(order.totalHarga)}")
                appendLine("==================================")
                appendLine("Terima kasih sudah memesan di")
                appendLine("DailyBakery!")
            }

            val tmp = File(dir, ".${fileName}.tmp")
            tempFile = tmp
            tmp.writeText(content, Charsets.UTF_8)

            if (!tmp.renameTo(targetFile)) {
                if (targetFile.exists() && !targetFile.delete()) {
                    throw IOException("Tidak dapat memperbarui file struk lama.")
                }
                if (!tmp.renameTo(targetFile)) {
                    tmp.copyTo(targetFile, overwrite = true)
                    tmp.delete()
                }
            }
            committed = true
            Result.success(targetFile)
        } catch (_: SecurityException) {
            Result.failure(Exception("Tidak memiliki izin menulis file struk."))
        } catch (_: IOException) {
            Result.failure(Exception("Gagal menyimpan struk ke penyimpanan perangkat."))
        } catch (_: Exception) {
            Result.failure(Exception("Gagal membuat file struk pesanan."))
        } finally {
            if (!committed) {
                runCatching {
                    if (tempFile?.exists() == true) {
                        tempFile?.delete()
                    }
                }
            }
        }
    }

    // REQ-39: Ambil daftar seluruh struk tersimpan secara offline
    fun getSavedReceipts(context: Context): List<SavedReceiptItem> {
        val dir = getReceiptsDir(context)
        return try {
            dir.listFiles()
                ?.filter {
                    it.isFile &&
                            it.extension.equals("txt", ignoreCase = true) &&
                            !it.name.startsWith(".") &&
                            isInsideReceiptsDir(dir, it)
                }
                ?.sortedByDescending { it.lastModified() }
                ?.map { file ->
                    SavedReceiptItem(
                        fileName = file.name,
                        file = file,
                        lastModified = file.lastModified(),
                        sizeBytes = file.length()
                    )
                }
                ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    // REQ-40: Baca isi file struk tersimpan secara offline (tervalidasi dalam folder receipts)
    fun readReceiptContent(context: Context, file: File): Result<String> {
        return try {
            val dir = getReceiptsDir(context)
            readReceiptInternal(file = file, allowedDir = dir)
        } catch (_: SecurityException) {
            Result.failure(Exception("Tidak memiliki izin membaca file struk."))
        } catch (_: IOException) {
            Result.failure(Exception("Gagal mengakses folder struk lokal."))
        }
    }

    fun readReceiptContent(file: File): Result<String> {
        return readReceiptInternal(file = file, allowedDir = null)
    }

    private fun readReceiptInternal(file: File, allowedDir: File?): Result<String> {
        return try {
            if (allowedDir != null && !isInsideReceiptsDir(allowedDir, file)) {
                return Result.failure(Exception("Lokasi file struk tidak valid."))
            }
            if (!file.exists() || !file.isFile) {
                return Result.failure(Exception("File struk tidak ditemukan."))
            }
            if (!file.extension.equals("txt", ignoreCase = true)) {
                return Result.failure(Exception("Format file struk tidak valid."))
            }
            if (!file.canRead()) {
                return Result.failure(Exception("File struk tidak dapat dibaca."))
            }
            if (file.length() > MAX_RECEIPT_FILE_BYTES) {
                return Result.failure(Exception("Ukuran file struk melebihi batas aman."))
            }
            Result.success(file.readText(Charsets.UTF_8))
        } catch (_: SecurityException) {
            Result.failure(Exception("Tidak memiliki izin membaca file struk."))
        } catch (_: IOException) {
            Result.failure(Exception("Gagal membuka file struk."))
        } catch (_: Exception) {
            Result.failure(Exception("Gagal membuka file struk."))
        }
    }

    fun deleteReceipt(context: Context, file: File): Boolean {
        return try {
            val dir = getReceiptsDir(context)
            if (!isInsideReceiptsDir(dir, file)) return false
            file.isFile &&
                    file.extension.equals("txt", ignoreCase = true) &&
                    file.delete()
        } catch (_: Exception) {
            false
        }
    }

    fun deleteReceipt(file: File): Boolean {
        return try {
            file.exists() &&
                    file.isFile &&
                    file.extension.equals("txt", ignoreCase = true) &&
                    file.delete()
        } catch (_: Exception) {
            false
        }
    }
}