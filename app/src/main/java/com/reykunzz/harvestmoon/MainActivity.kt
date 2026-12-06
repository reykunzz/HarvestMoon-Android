package com.reykunzz.harvestmoon

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val prefs by lazy { getSharedPreferences("hm_native", MODE_PRIVATE) }
    private val folderPickerRequest = 4101
    private lateinit var content: LinearLayout

    private val forest = Color.rgb(23, 45, 34)
    private val green = Color.rgb(53, 105, 67)
    private val cream = Color.rgb(246, 239, 218)
    private val gold = Color.rgb(229, 184, 92)
    private val brown = Color.rgb(105, 72, 45)
    private val muted = Color.rgb(194, 202, 184)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun baseScreen(): LinearLayout {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(forest)
            isFillViewport = true
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(28))
        }
        scroll.addView(content)
        setContentView(scroll)
        return content
    }

    private fun showHome() {
        baseScreen()

        val emblem = TextView(this).apply {
            text = "✦"
            textSize = 42f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        content.addView(emblem, matchWrap())

        val title = TextView(this).apply {
            text = "HARVEST MOON"
            textSize = 29f
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
            letterSpacing = 0.08f
            setTextColor(cream)
            gravity = Gravity.CENTER
        }
        content.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "SAVE THE HOMELAND  •  NATIVE PROJECT"
            textSize = 11f
            letterSpacing = 0.10f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        content.addView(subtitle, matchWrap())

        space(30)
        val panel = card()
        content.addView(panel, matchWrap())
        panel.addView(label("PROJECT PROTOTYPE  v0.1.0", gold, 12f, true))
        panel.addView(label("Fondasi aplikasi Android native sedang disiapkan.", cream, 15f))
        panel.addView(label("Tahap saat ini: kerangka aplikasi dan pemilihan folder data game.", muted, 12f))

        space(24)
        addMenuButton("START", "Fondasi gameplay belum tersedia. Kita sedang menyiapkan asset loader.")
        addMenuButton("ASSET MANAGER") { showAssetManager() }
        addMenuButton("SETTINGS") { showSettings() }
        addMenuButton("ABOUT") { showAbout() }

        space(24)
        content.addView(label("An independent fan-made technical project.", muted, 11f))
        content.addView(label("Game assets are not included in this repository.", muted, 10f))
    }

    private fun showAssetManager() {
        baseScreen()
        addHeader("ASSET MANAGER", "Pilih folder hasil ekstraksi disc game milikmu.")
        val saved = prefs.getString("game_folder", null)
        val panel = card()
        content.addView(panel, matchWrap())
        panel.addView(label("GAME DATA DIRECTORY", gold, 12f, true))
        panel.addView(label(saved ?: "Belum ada folder yang dipilih.", cream, 13f))
        space(16)
        addMenuButton("PILIH FOLDER DATA") { pickGameFolder() }
        addMenuButton("KEMBALI") { showHome() }
        space(20)
        content.addView(label("Status: folder picker aktif. Pembacaan dan decoding HDA akan ditambahkan pada tahap berikutnya.", muted, 12f))
    }

    private fun showSettings() {
        AlertDialog.Builder(this)
            .setTitle("Settings")
            .setMessage("Prototype v0.1.0\\n\\nPengaturan grafis dan kontrol akan ditambahkan setelah renderer tersedia.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showAbout() {
        AlertDialog.Builder(this)
            .setTitle("About")
            .setMessage("Harvest Moon: Save the Homeland — Native Android research prototype.\\n\\nProject ini membangun ulang engine secara bertahap. File game tidak disertakan.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun pickGameFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        intent.addFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        )
        startActivityForResult(intent, folderPickerRequest)
    }

    @Deprecated("Kept for compatibility with the initial prototype.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == folderPickerRequest && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                val flags = data.flags and
                    (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                try {
                    contentResolver.takePersistableUriPermission(uri, flags)
                } catch (_: SecurityException) {
                    // Read access may still be usable for this session.
                }
                prefs.edit().putString("game_folder", uri.toString()).apply()
                Toast.makeText(this, "Folder berhasil dipilih", Toast.LENGTH_SHORT).show()
                showAssetManager()
            }
        }
    }

    private fun addHeader(title: String, subtitle: String) {
        content.addView(label(title, cream, 25f, true))
        content.addView(label(subtitle, muted, 13f))
        space(24)
    }

    private fun addMenuButton(text: String, message: String) {
        addMenuButton(text) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun addMenuButton(text: String, action: () -> Unit) {
        val button = Button(this).apply {
            this.text = text
            textSize = 14f
            letterSpacing = 0.08f
            setTextColor(cream)
            isAllCaps = false
            background = rounded(green, 14)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener { action() }
        }
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(54)
        ).apply { topMargin = dp(9) }
        content.addView(button, params)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(18))
        background = rounded(brown, 18)
    }

    private fun label(
        text: String,
        color: Int,
        size: Float,
        bold: Boolean = false
    ) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(0, dp(5), 0, dp(5))
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun space(height: Int) {
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
