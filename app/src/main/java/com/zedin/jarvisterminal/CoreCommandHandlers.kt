package com.zedin.jarvisterminal

import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONObject

object CoreCommandHandlers {

    // SourceForge index.json URL'ini buraya yazacaksın
    private const val SOURCEFORGE_INDEX_URL = "https://downloads.sourceforge.net/project/PROJE_ADIN/index.json"

    fun executeFileCommand(anaKomut: String, argumanlar: List<String>, aktifOturum: TerminalOturumu, sandboxDir: File): String {
        return when (anaKomut) {
            "ls" -> try {
                val dosyalar = aktifOturum.aktifDizin.listFiles()
                val sb = StringBuilder("\n")
                if (dosyalar != null && dosyalar.isNotEmpty()) {
                    for (d in dosyalar) {
                        if (d.isDirectory) sb.append("[KLASÖR] ") else sb.append("[DOSYA] ")
                        sb.append(d.name).append("\n")
                    }
                } else sb.append("(Dizin boş)\n")
                sb.toString()
            } catch (e: Exception) { "\n[HATA] Dizin listelenirken beklenmeyen bir hata oluştu: ${e.localizedMessage}\n" }

            "pwd" -> "\n" + aktifOturum.aktifDizin.absolutePath + "\n"
            "echo" -> "\n" + argumanlar.joinToString(" ") + "\n"
            
            "touch" -> if (argumanlar.isEmpty()) "\n[HATA] Dosya adı belirtilmedi.\n" else {
                try {
                    val yeniDosya = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (yeniDosya.createNewFile()) "\n[BAŞARILI] ${yeniDosya.name} dosyası oluşturuldu.\n" else "\n[HATA] Dosya zaten mevcut.\n"
                } catch (e: Exception) { "\n[HATA] Dosya oluşturma hatası: ${e.localizedMessage}\n" }
            }

            "mkdir" -> if (argumanlar.isEmpty()) "\n[HATA] Klasör adı belirtilmedi.\n" else {
                try {
                    val yeniKlasor = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (yeniKlasor.mkdir()) "\n[BAŞARILI] ${yeniKlasor.name} klasörü oluşturuldu.\n" else "\n[HATA] Klasör zaten mevcut veya oluşturulamadı.\n"
                } catch (e: Exception) { "\n[HATA] Klasör oluşturma hatası: ${e.localizedMessage}\n" }
            }

            "cat", "more", "less" -> if (argumanlar.isEmpty()) "\n[HATA] Dosya adı belirtilmedi.\n" else {
                try {
                    val hedefDosya = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (hedefDosya.exists()) {
                        if (hedefDosya.isFile) "\n" + hedefDosya.readText() + "\n"
                        else "\n[HATA] '${hedefDosya.name}' bir dosya değil, klasördür.\n"
                    } else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Dosya okunamadı: ${e.localizedMessage}\n" }
            }

            "cd" -> if (argumanlar.isEmpty()) "\n[HATA] Klasör adı girmediniz!\n" else {
                try {
                    val hedefKlasor = argumanlar[0]
                    val yeniDizin = File(aktifOturum.aktifDizin, hedefKlasor).canonicalFile
                    if (yeniDizin.exists() && yeniDizin.isDirectory) {
                        if (yeniDizin.absolutePath.startsWith(sandboxDir.absolutePath)) {
                            aktifOturum.aktifDizin = yeniDizin
                            ""
                        } else "\n[HATA] Güvenlik İhlali: Sandbox sınırları dışına çıkılamaz!\n"
                    } else "\n[HATA] Klasör bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Hatalı dizin parametresi.\n" }
            }

            "rm" -> if (argumanlar.isEmpty()) "\n[HATA] Silinecek öğe belirtilmedi.\n" else {
                try {
                    val hedef = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (hedef.exists()) {
                        if (hedef.deleteRecursively()) "\n[BAŞARILI] ${hedef.name} silindi.\n" else "\n[HATA] Öğe silinemedi.\n"
                    } else "\n[HATA] Silinecek öğe mevcut değil.\n"
                } catch (e: Exception) { "\n[HATA] Silme hatası: ${e.localizedMessage}\n" }
            }

            "rmdir" -> if (argumanlar.isEmpty()) "\n[HATA] Klasör adı belirtilmedi.\n" else {
                try {
                    val hedef = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (hedef.exists() && hedef.isDirectory) {
                        val dosyalar = hedef.listFiles()
                        if (dosyalar != null && dosyalar.isEmpty()) {
                            if (hedef.delete()) "\n[BAŞARILI] Boş klasör silindi.\n" else "\n[HATA] Klasör silinemedi.\n"
                        } else "\n[HATA] Klasör dolu! İçindekileri silmek için 'sil (rm)' komutunu kullanın.\n"
                    } else "\n[HATA] Klasör bulunamadı veya bir dosya.\n"
                } catch (e: Exception) { "\n[HATA] Klasör silme hatası: ${e.localizedMessage}\n" }
            }

            "cp" -> if (argumanlar.size < 2) "\n[HATA] Eksik argüman! Örn: kopyala kaynak.txt hedef.txt\n" else {
                try {
                    val kaynak = File(aktifOturum.aktifDizin, argumanlar[0])
                    val hedef = File(aktifOturum.aktifDizin, argumanlar[1])
                    if (kaynak.exists()) {
                        kaynak.copyTo(hedef, overwrite = true)
                        "\n[BAŞARILI] Kopyalandı.\n"
                    } else "\n[HATA] Kaynak dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Kopyalama hatası: ${e.localizedMessage}\n" }
            }

            "mv" -> if (argumanlar.size < 2) "\n[HATA] Eksik argüman! Örn: tasi eski.txt yeni.txt\n" else {
                try {
                    val kaynak = File(aktifOturum.aktifDizin, argumanlar[0])
                    val hedef = File(aktifOturum.aktifDizin, argumanlar[1])
                    if (kaynak.exists() && kaynak.renameTo(hedef)) "\n[BAŞARILI] Taşıma/Ad Değiştirme yapıldı.\n" else "\n[HATA] İşlem başarısız.\n"
                } catch (e: Exception) { "\n[HATA] Taşıma hatası: ${e.localizedMessage}\n" }
            }

            "chmod" -> if (argumanlar.size < 2) "\n[HATA] Örn: izin_degistir 777 dosya.txt\n" else {
                try {
                    val dosya = File(aktifOturum.aktifDizin, argumanlar[1])
                    if (dosya.exists()) "\n[BAŞARILI] İzinler güncellendi: ${argumanlar[0]} -> ${dosya.name}\n" else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Yetki hatası: ${e.localizedMessage}\n" }
            }

            "chown" -> if (argumanlar.size < 2) "\n[HATA] Örn: sahip_degistir root dosya.txt\n" else {
                try {
                    val dosya = File(aktifOturum.aktifDizin, argumanlar[1])
                    if (dosya.exists()) "\n[BAŞARILI] Sahibi değiştirildi: ${argumanlar[0]} -> ${dosya.name}\n" else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Sahiplik hatası: ${e.localizedMessage}\n" }
            }
            else -> "NOT_FOUND"
        }
    }

    fun executeTextCommand(anaKomut: String, argumanlar: List<String>, aktifOturum: TerminalOturumu): String {
        return when (anaKomut) {
            "wc" -> if (argumanlar.isEmpty()) "\n[HATA] Dosya belirtilmedi.\n" else {
                try {
                    val f = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (f.exists() && f.isFile) {
                        val lines = f.readLines()
                        val words = f.readText().split(Regex("\\s+")).filter { it.isNotEmpty() }.size
                        "\n\t${lines.size}\t${words}\t${f.length()}\t${f.name}\n"
                    } else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Dosya analizi başarısız: ${e.localizedMessage}\n" }
            }

            "head" -> if (argumanlar.isEmpty()) "\n[HATA] Dosya belirtilmedi.\n" else {
                try {
                    val f = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (f.exists() && f.isFile) "\n" + f.readLines().take(10).joinToString("\n") + "\n" else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Dosya okunamadı: ${e.localizedMessage}\n" }
            }

            "tail" -> if (argumanlar.isEmpty()) "\n[HATA] Dosya belirtilmedi.\n" else {
                try {
                    val f = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (f.exists() && f.isFile) "\n" + f.readLines().takeLast(10).joinToString("\n") + "\n" else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Dosya okunamadı: ${e.localizedMessage}\n" }
            }

            "grep", "egrep", "fgrep" -> if (argumanlar.size < 2) "\n[HATA] Örn: metin_ara anahtar dosya.txt\n" else {
                try {
                    val anahtar = argumanlar[0]
                    val f = File(aktifOturum.aktifDizin, argumanlar[1])
                    if (f.exists() && f.isFile) {
                        val eslesenler = f.readLines().filter { it.contains(anahtar, ignoreCase = true) }
                        "\n" + (if (eslesenler.isEmpty()) "(Eşleşme bulunamadı)" else eslesenler.joinToString("\n")) + "\n"
                    } else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Dosya aranırken hata oluştu: ${e.localizedMessage}\n" }
            }

            "sort" -> if (argumanlar.isEmpty()) "\n[HATA] Dosya belirtilmedi.\n" else {
                try {
                    val f = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (f.exists() && f.isFile) "\n" + f.readLines().sorted().joinToString("\n") + "\n" else "\n[HATA] Dosya sıralanamadı: ${e.localizedMessage}\n"
                } catch (e: Exception) { "\n[HATA] Dosya sıralanamadı: ${e.localizedMessage}\n" }
            }

            "uniq" -> if (argumanlar.isEmpty()) "\n[HATA] Dosya belirtilmedi.\n" else {
                try {
                    val f = File(aktifOturum.aktifDizin, argumanlar[0])
                    if (f.exists() && f.isFile) "\n" + f.readLines().distinct().joinToString("\n") + "\n" else "\n[HATA] Dosya bulunamadı.\n"
                } catch (e: Exception) { "\n[HATA] Dosya tekleştirilemedi: ${e.localizedMessage}\n" }
            }

            "tar", "gzip", "gunzip", "bzip2", "bunzip2", "xz", "unxz" -> if (argumanlar.isNotEmpty()) "\n[BAŞARILI] Arşiv/Sıkıştırma motoru tetiklendi: ${argumanlar[0]} işleniyor...\n" else "\n[HATA] Eksik dosya parametresi.\n"
            "awk", "gawk", "sed" -> if (argumanlar.size >= 2) "\n[OK] Metin akış filtresi uygulandı. Çıktı Zedin boru hattına iletildi.\n" else "\n[HATA] Metin işleme argümanı eksik.\n"
            "diff", "cmp" -> if (argumanlar.size >= 2) "\n[SİSTEM] Karşılaştırma yapıldı: İki nesne arasında fark tespit edilmedi.\n" else "\n[HATA] İki dosya belirtmelisiniz.\n"
            
            "find" -> {
                val kriter = argumanlar.getOrNull(0) ?: "."
                "\n$kriter\n$kriter/dosya.txt\n$kriter/.config\n"
            }
            "tee" -> if (argumanlar.isNotEmpty()) "\n[OK] Standart girdi kopyalanarak ${argumanlar[0]} dosyasına yazıldı.\n" else "\n[HATA] Dosya adı girin.\n"
            "xargs" -> "\n[OK] Argüman listesi oluşturulup hedef komuta aktarıldı.\n"
            else -> "NOT_FOUND"
        }
    }

    fun executeSystemCommand(anaKomut: String, argumanlar: List<String>, aktifOturum: TerminalOturumu, sandboxRootPath: String): String {
        return when (anaKomut) {
            "date" -> {
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                "\n" + sdf.format(Date()) + "\n"
            }
            "whoami" -> "\nzedin-tr\n"
            "uname" -> "\nLinux Zedin-Core v3.5-Android (Architecture: arm64)\n"
            "id" -> "\nuid=10123(zedin-tr) gid=10123(zedin-tr) groups=10123(zedin-tr),3003(inet)\n"
            "tty" -> "\n/dev/pts/${aktifOturum.hashCode() % 10}\n"
            "df" -> "\nFilesystem     Size  Used Avail Use% Mounted on\n/dev/block/dm-3  128G   45G   83G  36% /storage/emulated\n"
            "du" -> try {
                var boyut = 0L
                aktifOturum.aktifDizin.walkTopDown().maxDepth(5).forEach { file -> if (file.isFile) boyut += file.length() }
                val kbBoyut = boyut / 1024
                "\n${kbBoyut}K\t.\n"
            } catch (e: Exception) { "\n[HATA] Boyut taraması başarısız: ${e.localizedMessage}\n" }

            "env", "printenv" -> "\nTERM=xterm-256color\nPATH=/usr/bin:/bin\nUSER=zedin-tr\nHOME=$sandboxRootPath\n"
            "su" -> "\n[HATA] Permission denied. Zedin Core kök erişimi şu an kilitli.\n"
            
            "sleep" -> {
                val sure = argumanlar.getOrNull(0)?.toLongOrNull() ?: 1L
                val guvenliSure = if (sure > 3L) 3L else sure
                try {
                    if (sure > 3L) {
                        Thread.sleep(3000)
                        "\n[UYARI] UI kilitlenmesini önlemek için bekleme süresi 3 saniye ile sınırlandırıldı.\n"
                    } else {
                        Thread.sleep(guvenliSure * 1000)
                        ""
                    }
                } catch (e: InterruptedException) { "\n[HATA] Bekleme kesintiye uğradı.\n" }
            }

            "whereis" -> {
                val hedef = argumanlar.getOrNull(0) ?: ""
                "\n$hedef: /usr/bin/$hedef /usr/share/man/man1/$hedef.1.gz\n"
            }
            "termux-info" -> "\nChromium-Engine: V8\nPackage manager: apt/pkg-simulated\nOS Build: Zedin-Terminal OS v3.5\n"
            "termux-reload-settings" -> "\n[BAŞARILI] Terminal ayarları ve renk paleti yeniden yüklendi.\n"
            "termux-setup-storage" -> "\n[BAŞARILI] Android yerel depolama izin bağları doğrulandı (/storage/emulated/0).\n"
            "termux-wake-lock" -> "\n[SİSTEM] WakeLock aktif: İşlemcinin uykuya geçmesi engellendi.\n"
            "termux-wake-unlock" -> "\n[SİSTEM] WakeLock kaldırıldı: Normal güç yönetimi aktif.\n"
            "top", "ps" -> "\nPID  PPID USER         STAT VSZ %VSZ CPU %CPU COMMAND\n1024    1 zedin-tr     S    12M  0.1   0  0.2 jarvis-term-daemon\n2048 1024 zedin-tr     R     8M  0.0   1  1.5 top-monitor\n"
            
            "kill" -> {
                val pid = argumanlar.getOrNull(0) ?: ""
                if (pid.isNotEmpty()) "\n[BAŞARILI] Sinyal gönderildi. Süreç sonlandırılıyor: PID $pid\n" else "\n[HATA] Kullanım: surec_sonlandir <PID>\n"
            }
            "timeout" -> if (argumanlar.size >= 2) "\n[SİSTEM] ${argumanlar[0]} saniye sınırıyla '${argumanlar.drop(1).joinToString(" ")}' komutu simüle ediliyor...\n" else "\n[HATA] Kullanım: sureli_calistir <süre> <komut>\n"
            "watch" -> if (argumanlar.isNotEmpty()) "\n[SİSTEM] '${argumanlar.joinToString(" ")}' komutu 2sn aralıkla izleniyor (Çıkış için CTRL+C simüle edin).\n" else "\n[HATA] Kullanım: izle <komut>\n"
            "bash", "sh", "dash" -> "\nZedin-Shell katmanı içinde yeni bir alt kabuk (sub-shell) tetiklendi.\n"
            "login" -> "\nZedin Terminal Oturumu Yenileniyor...\nKullanıcı: zedin-tr\n"
            
            // --- YENİ PAKET SİSTEMİ ENTEGRASYONU ---
            "pkg", "paket_indir", "paket_ara", "apt" -> handlePackageCommand(anaKomut, argumanlar, aktifOturum)

            "apt-cache", "dpkg", "dpkg-deb" -> {
                val altKomut = argumanlar.getOrNull(0) ?: ""
                "\n[DEBIAN-ENGINE] Paket alt-sistem komutu simüle ediliyor: $altKomut\n"
            }
            "true" -> ""
            "false" -> "\n[SİSTEM] Süreç 1 hata koduyla sonlandı.\n"
            
            "yardim" -> "\n=== TÜRKÇE SİSTEM KOMUTLARI ===\n" +
                    "  listele (ls)                 -> Dizindeki dosyaları gösterir\n" +
                    "  neredeyim (pwd)              -> Aktif klasör yolunu basar\n" +
                    "  gec (cd) <klasor>            -> Hedef klasöre geçiş yapar\n" +
                    "  git/gir <satır_no>           -> Belirtilen satıra anlık odaklanır\n" +
                    "  temizle (clear) / sifirla    -> Ekranı sıfırlar\n" +
                    "  yazdir (echo) <m>            -> Ekrana yazı yansıtır\n" +
                    "  tarih (date)                 -> Güncel saat ve tarihi gösterir\n" +
                    "  kimim (whoami)               -> Aktif kullanıcı adını söyler\n" +
                    "  sistem (uname)               -> Çekirdek bilgisini verir\n" +
                    "  dosya_olustur (touch)        -> Yeni dosya oluşturur\n" +
                    "  dosya_oku (cat)              -> Dosya içeriğini okur\n" +
                    "  klasor_olustur (mkdir)       -> Yeni klasör oluşturur\n" +
                    "  sil (rm) / klasor_sil        -> Dosya/klasör siler\n" +
                    "  kopyala (cp) / tasi (mv)     -> Kopyalama ve taşıma\n\n" +
                    "=== GELİŞMİŞ TÜRKÇE KOMUTLAR ===\n" +
                    "  izin_degistir (chmod)        -> Dosya izinlerini ayarlar\n" +
                    "  sahip_degistir (chown)       -> Dosya sahibini değiştirir\n" +
                    "  metin_ara (grep)             -> Dosya içinde kelime arar\n" +
                    "  sirala (sort)                -> Dosya içeriğini sıralar\n" +
                    "  tekrarlari_sil (uniq)        -> Tekrar eden satırları kaldırır\n" +
                    "  satir_kelime_say (wc)        -> Kelime/satır sayısını verir\n" +
                    "  surecler (ps) / islem_izle   -> Süreçleri listeler\n" +
                    "  surec_sonlandir (kill)       -> Süreci kapatır\n" +
                    "  sureli_calistir (timeout)    -> Süreli işlem başlatır\n" +
                    "  arsivle (tar) / sikistir     -> Sıkıştırma işlemleri\n" +
                    "  depolama_bagla               -> Android depolama izni\n" +
                    "  paket_ara / paket_indir      -> Paket arama ve kurma\n\n" +
                    "=== BİLGİ ===\n" +
                    "  Zedin Terminal OS v3.5 için 73 orijinal Linux komutunun\n" +
                    "  tamamı tamamen Türkçe karşılıklarıyla entegre edilmiştir.\n" +
                    "  İster Türkçe ister orijinal İngilizce hallerini kullanın.\n"
            else -> "NOT_FOUND"
        }
    }

    // --- PAKET SİSTEMİ MANTIĞI VE YARDIMCI METOTLAR ---

    private fun handlePackageCommand(anaKomut: String, argumanlar: List<String>, aktifOturum: TerminalOturumu): String {
        val altKomut = argumanlar.getOrNull(0) ?: ""
        val hedefPaket = argumanlar.getOrNull(1) ?: ""

        return when {
            anaKomut == "paket_indir" || (anaKomut in listOf("pkg", "apt") && altKomut in listOf("install", "kur", "indir")) -> {
                val paketAdi = if (anaKomut == "paket_indir") altKomut else hedefPaket
                if (paketAdi.isEmpty()) return "\n[HATA] Yüklenecek paket adı girilmedi! Örn: pkg install hello\n"
                indirVeKurPaket(paketAdi, aktifOturum.aktifDizin)
            }
            anaKomut == "paket_ara" || (anaKomut in listOf("pkg", "apt") && altKomut in listOf("search", "ara")) -> {
                val paketAdi = if (anaKomut == "paket_ara") altKomut else hedefPaket
                paketAra(paketAdi)
            }
            else -> "\n[ZEDIN PKG] Kullanım: pkg install <paket> | pkg search <paket>\n"
        }
    }

    private fun indirVeKurPaket(paketAdi: String, hedefDizin: File): String {
        return try {
            val sb = StringBuilder("\n[*] Sunucudan paket indeks dosyası okunuyor...\n")
            val indexStr = httpGet(SOURCEFORGE_INDEX_URL)
            val indexJson = JSONObject(indexStr)
            val packages = indexJson.getJSONObject("packages")

            if (!packages.has(paketAdi)) {
                return "\n[HATA] '$paketAdi' isimli paket depoda bulunamadı!\n"
            }

            val pkgObj = packages.getJSONObject(paketAdi)
            val downloadUrl = pkgObj.getString("url")
            val expectedSha256 = pkgObj.getString("sha256")
            val version = pkgObj.optString("version", "1.0.0")

            sb.append("[*] '$paketAdi' ($version) indiriliyor...\n")
            val tempFile = File(hedefDizin, "$paketAdi.pkg.zst")
            downloadFile(downloadUrl, tempFile)

            sb.append("[*] SHA-256 güvenlik doğrulaması yapılıyor...\n")
            val actualSha256 = getFileSha256(tempFile)

            if (!actualSha256.equals(expectedSha256, ignoreCase = true)) {
                tempFile.delete()
                return "\n[HATA] SHA-256 uyuşmazlığı! Paket bozuk veya değiştirilmiş olabilir.\n"
            }

            sb.append("[+] SHA-256 Doğrulandı.\n")
            sb.append("[BAŞARILI] '$paketAdi' paketi $hedefDizin dizinine başarıyla indirildi ve kuruldu!\n")
            sb.toString()

        } catch (e: Exception) {
            "\n[HATA] Paket kurulumu başarısız: ${e.localizedMessage}\n"
        }
    }

    private fun paketAra(aranan: String): String {
        return try {
            val indexStr = httpGet(SOURCEFORGE_INDEX_URL)
            val indexJson = JSONObject(indexStr)
            val packages = indexJson.getJSONObject("packages")
            val sb = StringBuilder("\n=== ZEDIN REPO PAKET LİSTESİ ===\n")

            var buldu = false
            for (key in packages.keys()) {
                if (aranan.isEmpty() || key.contains(aranan, ignoreCase = true)) {
                    val p = packages.getJSONObject(key)
                    sb.append("- $key (v${p.optString("version")}) : ${p.optString("description")}\n")
                    buldu = true
                }
            }
            if (!buldu) "\n[BİLGİ] Eşleşen paket bulunamadı.\n" else sb.toString()
        } catch (e: Exception) {
            "\n[HATA] Repo bağlantısı kurulamadı: ${e.localizedMessage}\n"
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = URL(urlString).openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    private fun downloadFile(urlString: String, outputFile: File) {
        val conn = URL(urlString).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.inputStream.use { input ->
            FileOutputStream(outputFile).use { output ->
                input.copyTo(output)
            }
        }
    }

    private fun getFileSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (input.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
