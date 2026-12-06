package com.reykunzz.harvestmoon

import androidx.activity.ComponentActivity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile

class MainActivity : ComponentActivity() {
    private val bg = Color.rgb(18, 22, 27)
    private val panel = Color.rgb(31, 38, 45)
    private val accent = Color.rgb(132, 190, 115)
    private val muted = Color.rgb(170, 181, 190)

    private var rootTree: DocumentFile? = null
    private var allAssets: List<AssetRow> = emptyList()
    private lateinit var listBox: LinearLayout
    private lateinit var status: TextView
    private lateinit var search: EditText
    private lateinit var category: Spinner

    private data class AssetRow(val name: String, val path: String, val size: Long, val group: String)

    private val folderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {}
            rootTree = DocumentFile.fromTreeUri(this, uri)
            status.text = "Folder dipilih: ${rootTree?.name ?: "Game data"}"
            scanAssets()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showExplorer()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun showExplorer() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(22), dp(18), dp(12))
        }

        val title = TextView(this).apply {
            text = "HARVEST MOON"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "SAVE THE HOMELAND  •  NATIVE ANDROID"
            textSize = 11f
            setTextColor(accent)
            setPadding(0, dp(3), 0, dp(18))
        }
        root.addView(subtitle)

        val scanButton = Button(this).apply {
            text = "PILIH FOLDER DATA GAME"
            setOnClickListener { folderPicker.launch(null) }
        }
        root.addView(scanButton, matchWrap())

        status = TextView(this).apply {
            text = "Belum ada folder yang dipilih."
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(2), dp(10), dp(2), dp(12))
        }
        root.addView(status)

        search = EditText(this).apply {
            hint = "Cari nama file..."
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(muted)
            setPadding(dp(12), 0, dp(12), 0)
            setBackgroundColor(panel)
            addTextChangedListener(SimpleTextWatcher { renderAssets() })
        }
        root.addView(search, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)))

        category = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("Semua kategori", "CGDATA", "SOUND", "MSG", "EVENT", "Lainnya")
            )
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    renderAssets()
                }
            }
        }
        root.addView(category, matchWrap())

        val countLabel = TextView(this).apply {
            text = "DAFTAR ASET"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accent)
            setPadding(0, dp(12), 0, dp(8))
        }
        root.addView(countLabel)

        val scroll = ScrollView(this)
        listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(listBox)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
        renderAssets()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun scanAssets() {
        val tree = rootTree ?: return
        val found = mutableListOf<AssetRow>()
        walk(tree, "", found)
        allAssets = found.sortedBy { it.path.lowercase() }
        status.text = "Pemindaian selesai: ${allAssets.size} file HDA ditemukan."
        renderAssets()
    }

    private fun walk(dir: DocumentFile, relative: String, out: MutableList<AssetRow>) {
        val children = try { dir.listFiles() } catch (_: Exception) { emptyArray() }
        for (child in children) {
            val name = child.name ?: continue
            val path = if (relative.isEmpty()) name else "$relative/$name"
            if (child.isDirectory) {
                walk(child, path, out)
            } else if (name.endsWith(".hda", ignoreCase = true)) {
                val group = path.substringBefore("/", "Lainnya").uppercase()
                    .let { if (it in listOf("CGDATA", "SOUND", "MSG", "EVENT")) it else "Lainnya" }
                out.add(AssetRow(name, path, child.length(), group))
            }
        }
    }

    private fun renderAssets() {
        if (!::listBox.isInitialized) return
        listBox.removeAllViews()
        val query = if (::search.isInitialized) search.text.toString().trim().lowercase() else ""
        val selected = if (::category.isInitialized) category.selectedItem?.toString() ?: "Semua kategori" else "Semua kategori"
        val filtered = allAssets.filter {
            (query.isEmpty() || it.name.lowercase().contains(query) || it.path.lowercase().contains(query)) &&
                (selected == "Semua kategori" || it.group.equals(selected, true))
        }

        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = if (allAssets.isEmpty()) "Belum ada aset. Pilih folder HM_Extracted untuk mulai memindai." else "Tidak ada file yang cocok."
                setTextColor(muted)
                textSize = 13f
                setPadding(dp(12), dp(20), dp(12), dp(20))
            }
            listBox.addView(empty)
            return
        }

        val summary = TextView(this).apply {
            text = "${filtered.size} / ${allAssets.size} aset"
            setTextColor(muted)
            textSize = 11f
            setPadding(dp(2), 0, 0, dp(8))
        }
        listBox.addView(summary)

        filtered.forEach { asset ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(13), dp(11), dp(13), dp(11))
                setBackgroundColor(panel)
            }
            val name = TextView(this).apply {
                text = asset.name
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
            }
            val detail = TextView(this).apply {
                text = "${asset.group}  •  ${formatSize(asset.size)}\n${asset.path}"
                textSize = 10f
                setTextColor(muted)
                setPadding(0, dp(5), 0, 0)
            }
            card.addView(name)
            card.addView(detail)
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.bottomMargin = dp(8)
            listBox.addView(card, params)
            card.setOnClickListener { showAssetInfo(asset) }
        }
    }



    private fun showAssetInfo(asset: AssetRow) {
        val file = asset.path.split('/').fold(rootTree) { current, part ->
            current?.findFile(part)
        }

        if (file == null) {
            AlertDialog.Builder(this)
                .setTitle("File tidak ditemukan")
                .setMessage(asset.path)
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val data = try {
            contentResolver.openInputStream(file.uri)?.use { input ->
                val buffer = ByteArray(256)
                var total = 0
                while (total < buffer.size) {
                    val count = input.read(buffer, total, buffer.size - total)
                    if (count <= 0) break
                    total += count
                }
                buffer.copyOf(total)
            } ?: byteArrayOf()
        } catch (e: Exception) {
            AlertDialog.Builder(this)
                .setTitle("Gagal membaca file")
                .setMessage(e.message ?: "Kesalahan tidak diketahui")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val hex = buildString {
            for (offset in data.indices step 16) {
                val end = minOf(offset + 16, data.size)
                val chunk = data.sliceArray(offset until end)

                val hexPart = chunk.joinToString(" ") {
                    "%02X".format(it.toInt() and 0xFF)
                }

                val asciiPart = chunk.joinToString("") {
                    val value = it.toInt() and 0xFF
                    if (value in 32..126) value.toChar().toString() else "."
                }

                append("%04X  %-47s  %s".format(offset, hexPart, asciiPart))
                append("\n")
            }
        }

        val littleEndian = buildString {
            append("OFFSET       HEX DWORD       UINT32       ANALISIS\n")
            append("---------------------------------------------------\n")

            for (offset in 0 until data.size step 4) {
                if (offset + 4 > data.size) break

                val b0 = data[offset].toLong() and 0xFF
                val b1 = data[offset + 1].toLong() and 0xFF
                val b2 = data[offset + 2].toLong() and 0xFF
                val b3 = data[offset + 3].toLong() and 0xFF

                val value = b0 or (b1 shl 8) or (b2 shl 16) or (b3 shl 24)
                val candidate = value >= 256L && value < asset.size

                append(
                    "%04X         %02X %02X %02X %02X     %-10d %s".format(
                        offset,
                        b0, b1, b2, b3,
                        value,
                        if (candidate) "<- kandidat offset" else ""
                    )
                )
                append("\n")
            }
        }

        val report = """
            HARVEST MOON - HDA ANALYSIS

            Nama: ${asset.name}
            Kategori: ${asset.group}
            Ukuran: ${asset.size} bytes
            Lokasi: ${asset.path}

            HEADER HEX (${data.size} BYTE)
            $hex

            ANALISIS UINT32 LITTLE ENDIAN
            $littleEndian

            CATATAN:
            Kandidat offset hanya berdasarkan nilai
            yang berada dalam rentang ukuran file.
            Belum membuktikan bahwa nilai tersebut
            benar-benar merupakan alamat data.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("HDA Analyzer - ${asset.name}")
            .setMessage(report)
            .setNeutralButton("SALIN LAPORAN") { _, _ ->
                val clipboard = getSystemService(
                    android.content.Context.CLIPBOARD_SERVICE
                ) as android.content.ClipboardManager

                clipboard.setPrimaryClip(
                    android.content.ClipData.newPlainText(
                        "HDA Analysis",
                        report
                    )
                )
            }
            .setPositiveButton("TUTUP", null)
            .show()
    }

    private fun formatSize(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0)
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0))
    }

    private class SimpleTextWatcher(val changed: () -> Unit) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed() }
        override fun afterTextChanged(s: android.text.Editable?) {}
    }
}
