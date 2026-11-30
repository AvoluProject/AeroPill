package com.avolu.aeropill.miniapps.notes

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.avolu.aeropill.data.Note
import com.avolu.aeropill.data.NotesRepository
import com.avolu.aeropill.ui.UiKit
import com.avolu.aeropill.workspace.MiniAppScreen

class NotesScreen(private val context: Context, private val repository: NotesRepository) : MiniAppScreen {
    private val handler = Handler(Looper.getMainLooper())
    private val titleInput = UiKit.input(context, "Judul catatan")
    private val bodyInput = UiKit.input(context, "Tulis ide, daftar, atau pengingat...", true)
    private val list = UiKit.column(context)
    private var selectedId: String? = null
    private var saveTask: Runnable? = null
    private var loading = false
    override val view: View = buildView()

    init {
        installAutoSave()
        loadInitial()
    }

    private fun buildView(): View {
        val root = UiKit.column(context, 2)
        val header = UiKit.row(context)
        header.addView(UiKit.title(context, "Catatan pribadi"), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.button(context, "+ Baru", true) { newNote() }, LinearLayout.LayoutParams(-2, UiKit.dp(context, 40)))
        root.addView(header)
        root.addView(UiKit.text(context, "Disimpan otomatis di perangkat ini.", 12f, UiKit.MUTED))
        root.addView(titleInput, LinearLayout.LayoutParams(-1, UiKit.dp(context, 48)).apply { topMargin = UiKit.dp(context, 12) })
        root.addView(bodyInput, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = UiKit.dp(context, 8) })
        val actions = UiKit.row(context)
        actions.addView(UiKit.button(context, "Simpan", true) { saveNow() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 42), 1f))
        actions.addView(UiKit.button(context, "Hapus", false) { deleteCurrent() }, LinearLayout.LayoutParams(0, UiKit.dp(context, 42), 1f).apply { leftMargin = UiKit.dp(context, 8) })
        root.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { topMargin = UiKit.dp(context, 8) })
        root.addView(UiKit.text(context, "DAFTAR CATATAN", 10f, UiKit.MUTED, true).apply {
            setPadding(0, UiKit.dp(context, 17), 0, UiKit.dp(context, 7))
        })
        val listScroll = UiKit.scroll(context, list)
        root.addView(listScroll, LinearLayout.LayoutParams(-1, UiKit.dp(context, 120)))
        return root
    }

    private fun installAutoSave() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!loading && selectedId != null) scheduleSave()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        }
        titleInput.addTextChangedListener(watcher)
        bodyInput.addTextChangedListener(watcher)
    }

    private fun loadInitial() {
        val notes = repository.all()
        if (notes.isNotEmpty()) select(notes.first()) else newNote()
        refreshList()
    }

    private fun newNote() {
        saveNow()
        val note = repository.create()
        select(note)
        refreshList()
    }

    private fun select(note: Note) {
        loading = true
        selectedId = note.id
        titleInput.setText(note.title)
        bodyInput.setText(note.body)
        loading = false
    }

    private fun scheduleSave() {
        saveTask?.let(handler::removeCallbacks)
        val task = Runnable { saveNow() }
        saveTask = task
        handler.postDelayed(task, 500L)
    }

    private fun saveNow() {
        val id = selectedId ?: return
        saveTask?.let(handler::removeCallbacks)
        saveTask = null
        val title = titleInput.text.toString().ifBlank { "Tanpa judul" }
        repository.save(Note(id, title, bodyInput.text.toString(), System.currentTimeMillis()))
        refreshList()
    }

    private fun deleteCurrent() {
        val id = selectedId ?: return
        // Cancel a pending autosave first, otherwise it could recreate the deleted note.
        saveTask?.let(handler::removeCallbacks)
        saveTask = null
        repository.delete(id)
        val next = repository.all().firstOrNull()
        if (next != null) select(next) else {
            selectedId = null
            newNote()
            return
        }
        refreshList()
        Toast.makeText(context, "Catatan dihapus", Toast.LENGTH_SHORT).show()
    }

    private fun refreshList() {
        list.removeAllViews()
        repository.all().forEach { note ->
            val item = UiKit.text(context, "${if (note.id == selectedId) "●  " else "○  "}${note.title.ifBlank { "Tanpa judul" }}", 12f, if (note.id == selectedId) UiKit.accent(context) else UiKit.WHITE)
            item.setPadding(UiKit.dp(context, 10), UiKit.dp(context, 9), UiKit.dp(context, 10), UiKit.dp(context, 9))
            item.background = UiKit.rounded(UiKit.CHIP, 10, context = context)
            item.setOnClickListener { saveNow(); select(note); refreshList() }
            list.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = UiKit.dp(context, 5) })
        }
    }

    override fun onHidden() = saveNow()

    override fun onDestroy() {
        saveNow()
        saveTask?.let(handler::removeCallbacks)
    }
}
