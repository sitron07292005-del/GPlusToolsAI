package com.gplus.toolsai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 11, 10)
    private val accent = Color.rgb(182, 255, 0)
    private val white = Color.rgb(242, 245, 243)
    private val muted = Color.rgb(160, 170, 164)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        home()
    }

    private fun layout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(28, 24, 28, 18)
        setBackgroundColor(bg)
    }

    private fun text(s: String, size: Float, bold: Boolean = false) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(white)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, 8, 0, 8)
    }

    private fun button(s: String, action: () -> Unit) = Button(this).apply {
        text = s
        setTextColor(bg)
        setBackgroundColor(accent)
        setOnClickListener { action() }
    }

    private fun field(hint: String, lines: Int = 3) = EditText(this).apply {
        this.hint = hint
        setHintTextColor(muted)
        setTextColor(white)
        setPadding(16, 12, 16, 12)
        minLines = lines
        gravity = Gravity.TOP
    }

    private fun home() {
        val l = layout()
        l.addView(text("G+ TOOLS AI", 28f, true))
        l.addView(text("AI Video Creator", 15f))
        l.addView(text("Storyboard • Prompt • Veo 3", 17f, true))
        l.addView(button("+  BUAT VIDEO BARU") { create() })
        l.addView(text("FITUR UTAMA", 13f, true))
        listOf(
            "🎬 Storyboard otomatis",
            "👤 Character Lock",
            "💬 Speaker & Dialogue Lock",
            "🎥 Prompt Video / Veo 3",
            "🔗 Continuity antar-klip",
            "📋 Copy prompt per klip"
        ).forEach { l.addView(text(it, 16f)) }
        l.addView(text("G+ Tools AI V2 • Prompt Engine", 12f))
        setContentView(l)
    }

    private fun create() {
        val scroll = ScrollView(this)
        val l = layout()

        l.addView(text("BUAT VIDEO BARU", 24f, true))
        l.addView(text("IDE CERITA", 13f, true))
        val story = field("Contoh: pria menegur wanita di depan minimarket...")
        l.addView(story)

        l.addView(text("KARAKTER & CHARACTER LOCK", 13f, true))
        val chars = field("Contoh:\nBudi — pria 28 tahun, rambut pendek, kaos hitam, jeans biru.\nSari — wanita 25 tahun, rambut panjang, blouse putih, rok hitam.")
        l.addView(chars)

        l.addView(text("LOKASI & WAKTU", 13f, true))
        val loc = field("Contoh: depan minimarket, sore hari, jalan ramai...")
        l.addView(loc)

        l.addView(text("GAYA VISUAL & KAMERA", 13f, true))
        val style = field("Contoh: realistic Indonesian, smartphone recording, handheld, vertical 9:16...")
        l.addView(style)

        l.addView(text("DIALOG / VO — MASUKKAN PERSIS", 13f, true))
        val dialog = field("Contoh:\nBudi: Kamu dari mana?\nSari: Dari rumah. Kenapa?\nBudi: Saya kira kamu menghilang.")
        l.addView(dialog)

        l.addView(text("DURASI PER KLIP", 13f, true))
        val durationSpinner = Spinner(this)
        durationSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            arrayOf("8 detik", "10 detik", "12 detik")
        )
        l.addView(durationSpinner)

        l.addView(text("JUMLAH KLIP", 13f, true))
        val clipSpinner = Spinner(this)
        clipSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            arrayOf("2 klip", "4 klip", "6 klip", "8 klip")
        )
        l.addView(clipSpinner)

        l.addView(button("GENERATE PROMPT VEO 3") {
            val count = clipSpinner.selectedItem.toString().substringBefore(" ").toInt()
            val duration = durationSpinner.selectedItem.toString()
            result(
                story.text.toString().trim(),
                chars.text.toString().trim(),
                loc.text.toString().trim(),
                style.text.toString().trim(),
                dialog.text.toString().trim(),
                count,
                duration
            )
        })
        l.addView(button("← KEMBALI") { home() })

        scroll.addView(l)
        setContentView(scroll)
    }

    private fun result(
        story: String,
        chars: String,
        loc: String,
        style: String,
        dialog: String,
        count: Int,
        duration: String
    ) {
        val scroll = ScrollView(this)
        val l = layout()
        l.addView(text("HASIL G+ TOOLS AI V2", 24f, true))
        l.addView(text("$count KLIP • $duration / KLIP", 14f, true))

        val output = buildPrompt(story, chars, loc, style, dialog, count, duration)
        val out = text(output, 14f)
        out.setTextIsSelectable(true)
        l.addView(out)

        l.addView(button("📋 COPY SEMUA PROMPT") {
            copy(output)
            Toast.makeText(this, "Semua prompt berhasil disalin", Toast.LENGTH_SHORT).show()
        })
        l.addView(button("✏️ EDIT INPUT") { create() })
        l.addView(button("⌂ BERANDA") { home() })

        scroll.addView(l)
        setContentView(scroll)
    }

    private fun buildPrompt(
        story: String,
        chars: String,
        loc: String,
        style: String,
        dialog: String,
        count: Int,
        duration: String
    ): String {
        val cleanStory = if (story.isBlank()) "Tidak ada ide cerita yang diberikan." else story
        val cleanChars = if (chars.isBlank()) "Gunakan karakter sesuai kebutuhan cerita." else chars
        val cleanLoc = if (loc.isBlank()) "Pertahankan satu lingkungan yang konsisten." else loc
        val cleanStyle = if (style.isBlank()) "Realistic cinematic video, natural movement, vertical 9:16." else style
        val cleanDialog = if (dialog.isBlank()) "Tidak ada dialog; gunakan natural ambient audio." else dialog

        val sb = StringBuilder()
        sb.appendLine("G+ TOOLS AI — VEO 3 PROMPT ENGINE V2")
        sb.appendLine("FORMAT: $count KLIP × $duration, vertical 9:16")
        sb.appendLine()
        sb.appendLine("MASTER CONTROL")
        sb.appendLine("PRIORITY: REALISM > SPEAKER & DIALOGUE > CHARACTER CONTINUITY > NATURAL ACTING > LIP-SYNC > CAMERA > AUDIO")
        sb.appendLine("CHARACTER LOCK: $cleanChars")
        sb.appendLine("CHARACTER CONSISTENCY: wajah, usia, rambut, pakaian, warna pakaian, bentuk tubuh, aksesori, dan identitas setiap karakter harus tetap sama di semua klip.")
        sb.appendLine("LOCATION LOCK: $cleanLoc")
        sb.appendLine("VISUAL STYLE: $cleanStyle")
        sb.appendLine("DIALOGUE LOCK: gunakan dialog persis seperti input. Jangan mengubah, menambah, mengurangi, menerjemahkan, atau menukar dialog.")
        sb.appendLine("SPEAKER LOCK: hanya karakter yang namanya ditulis sebelum dialog yang boleh berbicara dan menggerakkan bibir.")
        sb.appendLine("LIP-SYNC: akurat terhadap kata-kata yang diucapkan; karakter lain tetap diam ketika bukan speaker.")
        sb.appendLine("VOICE LOCK: setiap karakter memiliki suara yang konsisten dari awal sampai akhir.")
        sb.appendLine("ACTING: ekspresi wajah, tatapan, gestur tangan, postur, dan reaksi emosional harus natural seperti manusia nyata.")
        sb.appendLine("CONTINUITY LOCK: klip berikutnya dimulai dari keadaan terakhir klip sebelumnya. Jangan reset posisi, blocking, properti, wardrobe, lighting, atau emosi.")
        sb.appendLine("CAMERA: gerakan kamera realistis dan termotivasi oleh adegan; hindari gerakan kamera yang tidak masuk akal.")
        sb.appendLine("AUDIO: dialog jelas, ambience lokasi natural, tanpa musik berlebihan kecuali diperlukan cerita.")
        sb.appendLine("NEGATIVE: no subtitles, no captions, no text overlay, no random extra characters, no face change, no wardrobe change, no identity drift, no speaker swap, no robotic acting, no unnatural lip movement.")
        sb.appendLine()
        sb.appendLine("STORY")
        sb.appendLine(cleanStory)
        sb.appendLine()
        sb.appendLine("DIALOGUE SOURCE")
        sb.appendLine(cleanDialog)
        sb.appendLine()
        sb.appendLine("====================")
        sb.appendLine()

        for (i in 1..count) {
            sb.appendLine("CLIP $i — $duration")
            sb.appendLine("SCENE: Build this section directly from the story. Do not invent unrelated events.")
            sb.appendLine("OPENING: start immediately from the correct continuity state; no unnecessary intro.")
            sb.appendLine("CHARACTERS: use the exact Character Lock from MASTER CONTROL.")
            sb.appendLine("BLOCKING: keep each character's physical position and orientation logical relative to the previous clip.")
            sb.appendLine("ACTION: show clear, motivated physical action that advances the story.")
            sb.appendLine("CAMERA: realistic framing and movement appropriate for the action; maintain vertical 9:16 composition.")
            sb.appendLine("SPEAKER: identify the exact character speaking in this clip from the dialogue source. Nobody else speaks.")
            sb.appendLine("DIALOGUE: use only the exact line(s) belonging to this clip. Preserve wording and punctuation as supplied.")
            sb.appendLine("EMOTION: communicate the intended emotion through voice, facial expression, gaze, timing, and body language without overacting.")
            sb.appendLine("CONTINUITY FROM PREVIOUS CLIP: preserve appearance, wardrobe, props, location, lighting, time of day, camera geography, and emotional state.")
            sb.appendLine("ENDING STATE: leave a precise visual state that the next clip can continue from.")
            sb.appendLine("AUDIO: natural Indonesian environment ambience + clean dialogue + consistent character voice.")
            sb.appendLine("NO ON-SCREEN TEXT / NO SUBTITLE / NO CAPTION.")
            sb.appendLine()
        }

        return sb.toString().trim()
    }

    private fun copy(value: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("G+ Tools AI", value))
    }
}
