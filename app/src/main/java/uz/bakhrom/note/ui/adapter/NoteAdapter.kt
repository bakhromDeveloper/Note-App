package uz.bakhrom.note.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import uz.bakhrom.note.R
import uz.bakhrom.note.data.local.room.db.NoteEntity
import uz.bakhrom.note.databinding.ItemNoteBinding

class NoteAdapter(
    private val onClick: (NoteEntity) -> Unit,
) : ListAdapter<NoteEntity, NoteAdapter.ViewHolder>(Diff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: NoteEntity) = with(binding) {
            tvTitle.text = item.noteTitle
            tvTitle.isVisible = item.noteTitle.isNotBlank()
            tvDesc.text = item.noteDesc.trim()
            tvDesc.isVisible = item.noteDesc.isNotBlank()
            tvData.text = item.noteTime
            // The colour depends only on the id, so a note keeps its colour for life.
            card.setCardBackgroundColor(
                ContextCompat.getColor(root.context, COLORS[Math.floorMod(item.noteId, COLORS.size)])
            )
            card.setOnClickListener { onClick(item) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<NoteEntity>() {
        override fun areItemsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem.noteId == newItem.noteId
        override fun areContentsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem == newItem
    }

    private companion object {
        val COLORS = intArrayOf(
            R.color.note_1, R.color.note_2, R.color.note_3,
            R.color.note_4, R.color.note_5, R.color.note_6,
        )
    }
}
