package com.zedin.jarvisterminal

import java.io.File

sealed class CommandResult {
    object Success : CommandResult()
    object ClearScreen : CommandResult()
    object SessionClose : CommandResult()
    data class ScrollToLine(val line: Int) : CommandResult()
}

class CommandProcessor(private val termuxRepo: TermuxRepo) {

    private val sandboxRootPath = "/data/data/com.zedin.jarvisterminal/files"
    private val guard = SandboxGuard(sandboxRootPath)

    private fun getPrompt(aktifOturum: TerminalOturumu): String {
        val root = guard.getSandboxRoot(aktifOturum)
        val current = aktifOturum.aktifDizin.absolutePath
        val displayPath = if (current.startsWith(root.absolutePath)) {
            "~" + current.removePrefix(root.absolutePath)
        } else {
            aktifOturum.aktifDizin.name
        }
        return "Zedin-TR:$displayPath$ "
    }

    fun execute(girdi: String, aktifOturum: TerminalOturumu): CommandResult {
        val trimmedGirdi = girdi.trim()
        val sandboxDir = guard.getSandboxRoot(aktifOturum)
        val promptStr = getPrompt(aktifOturum)

        if (trimmedGirdi.isNotEmpty() && !aktifOturum.editorModu) {
            if (aktifOturum.gecmis.isEmpty() || aktifOturum.gecmis.last() != trimmedGirdi) {
                aktifOturum.gecmis.add(trimmedGirdi)
            }
            aktifOturum.gecmisIndex = aktifOturum.gecmis.size
        }

        // EDİTÖR MODU KONTROLÜ
        if (aktifOturum.editorModu) {
            if (trimmedGirdi == ":k") {
                aktifOturum.editorModu = false
                val dosya = File(aktifOturum.aktifDizin, aktifOturum.editorDosyaAdi)
                val cevap = try {
                    dosya.writeText(aktifOturum.editorSatirlari.joinToString("\n"))
                    "\n[BAŞARILI] ${aktifOturum.editorDosyaAdi} dosyası başarıyla kaydedildi!\n"
                } catch (e: Exception) {
                    "\n[HATA] Dosya yazma hatası: ${e.localizedMessage}\n"
                }
                aktifOturum.satirlar.add(":k$cevap")
            } else {
                aktifOturum.editorSatirlari.add(girdi)
                aktifOturum.satirlar.add(girdi)
            }
            return CommandResult.Success
        }

        if (trimmedGirdi == "cikis" || trimmedGirdi == "exit") {
            return CommandResult.SessionClose
        }

        if (trimmedGirdi.isEmpty()) {
            aktifOturum.satirlar.add(promptStr)
            return CommandResult.Success
        }

        val parcalar = ArgumentParser.parseArguments(trimmedGirdi)
        if (parcalar.isEmpty()) {
            aktifOturum.satirlar.add(promptStr)
            return CommandResult.Success
        }
        
        var anaKomut = parcalar[0]
        val argumanlar = parcalar.drop(1)

        // SATIRA GİTME KOMUTU
        if (anaKomut == "gir" || anaKomut == "git") {
            if (argumanlar.isNotEmpty()) {
                val hedefSatir = argumanlar[0].toIntOrNull()
                if (hedefSatir != null && hedefSatir > 0 && hedefSatir <= aktifOturum.satirlar.size) {
                    aktifOturum.satirlar.add("$promptStr$trimmedGirdi")
                    aktifOturum.satirlar.add("[SİSTEM] Satır $hedefSatir konumuna zıplanıyor...")
                    return CommandResult.ScrollToLine(hedefSatir)
                }
            }
            aktifOturum.satirlar.add("$promptStr$trimmedGirdi\n[HATA] Geçersiz satır numarası!\n")
            return CommandResult.Success
        }

        // EDİTÖRÜ AÇMA KOMUTU
        if (anaKomut == "duzenle" || anaKomut == "nano" || anaKomut == "vi") {
            if (argumanlar.isEmpty()) {
                aktifOturum.satirlar.add("$promptStr$trimmedGirdi\n[HATA] Düzenlenecek dosya adını yazmadınız! Örn: duzenle kod.txt\n")
            } else {
                val dosyaAdi = argumanlar[0]
                if (!guard.isPathSafe(aktifOturum.aktifDizin, dosyaAdi, sandboxDir)) {
                    aktifOturum.satirlar.add("$promptStr$trimmedGirdi\n[HATA] Güvenlik İhlali: Korumalı alan dışı dosya düzenlenemez!\n")
                } else {
                    aktifOturum.editorModu = true
                    aktifOturum.editorDosyaAdi = dosyaAdi
                    aktifOturum.editorSatirlari.clear()
                    aktifOturum.satirlar.add("$promptStr$trimmedGirdi\n\n--- ZEDIN METIN EDITORU ---\nKaydedip çıkmak için en son satıra :k yazın.\n")
                }
            }
            return CommandResult.Success
        }

        // Paket Yönetimi Köprüleri
        if (anaKomut == "paket_ara" || ((anaKomut == "pkg" || anaKomut == "apt") && argumanlar.getOrNull(0) == "search")) {
            val aramaKriteri = if (anaKomut == "paket_ara") argumanlar.joinToString(" ") else argumanlar.drop(1).joinToString(" ")
            val aramaSonucu = termuxRepo.paketAra(aramaKriteri)
            aktifOturum.satirlar.add("$promptStr$trimmedGirdi$aramaSonucu")
            return CommandResult.Success
        }

        if (anaKomut == "depo_guncelle" || ((anaKomut == "pkg" || anaKomut == "apt" || anaKomut == "apt-get") && argumanlar.getOrNull(0) == "update")) {
            val guncellemeSonucu = termuxRepo.depoGuncelle()
            aktifOturum.satirlar.add("$promptStr$trimmedGirdi$guncellemeSonucu")
            return CommandResult.Success
        }

        if (anaKomut == "paket_indir" || ((anaKomut == "pkg" || anaKomut == "apt" || anaKomut == "apt-get") && argumanlar.getOrNull(0) == "install")) {
            val hedefPaket = if (anaKomut == "paket_indir") argumanlar.joinToString(" ") else argumanlar.drop(1).joinToString(" ")
            val yuklemeSonucu = if (hedefPaket.isEmpty()) {
                "\n[HATA] İndirilecek paket adını yazmadınız!\n"
            } else {
                termuxRepo.paketYukle(hedefPaket)
            }
            aktifOturum.satirlar.add("$promptStr$trimmedGirdi$yuklemeSonucu")
            return CommandResult.Success
        }

        // Türkçe sözlük çevirisi
        if (CommandRegistry.komutSozlugu.containsKey(anaKomut)) {
            anaKomut = CommandRegistry.komutSozlugu[anaKomut]!!
        }

        // SİBER GÜVENLİK FİLTRESİ
        if (!guard.verifyArgumentsSafety(argumanlar, aktifOturum.aktifDizin, sandboxDir)) {
            aktifOturum.satirlar.add("$promptStr$trimmedGirdi\n[HATA] Güvenlik İhlali: Sandbox dışındaki sistem alanlerine erişim engellendi!\n")
            return CommandResult.Success
        }

        if (anaKomut == "clear" || anaKomut == "reset") {
            return CommandResult.ClearScreen
        }

        // Alt Modüllere Görev Dağıtımı Yapılan Yer
        var cevap = CoreCommandHandlers.executeFileCommand(anaKomut, argumanlar, aktifOturum, sandboxDir)
        if (cevap == "NOT_FOUND") {
            cevap = CoreCommandHandlers.executeTextCommand(anaKomut, argumanlar, aktifOturum)
        }
        if (cevap == "NOT_FOUND") {
            cevap = CoreCommandHandlers.executeSystemCommand(anaKomut, argumanlar, aktifOturum, sandboxRootPath)
        }
        if (cevap == "NOT_FOUND") {
            cevap = "\n[HATA] Komut bulunamadı. Tam liste için 'yardim' yazın.\n"
        }

        aktifOturum.satirlar.add("$promptStr$trimmedGirdi")
        if (cevap.isNotEmpty()) {
            aktifOturum.satirlar.addAll(cevap.trim('\n').split("\n"))
        }
        
        return CommandResult.Success
    }
}
