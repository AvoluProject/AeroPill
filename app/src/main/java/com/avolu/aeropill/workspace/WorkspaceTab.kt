package com.avolu.aeropill.workspace

enum class WorkspaceTab(val label: String, val glyph: String) {
    BROWSER("Web", "◉"),
    CALCULATOR("Hitung", "＋"),
    NOTES("Catatan", "▤"),
    TIME("Waktu", "◷"),
    CONVERTER("Konversi", "⇄"),
    CLIPBOARD("Klip", "▣"),
    TEXT_TOOLS("Teks", "T"),
    SETTINGS("Setelan", "⚙"),
    DIAGNOSTICS("Sistem", "⌁");

    companion object {
        fun fromName(value: String): WorkspaceTab = entries.firstOrNull { it.name == value } ?: BROWSER
    }
}
