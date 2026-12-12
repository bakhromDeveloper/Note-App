package uz.bakhrom.note.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import uz.bakhrom.note.R
import uz.bakhrom.note.data.local.room.db.NoteEntity
import uz.bakhrom.note.databinding.ActivityMainBinding
import uz.bakhrom.note.domain.repository.Repository
import uz.bakhrom.note.ui.adapter.NoteAdapter
import uz.bakhrom.note.utils.Constants.BUNDLE_NOTE_ID
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    @Inject
    lateinit var repository: Repository

    private val noteAdapter = NoteAdapter { note ->
        startActivity(Intent(this, NoteEditorActivity::class.java).putExtra(BUNDLE_NOTE_ID, note.noteId))
    }

    private var allNotes: List<NoteEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvNoteList.layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        binding.rvNoteList.adapter = noteAdapter

        binding.btnAddNote.setOnClickListener {
            startActivity(Intent(this, NoteEditorActivity::class.java))
        }
        binding.btnInfo.setOnClickListener {
            startActivity(Intent(this, InfoActivity::class.java))
        }
        binding.edtSearch.doAfterTextChanged { render() }
    }

    override fun onResume() {
        super.onResume()
        allNotes = repository.getAllNotes()
        render()
    }

    private fun render() = with(binding) {
        val query = edtSearch.text.toString().trim()
        val shown = if (query.isEmpty()) allNotes else allNotes.filter {
            it.noteTitle.contains(query, ignoreCase = true) || it.noteDesc.contains(query, ignoreCase = true)
        }
        val orderChanged = shown.map { it.noteId } != noteAdapter.currentList.map { it.noteId }
        noteAdapter.submitList(shown) {
            // A staggered grid keeps stale column offsets when rows are added or removed above
            // the fold, which leaves a gap at the top; re-measure and show the newest notes.
            if (orderChanged) {
                (rvNoteList.layoutManager as StaggeredGridLayoutManager).invalidateSpanAssignments()
                rvNoteList.scrollToPosition(0)
            }
        }

        tvCount.text = resources.getQuantityString(R.plurals.note_count, allNotes.size, allNotes.size)
        tvCount.isVisible = allNotes.isNotEmpty()
        searchBar.isVisible = allNotes.isNotEmpty()

        emptyState.isVisible = shown.isEmpty()
        if (allNotes.isEmpty()) {
            tvEmptyTitle.setText(R.string.empty_title)
            tvEmptyText.setText(R.string.empty_text)
        } else {
            tvEmptyTitle.setText(R.string.nothing_found_title)
            tvEmptyText.text = getString(R.string.nothing_found_text, query)
        }
    }
}
