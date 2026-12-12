package uz.bakhrom.note.ui.screens

import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import uz.bakhrom.note.R
import uz.bakhrom.note.data.local.room.db.NoteEntity
import uz.bakhrom.note.databinding.ActivityNoteEditorBinding
import uz.bakhrom.note.domain.repository.Repository
import uz.bakhrom.note.utils.Constants.BUNDLE_NOTE_ID
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * Creates a note (no id in the intent) or edits an existing one. Leaving the screen —
 * with Save, the back arrow or the system back gesture — saves the changes.
 */
@AndroidEntryPoint
class NoteEditorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteEditorBinding

    @Inject
    lateinit var repository: Repository

    /** The note being edited, or null for a new one. */
    private var original: NoteEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteEditorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val noteId = intent.getIntExtra(BUNDLE_NOTE_ID, 0)
        original = if (noteId != 0) repository.getNote(noteId) else null

        val note = original
        if (note != null) {
            binding.tvDate.text = getString(R.string.edited_at, note.noteTime)
            if (savedInstanceState == null) {
                binding.edtTitle.setText(note.noteTitle)
                binding.edtDesc.setText(note.noteDesc)
            }
        } else {
            binding.tvDate.setText(R.string.new_note)
            binding.edtTitle.requestFocus()
            window.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE or WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
            )
        }
        binding.btnDelete.isVisible = note != null

        binding.btnBack.setOnClickListener { saveAndClose() }
        binding.btnSave.setOnClickListener { saveAndClose() }
        binding.btnDelete.setOnClickListener { confirmDelete() }
        onBackPressedDispatcher.addCallback(this) { saveAndClose() }
    }

    private fun saveAndClose() {
        val title = binding.edtTitle.text.toString().trim()
        val desc = binding.edtDesc.text.toString().trimEnd()
        val note = original
        when {
            title.isEmpty() && desc.isBlank() ->
                Toast.makeText(this, R.string.empty_note_not_saved, Toast.LENGTH_SHORT).show()

            note == null ->
                repository.saveNote(NoteEntity(0, title, desc, now()))

            title != note.noteTitle || desc != note.noteDesc ->
                repository.updateNote(note.copy(noteTitle = title, noteDesc = desc, noteTime = now()))
        }
        finish()
    }

    private fun confirmDelete() {
        val note = original ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_question)
            .setMessage(R.string.delete_warning)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                repository.deleteNote(note)
                finish()
            }
            .show()
    }

    private fun now(): String = SimpleDateFormat("dd MMM, yyyy - HH:mm", Locale.getDefault()).format(Date())
}
