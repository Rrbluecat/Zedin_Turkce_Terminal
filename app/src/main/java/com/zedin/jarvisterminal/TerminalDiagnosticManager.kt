package com.zedin.jarvisterminal

import android.content.ComponentCallbacks2
import android.content.Context
import android.os.Debug
import android.os.StatFs
import android.util.Log
import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger

/**
 * Zedin Terminal - Gelişmiş Tanılama, Hata Ayıklama ve Bellek Yönetim Motoru
 * Termux ve profesyonel terminal emülatörleri standartlarında optimize edilmiştir.
 */
object TerminalDiagnosticManager : ComponentCallbacks2 {

    private const val TAG = "ZedinTerminal_Diagnostic"
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault())
    
    // Yüksek performanslı ve thread-safe log havuzu
    private val diagnosticsLogBuffer = ConcurrentLinkedQueue<DiagnosticEntry>()
    private const val MAX_LOG_BUFFER_SIZE = 500
    
    // Kuyruk boyutu takibi O(1) hızında çalışması için AtomicInteger yapıldı.
    private val currentLogCount = AtomicInteger(0)

    // Son oluşan paket hatalarını hafızada tutan hızlı erişim haritası
    private val activePackageErrors = java.util.concurrent.ConcurrentHashMap<String, PackageErrorContext>()

    // --- 1. SİSTEM VE DİSK BELLEK YÖNETİMİ ---

    /**
     * Güncel JVM ve Native RAM durumunu analiz eder.
     */
    fun checkMemoryStatus(context: Context): MemoryReport {
        val runtime = Runtime.getRuntime()
        val usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val maxMemory = runtime.maxMemory() / (1024 * 1024)
        val freeMemory = runtime.freeMemory() / (1024 * 1024)
        val nativeAllocated = Debug.getNativeHeapAllocatedSize() / (1024 * 1024)

        val memoryReport = MemoryReport(
            usedHeapMb = usedMemory,
            maxHeapMb = maxMemory,
            freeHeapMb = freeMemory,
            nativeAllocatedMb = nativeAllocated
        )

        // RAM doluluk oranı %85'i aşarsa agresif temizlik tetikle
        if (usedMemory.toDouble() / maxMemory.toDouble() > 0.85) {
            logWarning(
                DiagnosticCategory.MEMORY, 
                "Kritik RAM Eşiği Aşıldı! Otomatik çöp toplayıcı ve önbellek temizliği başlatılıyor. Kullanılan: ${usedMemory}MB / Limit: ${maxMemory}MB"
            )
            forceMemoryCleanup(context)
        }

        return memoryReport
    }

    /**
     * Disk alanını sorgular ve yetersizlik durumunda sistemi uyarır.
     */
    fun isDiskSpaceSufficient(targetDir: File, requiredBytes: Long): DiskSpaceReport {
        return try {
            val stat = StatFs(targetDir.absolutePath)
            val bytesAvailable = stat.availableBlocksLong * stat.blockSizeLong
            val isSufficient = bytesAvailable > requiredBytes
            
            if (!isSufficient) {
                logError(
                    DiagnosticCategory.IO, 
                    "Yetersiz Disk Alanı! Gerekli: ${requiredBytes / (1024 * 1024)}MB, Mevcut: ${bytesAvailable / (1024 * 1024)}MB"
                )
            }
            DiskSpaceReport(isSufficient, bytesAvailable, requiredBytes)
        } catch (e: Exception) {
            logError(DiagnosticCategory.IO, "Disk alanı sorgulanamadı", e)
            DiskSpaceReport(false, 0L, requiredBytes)
        }
    }

    /**
     * Garbage Collector'ı tetikler ve uygulama içi geçici önbellek dosyalarını temizler.
     */
    fun forceMemoryCleanup(context: Context? = null) {
        try {
            System.gc()
            Runtime.getRuntime().gc()
            System.runFinalization()
            
            context?.let {
                clearTemporaryCache(it)
            }
            logInfo(DiagnosticCategory.MEMORY, "Agresif bellek temizliği (GC, Finalization & Cache) başarıyla tamamlandı.")
        } catch (e: Exception) {
            logError(DiagnosticCategory.MEMORY, "Bellek temizliği sırasında hata oluştu", e)
        }
    }

    /**
     * Geçici dizindeki gereksiz çöp ve indirme kalıntılarını siler.
     */
    private fun clearTemporaryCache(context: Context) {
        try {
            val cacheDir = context.cacheDir
            val files = cacheDir.listFiles()
            var freedBytes = 0L
            files?.forEach { file ->
                if (file.isFile) {
                    freedBytes += file.length()
                    file.delete()
                }
            }
            if (freedBytes > 0) {
                logInfo(DiagnosticCategory.MEMORY, "Geçici uygulama önbelleği temizlendi. Serbest kalan alan: ${freedBytes / 1024} KB")
            }
        } catch (e: Exception) {
            logError(DiagnosticCategory.IO, "Önbellek temizliği esnasında girdi/çıktı hatası", e)
        }
    }

    /**
     * Terminal satır geçmişini O(N) karmaşıklığında toplu kırpar.
     */
    fun optimizeSessionMemory(aktifOturum: TerminalOturumu) {
        val mevcutSatirSayisi = aktifOturum.satirlar.size
        if (mevcutSatirSayisi > 1000) {
            val silinecekAdet = mevcutSatirSayisi - 500
            try {
                aktifOturum.satirlar.subList(0, silinecekAdet).clear()
                logInfo(
                    DiagnosticCategory.MEMORY, 
                    "Terminal ekran geçmişi optimize edildi. Satır sayısı $mevcutSatirSayisi değerinden 500 değerine düşürüldü."
                )
            } catch (e: Exception) {
                logError(DiagnosticCategory.MEMORY, "Terminal satır optimizasyonu başarısız oldu", e)
            }
        }
    }

    // --- Android İşletim Sistemi Seviyesinde Bellek Dinleyicisi ---
    override fun onTrimMemory(level: Int) {
        val levelDescription = when (level) {
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL -> "RUNNING_CRITICAL (Sistem aşırı darboğazda, uygulama kapatılabilir!)"
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> "RUNNING_LOW (Düşük bellek uyarısı)"
            ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> "BACKGROUND (Uygulama arka plana geçti, bellek boşaltın)"
            else -> "TRIM_LEVEL_$level"
        }
        
        logWarning(DiagnosticCategory.MEMORY, "Android OS Bellek Uyarısı Aldı: $levelDescription. Temizlik tetikleniyor.")
        forceMemoryCleanup()
    }

    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {}
    
    override fun onLowMemory() {
        logError(DiagnosticCategory.MEMORY, "Android Cihazda Kritik Seviyede Düşük RAM! Acil durum temizliği başlatılıyor.")
        forceMemoryCleanup()
    }

    // --- 2. GELİŞMİŞ PAKET BAZLI HATA AYIKLAMA (DEBUGGING) ---

    fun logPackageError(packageName: String, step: PackageStep, errorCode: String, detail: String, throwable: Throwable? = null) {
        val errorContext = PackageErrorContext(
            packageName = packageName,
            failedStep = step,
            errorCode = errorCode,
            errorMessage = detail,
            timestamp = System.currentTimeMillis()
        )
        activePackageErrors[packageName] = errorContext

        val logMessage = "Paket Hatası -> [$packageName] Aşama: ${step.name} | Hata Kodu: $errorCode | Detay: $detail"
        logError(DiagnosticCategory.PACKAGE, logMessage, throwable)
    }

    fun getPackageErrorContext(packageName: String): PackageErrorContext? {
        return activePackageErrors[packageName]
    }

    fun clearPackageError(packageName: String) {
        activePackageErrors.remove(packageName)
    }

    // --- 3. MERKEZİ LOGLAMA VE ANSI FORMATLAMA MOTORU ---

    fun logInfo(category: DiagnosticCategory, message: String) {
        writeLog("INFO", category, message)
    }

    fun logWarning(category: DiagnosticCategory, message: String) {
        writeLog("WARN", category, message)
    }

    fun logError(category: DiagnosticCategory, message: String, throwable: Throwable? = null) {
        val fullMessage = if (throwable != null) {
            "$message | Hata Tipi: ${throwable.javaClass.simpleName} | Detay: ${throwable.localizedMessage}\nStacktrace:\n${Log.getStackTraceString(throwable)}"
        } else {
            message
        }
        writeLog("ERROR", category, fullMessage)
    }

    fun getDiagnosticLogsAsAnsi(): List<String> {
        return diagnosticsLogBuffer.map { entry ->
            val color = when (entry.level) {
                "INFO" -> "\u001B[32m"   // Yeşil
                "WARN" -> "\u001B[33m"   // Sarı
                "ERROR" -> "\u001B[31m"  // Kırmızı
                else -> "\u001B[37m"     // Beyaz
            }
            val categoryColor = "\u001B[36m" // Cyan
            val reset = "\u001B[0m"
            
            "[$color${entry.level}$reset] [${entry.timestamp}] $categoryColor[${entry.category.name}]$reset: ${entry.message}"
        }
    }

    fun getDiagnosticLogs(): List<String> {
        return diagnosticsLogBuffer.map { "[${it.level}] [${it.timestamp}] [${it.category.name}] -> ${it.message}" }
    }

    fun saveLogsToFile(currentDirectory: File): File? {
        var writer: BufferedWriter? = null
        return try {
            val logFile = File(currentDirectory, "zedin_terminal_debug_log.txt")
            writer = BufferedWriter(FileWriter(logFile))
            
            diagnosticsLogBuffer.forEach { entry ->
                writer.write("[${entry.level}] [${entry.timestamp}] [${entry.category.name}] -> ${entry.message}")
                writer.newLine()
            }
            writer.flush()
            
            logInfo(DiagnosticCategory.IO, "Hata ayıklama logları diske güvenle yazıldı: ${logFile.name}")
            logFile
        } catch (e: Exception) {
            logError(DiagnosticCategory.IO, "Log dosyası kaydedilirken yazma hatası oluştu", e)
            null
        } finally {
            try { writer?.close() } catch (ignored: Exception) {}
        }
    }

    fun clearLogBuffer() {
        diagnosticsLogBuffer.clear()
        currentLogCount.set(0)
        activePackageErrors.clear()
    }

    private fun writeLog(level: String, category: DiagnosticCategory, message: String) {
        val timestamp = dateFormat.format(Date())
        val logcatMsg = "[Kategori: ${category.name}] -> $message"
        
        when (level) {
            "INFO" -> Log.i(TAG, logcatMsg)
            "WARN" -> Log.w(TAG, logcatMsg)
            "ERROR" -> Log.e(TAG, logcatMsg)
        }

        while (currentLogCount.get() >= MAX_LOG_BUFFER_SIZE) {
            if (diagnosticsLogBuffer.poll() != null) {
                currentLogCount.decrementAndGet()
            }
        }

        diagnosticsLogBuffer.add(DiagnosticEntry(level, category, message, timestamp))
        currentLogCount.incrementAndGet()
    }
}

// --- DESTEKLEYİCİ MODEL SINIFLARI ---

enum class DiagnosticCategory {
    MEMORY, PACKAGE, IO, SANDBOX, INTERPRETER, NETWORK
}

enum class PackageStep {
    DOWNLOAD, VERIFY_HASH, UNZIP, SYMLINK, CHMOD, POST_INSTALL
}

data class PackageErrorContext(
    val packageName: String,
    val failedStep: PackageStep,
    val errorCode: String,
    val errorMessage: String,
    val timestamp: Long
)

data class DiagnosticEntry(
    val level: String,
    val category: DiagnosticCategory,
    val message: String,
    val timestamp: String
)

data class MemoryReport(
    val usedHeapMb: Long,
    val maxHeapMb: Long,
    val freeHeapMb: Long,
    val nativeAllocatedMb: Long
)

data class DiskSpaceReport(
    val isSufficient: Boolean,
    val availableBytes: Long,
    val requiredBytes: Long
)
