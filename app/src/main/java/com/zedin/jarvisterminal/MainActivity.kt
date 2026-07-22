package com.zedin.jarvisterminal

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var terminalListesi: RecyclerView
    private lateinit var terminalAdapter: TerminalAdapter
    private lateinit var komutGiris: EditText
    private lateinit var oturumPanelDizeni: LinearLayout

    private val oturumlar = mutableListOf<TerminalOturumu>()
    private var aktifOturumIndeksi = 0
    private val MAKS_OTURUM = 10

    private lateinit var scaleDetector: ScaleGestureDetector
    private lateinit var gestureDetector: GestureDetector
    private var mevcutYaziBoyutu = 14f

    private val termuxRepo = TermuxRepo()
    private val commandProcessor = CommandProcessor(termuxRepo)

    private val cursorHandler = Handler(Looper.getMainLooper())
    private var isCursorVisible = true
    private val cursorRunnable = object : Runnable {
        override fun run() {
            isCursorVisible = !isCursorVisible
            updateDisplay(forceScrollToBottom = false)
            cursorHandler.postDelayed(this, 500)
        }
    }

    private val memoryMonitorHandler = Handler(Looper.getMainLooper())
    private val memoryMonitorRunnable = object : Runnable {
        override fun run() {
            TerminalDiagnosticManager.checkMemoryStatus(this@MainActivity)
            memoryMonitorHandler.postDelayed(this, 15000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        registerComponentCallbacks(TerminalDiagnosticManager)
        TerminalDiagnosticManager.logInfo(DiagnosticCategory.SANDBOX, "Zedin Terminal ana arayüzü başlatıldı.")

        val diskSpace = TerminalDiagnosticManager.isDiskSpaceSufficient(filesDir, 100 * 1024 * 1024L)
        if (!diskSpace.isSufficient) {
            TerminalDiagnosticManager.logWarning(DiagnosticCategory.IO, "Cihazın depolama alanı kritik seviyede düşük!")
        }

        val anaDüzen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0A0F14"))
        }

        val oturumPanelKaydirici = HorizontalScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            isHorizontalScrollBarEnabled = false
            setPadding(12, 12, 12, 6)
        }
        oturumPanelDizeni = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        oturumPanelKaydirici.addView(oturumPanelDizeni)
        anaDüzen.addView(oturumPanelKaydirici)

        val ilkOturum = TerminalOturumu(aktifDizin = filesDir)
        val hosgeldinMesaji = "==================================================\n" +
                "         ZEDIN GELISMIS TERMINAL SISTEMI v3.5     \n" +
                "==================================================\n" +
                "Komut listesi için 'yardim', çıkış için 'cikis' yazın.\n" +
                "Yeni oturum açmak için ekranı SAĞA kaydırın (Maks: 10)\n" +
                "Satıra doğrudan odaklanmak için: git <satır_no>\n\n"
        ilkOturum.satirlar.addAll(hosgeldinMesaji.split("\n"))
        oturumlar.add(ilkOturum)

        terminalListesi = RecyclerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
        
        terminalAdapter = TerminalAdapter()
        terminalListesi.adapter = terminalAdapter
        anaDüzen.addView(terminalListesi)

        val yatayTusKaydirici = HorizontalScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            isHorizontalScrollBarEnabled = false
        }

        val tusTakimiDizeni = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#121921"))
            setPadding(6, 12, 6, 12)
        }

        val tusTanimlari = listOf("ESC", "CTRL", "ALT", "TAB", "HOME", "END", "PGUP", "PGDN", "-", "/", "←", "↑", "↓", "→")
        for (tusAdi in tusTanimlari) {
            val tusButonu = TextView(this).apply {
                text = tusAdi
                setTextColor(Color.parseColor("#00FF66"))
                setBackgroundColor(Color.parseColor("#1C2430"))
                setPadding(32, 20, 32, 20)
                typeface = Typeface.MONOSPACE
                textSize = 13f
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(6, 0, 6, 0) }
                setOnClickListener { tusBasildi(tusAdi) }
            }
            tusTakimiDizeni.addView(tusButonu)
        }
        yatayTusKaydirici.addView(tusTakimiDizeni)
        anaDüzen.addView(yatayTusKaydirici)

        komutGiris = EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, 1)
            background = null
            setTextColor(Color.TRANSPARENT)
            inputType = InputType.TYPE_CLASS_TEXT
            maxLines = 1
            imeOptions = EditorInfo.IME_ACTION_SEND
        }
        anaDüzen.addView(komutGiris)

        setContentView(anaDüzen)

        val klavyeTetikleyici = {
            komutGiris.requestFocus()
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(komutGiris, InputMethodManager.SHOW_IMPLICIT)
            updateDisplay(forceScrollToBottom = true)
        }

        scaleDetector = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                mevcutYaziBoyutu *= detector.scaleFactor
                if (mevcutYaziBoyutu < 10f) mevcutYaziBoyutu = 10f
                if (mevcutYaziBoyutu > 32f) mevcutYaziBoyutu = 32f
                terminalAdapter.notifyDataSetChanged()
                return true
            }
        })

        gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapUp(e: MotionEvent): Boolean {
                klavyeTetikleyici()
                return true
            }

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val diffX = e2.x - e1.x
                if (Math.abs(diffX) > 150 && Math.abs(velocityX) > 300) {
                    if (diffX > 0) {
                        if (oturumlar.size < MAKS_OTURUM) {
                            val yeniOturum = TerminalOturumu(aktifDizin = filesDir)
                            yeniOturum.satirlar.add("=== BAĞIMSIZ TERMINAL OTURUMU #${oturumlar.size + 1} ===\n")
                            oturumlar.add(yeniOturum)
                            aktifOturumIndeksi = oturumlar.size - 1
                            TerminalDiagnosticManager.logInfo(DiagnosticCategory.MEMORY, "Yeni terminal oturumu açıldı: TTY ${oturumlar.size}")
                        } else if (aktifOturumIndeksi < oturumlar.size - 1) {
                            aktifOturumIndeksi++
                        }
                    } else {
                        if (aktifOturumIndeksi > 0) aktifOturumIndeksi--
                    }
                    komutGiris.setText("")
                    updateDisplay(forceScrollToBottom = true)
                    return true
                }
                return false
            }
        })

        terminalListesi.setOnTouchListener { _, event ->
            scaleDetector.onTouchEvent(event)
            gestureDetector.onTouchEvent(event)
            false 
        }
        anaDüzen.setOnClickListener { klavyeTetikleyici() }

        ViewCompat.setOnApplyWindowInsetsListener(anaDüzen) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val altBosluk = if (ime.bottom > 0) ime.bottom else systemBars.bottom
            anaDüzen.setPadding(24, systemBars.top + 24, 24, altBosluk + 12)
            terminalListesi.post { terminalListesi.scrollToPosition(terminalAdapter.itemCount - 1) }
            insets
        }

        komutGiris.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateDisplay(forceScrollToBottom = true)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        komutGiris.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                komutCalistir()
                true
            } else false
        }

        updateDisplay(forceScrollToBottom = true)
        komutGiris.post { klavyeTetikleyici() }
    }

    private fun oturumPaneliniGuncelle() {
        oturumPanelDizeni.removeAllViews()
        for (i in oturumlar.indices) {
            val oturumButon = TextView(this).apply {
                text = " TTY ${i + 1} "
                typeface = Typeface.MONOSPACE
                textSize = 11f
                setPadding(20, 10, 20, 10)
                if (i == aktifOturumIndeksi) {
                    setTextColor(Color.parseColor("#0A0F14"))
                    setBackgroundColor(Color.parseColor("#00FF66"))
                } else {
                    setTextColor(Color.parseColor("#00FF66"))
                    setBackgroundColor(Color.parseColor("#1C2430"))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(6, 0, 6, 0) }
                setOnClickListener {
                    aktifOturumIndeksi = i
                    komutGiris.setText("")
                    updateDisplay(forceScrollToBottom = true)
                }
            }
            oturumPanelDizeni.addView(oturumButon)
        }
    }

    private fun tusBasildi(tus: String) {
        val mevcutMetin = komutGiris.text.toString()
        val imlecPozisyonu = komutGiris.selectionStart
        val layoutManager = terminalListesi.layoutManager as LinearLayoutManager
        val aktifOturum = oturumlar[aktifOturumIndeksi]

        when (tus) {
            "TAB" -> {
                if (mevcutMetin.isNotEmpty() && !aktifOturum.editorModu) {
                    val eslesenKomut = CommandRegistry.tumKomutlar.firstOrNull { it.startsWith(mevcutMetin, ignoreCase = true) }
                    if (eslesenKomut != null) {
                        komutGiris.setText(eslesenKomut)
                        komutGiris.setSelection(eslesenKomut.length)
                        updateDisplay(forceScrollToBottom = true)
                    }
                }
            }
            "↑" -> {
                if (aktifOturum.gecmis.isNotEmpty() && !aktifOturum.editorModu) {
                    if (aktifOturum.gecmisIndex > 0) {
                        aktifOturum.gecmisIndex--
                        val eskiKomut = aktifOturum.gecmis[aktifOturum.gecmisIndex]
                        komutGiris.setText(eskiKomut)
                        komutGiris.setSelection(eskiKomut.length)
                        updateDisplay(forceScrollToBottom = true)
                    }
                }
            }
            "↓" -> {
                if (!aktifOturum.editorModu) {
                    if (aktifOturum.gecmisIndex < aktifOturum.gecmis.size - 1) {
                        aktifOturum.gecmisIndex++
                        val yeniKomut = aktifOturum.gecmis[aktifOturum.gecmisIndex]
                        komutGiris.setText(yeniKomut)
                        komutGiris.setSelection(yeniKomut.length)
                    } else {
                        aktifOturum.gecmisIndex = aktifOturum.gecmis.size
                        komutGiris.setText("")
                    }
                    updateDisplay(forceScrollToBottom = true)
                }
            }
            "←" -> {
                if (imlecPozisyonu > 0) {
                    komutGiris.setSelection(imlecPozisyonu - 1)
                    updateDisplay(forceScrollToBottom = true)
                }
            }
            "→" -> {
                if (imlecPozisyonu < mevcutMetin.length) {
                    komutGiris.setSelection(imlecPozisyonu + 1)
                    updateDisplay(forceScrollToBottom = true)
                }
            }
            "HOME" -> {
                komutGiris.setSelection(0)
                updateDisplay(forceScrollToBottom = true)
            }
            "END" -> {
                komutGiris.setSelection(mevcutMetin.length)
                updateDisplay(forceScrollToBottom = true)
            }
            "PGUP" -> {
                val ilkGörünür = layoutManager.findFirstVisibleItemPosition()
                terminalListesi.scrollToPosition(Math.max(0, ilkGörünür - 15))
            }
            "PGDN" -> {
                val sonGörünür = layoutManager.findLastVisibleItemPosition()
                terminalListesi.scrollToPosition(Math.min(terminalAdapter.itemCount - 1, sonGörünür + 15))
            }
            "-", "/" -> {
                val yeniMetin = StringBuilder(mevcutMetin).insert(imlecPozisyonu, tus).toString()
                komutGiris.setText(yeniMetin)
                komutGiris.setSelection(imlecPozisyonu + 1)
                updateDisplay(forceScrollToBottom = true)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        cursorHandler.post(cursorRunnable)
        memoryMonitorHandler.post(memoryMonitorRunnable)
    }

    override fun onPause() {
        super.onPause()
        cursorHandler.removeCallbacks(cursorRunnable)
        memoryMonitorHandler.removeCallbacks(memoryMonitorRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterComponentCallbacks(TerminalDiagnosticManager)
    }

    private fun updateDisplay(forceScrollToBottom: Boolean) {
        if (oturumlar.isEmpty()) return
        val aktifOturum = oturumlar[aktifOturumIndeksi]
        val mevcutGirdi = komutGiris.text.toString()
        val imlecPozisyonu = komutGiris.selectionStart
        
        val yansiyanMetin = if (isCursorVisible && imlecPozisyonu in 0..mevcutGirdi.length) {
            StringBuilder(mevcutGirdi).apply {
                if (imlecPozisyonu == mevcutGirdi.length) append("█") 
                else insert(imlecPozisyonu, "█")
            }.toString()
        } else {
            mevcutGirdi
        }
        
        val aktifSatir = "${getPrompt()}$yansiyanMetin"
        val ekranaBasilacaklar = ArrayList(aktifOturum.satirlar)
        ekranaBasilacaklar.add(aktifSatir)
        
        terminalAdapter.satirlar = ekranaBasilacaklar
        
        if (forceScrollToBottom) {
            terminalListesi.scrollToPosition(ekranaBasilacaklar.size - 1)
        }
        oturumPaneliniGuncelle()
    }

    private fun getPrompt(): String {
        val aktifOturum = oturumlar[aktifOturumIndeksi]
        return if (aktifOturum.editorModu) "${aktifOturum.editorSatirlari.size + 1} | " else "Zedin-TR:~$ "
    }

    private fun komutCalistir() {
        val girdi = komutGiris.text.toString()
        val aktifOturum = oturumlar[aktifOturumIndeksi]
        val baslangicZamani = System.nanoTime()
        
        try {
            val sonucSinyali = commandProcessor.execute(girdi, aktifOturum)
            val gecenSureMs = (System.nanoTime() - baslangicZamani) / 1_000_000.0
            if (gecenSureMs > 100) {
                TerminalDiagnosticManager.logWarning(
                    DiagnosticCategory.INTERPRETER, 
                    "Yavaş Komut Algılandı! Komut: '$girdi' - Süre: ${gecenSureMs}ms"
                )
            }

            TerminalDiagnosticManager.optimizeSessionMemory(aktifOturum)

            when (sonucSinyali) {
                is CommandResult.Success -> {
                    komutGiris.setText("")
                    updateDisplay(forceScrollToBottom = true)
                }
                is CommandResult.ClearScreen -> {
                    aktifOturum.satirlar.clear()
                    komutGiris.setText("")
                    updateDisplay(forceScrollToBottom = true)
                }
                is CommandResult.ScrollToLine -> {
                    komutGiris.setText("")
                    updateDisplay(forceScrollToBottom = false)
                    terminalListesi.post {
                        terminalListesi.scrollToPosition(sonucSinyali.line - 1)
                    }
                }
                is CommandResult.SessionClose -> {
                    if (oturumlar.size > 1) {
                        oturumlar.removeAt(aktifOturumIndeksi)
                        if (aktifOturumIndeksi >= oturumlar.size) {
                            aktifOturumIndeksi = oturumlar.size - 1
                        }
                        komutGiris.setText("")
                        updateDisplay(forceScrollToBottom = true)
                        TerminalDiagnosticManager.logInfo(DiagnosticCategory.MEMORY, "Oturum sonlandırıldı. Kalan oturum sayısı: ${oturumlar.size}")
                    } else {
                        finishAffinity()
                    }
                }
            }
        } catch (e: Exception) {
            TerminalDiagnosticManager.logError(
                DiagnosticCategory.INTERPRETER, 
                "Yürütme Hatası! Girilen Komut: '$girdi'", 
                e
            )
            aktifOturum.satirlar.add("[Sistem Hatası] Komut yürütülürken bir hata oluştu. Detaylar log dosyasına yazıldı.")
            komutGiris.setText("")
            updateDisplay(forceScrollToBottom = true)
        }
    }

    private inner class TerminalAdapter : RecyclerView.Adapter<TerminalAdapter.ViewHolder>() {
        var satirlar: List<String> = emptyList()
            set(value) {
                field = value
                notifyDataSetChanged()
            }

        inner class ViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val tv = TextView(parent.context).apply {
                setTextColor(Color.parseColor("#00FF66"))
                typeface = Typeface.MONOSPACE
                setLineSpacing(0f, 1.1f)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setPadding(12, 2, 12, 2)
            }
            return ViewHolder(tv)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.textView.text = satirlar[position]
            holder.textView.textSize = mevcutYaziBoyutu
        }

        override fun getItemCount(): Int = satirlar.size
    }
}
