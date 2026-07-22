package com.zedin.jarvisterminal

object CommandRegistry {
    val tumKomutlar = listOf(
        // Türkçe Komutlar
        "listele", "neredeyim", "yazdir", "temizle", "tarih", "dosya_olustur",
        "klasor_olustur", "dosya_oku", "kimim", "sistem", "yardim", "cikis",
        "paket_ara", "depo_guncelle", "paket_indir", "duzenle", "gec", "gir", "git",
        "sil", "klasor_sil", "kopyala", "tasi", "izin_degistir", "sahip_degistir",
        "metin_ara", "metin_ara_g", "metin_ara_s", "sirala", "tekrarlari_sil",
        "satir_kelime_say", "ilk_satirlar", "son_satirlar", "metin_isleme", "metin_isleme_g",
        "metin_akis_degistir", "sayfali_oku_m", "sayfali_oku_l", "cift_yaz", "girdi_aktar",
        "kimlik", "terminal_yolu", "disk_durumu", "boyut_olc", "ortam_degiskenleri",
        "ortam_degiskenleri_p", "yetki_yukselt", "bekle", "nerede", "surecler",
        "islem_izle", "surec_sonlandir", "sureli_calistir", "izle", "alt_kabuk",
        "alt_kabuk_sh", "alt_kabuk_dash", "oturum_ac", "sifirla", "arsivle", "sikistir",
        "sikistirma_ac", "sikistir_bzip2", "sikistirma_ac_bunzip2", "sikistir_xz",
        "sikistirma_ac_unxz", "fark_bul", "karsilastir", "dosya_bul", "termux_bilgi",
        "ayarlari_yenile", "depolama_bagla", "uyku_kilitle", "uyku_ac", "paket_onbellek",
        "paket_deb", "paket_deb_coz", "dogru", "yanlis",
        
        // Orijinal Saf Komutlar
        "apt", "apt-cache", "apt-get", "awk", "bash", "bunzip2", "bzip2", "cat",
        "chmod", "chown", "clear", "cmp", "cp", "dash", "date", "df", "diff",
        "dpkg", "dpkg-deb", "du", "echo", "egrep", "env", "false", fgrep, "find",
        "gawk", "grep", "gunzip", "gzip", "head", "id", "kill", "less", "ln",
        "login", "ls", "mkdir", "more", "mv", "pkg", "printenv", "ps", "pwd",
        "reset", "rm", "rmdir", "sed", "sh", "sleep", "sort", "su", "tail",
        "tar", "tee", "termux-info", "termux-reload-settings", "termux-setup-storage",
        "termux-wake-lock", "termux-wake-unlock", "timeout", "top", "touch",
        "true", "tty", "uname", "uniq", "unxz", "watch", "wc", "whereis", "xargs", "xz"
    )

    val komutSozlugu = mapOf(
        "listele" to "ls", "neredeyim" to "pwd", "yazdir" to "echo", "temizle" to "clear",
        "tarih" to "date", "dosya_olustur" to "touch", "klasor_olustur" to "mkdir",
        "dosya_oku" to "cat", "kimim" to "whoami", "sistem" to "uname", "gec" to "cd",
        "sil" to "rm", "klasor_sil" to "rmdir", "kopyala" to "cp", "tasi" to "mv",
        "izin_degistir" to "chmod", "sahip_degistir" to "chown", "metin_ara" to "grep",
        "metin_ara_g" to "egrep", "metin_ara_s" to fgrep, "sirala" to "sort",
        "tekrarlari_sil" to "uniq", "satir_kelime_say" to "wc", "ilk_satirlar" to "head",
        "son_satirlar" to "tail", "metin_isleme" to "awk", "metin_isleme_g" to "gawk",
        "metin_akis_degistir" to "sed", "sayfali_oku_m" to "more", "sayfali_oku_l" to "less",
        "cift_yaz" to "tee", "girdi_aktar" to "xargs", "kimlik" to "id", "terminal_yolu" to "tty",
        "disk_durumu" to "df", "boyut_olc" to "du", "ortam_degiskenleri" to "env",
        "ortam_degiskenleri_p" to "printenv", "yetki_yukselt" to "su", "bekle" to "sleep",
        "nerede" to "whereis", "surecler" to "ps", "islem_izle" to "top", "surec_sonlandir" to "kill",
        "sureli_calistir" to "timeout", "izle" to "watch", "alt_kabuk" to "bash",
        "alt_kabuk_sh" to "sh", "alt_kabuk_dash" to "dash", "oturum_ac" to "login",
        "sifirla" to "reset", "arsivle" to "tar", "sikistir" to "gzip", "sikistirma_ac" to "gunzip",
        "sikistir_bzip2" to "bzip2", "sikistirma_ac_bunzip2" to "bunzip2", "sikistir_xz" to "xz",
        "sikistirma_ac_unxz" to "unxz", "fark_bul" to "diff", "karsilastir" to "cmp",
        "dosya_bul" to "find", "termux_bilgi" to "termux-info", "ayarlari_yenile" to "termux-reload-settings",
        "depolama_bagla" to "termux-setup-storage", "uyku_kilitle" to "termux-wake-lock",
        "uyku_ac" to "termux-wake-unlock", "paket_onbellek" to "apt-cache", "paket_deb" to "dpkg",
        "paket_deb_coz" to "dpkg-deb", "dogru" to "true", "yanlis" to "false"
    )
}
