package com.zedin.jarvisterminal

import java.io.File

// Çoklu oturumların durumunu taşıyan bağımsız veri modeli
data class TerminalOturumu(
    val satirlar: MutableList<String> = mutableListOf(),
    var aktifDizin: File, // currentDirectory -> aktifDizin olarak değiştirildi
    var editorModu: Boolean = false, // isEditorMode -> editorModu olarak değiştirildi
    var editorDosyaAdi: String = "", // editorFileName -> editorDosyaAdi olarak değiştirildi
    val editorSatirlari: MutableList<String> = mutableListOf(), // editorLines -> editorSatirlari olarak değiştirildi
    val gecmis: MutableList<String> = mutableListOf(), // komutGecmisi -> gecmis olarak değiştirildi
    var gecmisIndex: Int = -1 // gecmisIndeksi -> gecmisIndex olarak değiştirildi
)
