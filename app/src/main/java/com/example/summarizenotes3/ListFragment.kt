package com.example.summarizenotes3

import android.os.Bundle
import android.view.*
import android.widget.PopupMenu
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.summarizenotes3.databinding.FragmentListBinding
import java.text.SimpleDateFormat
import java.util.*

// Flow collection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class ListFragment : Fragment() {

    interface OnNoteAction {
        fun onCreateNewNote()
        fun onEditNote(id: Long)
    }

    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val vm: NotesViewModel by activityViewModels()

    private val adapter by lazy { NotesAdapter(
        onClick = { (activity as? OnNoteAction)?.onEditNote(it.id) },
        onLong = { v, n -> showMenu(v, n) }
    )}

    private var accessible = false
    fun onAccessibleToggled(on: Boolean) { accessible = on }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentListBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        b.rvNotes.adapter = adapter

        // Collect active notes
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.notesActive.collect { list -> adapter.submitList(list) }
            }
        }

        b.fabAdd.setOnClickListener { (activity as? OnNoteAction)?.onCreateNewNote() }
    }

    private fun showMenu(anchor: View, note: Note) {
        val pm = PopupMenu(requireContext(), anchor)
        pm.menu.add("Edit")
        pm.menu.add(if (note.pinned) "Unpin" else "Pin")
        pm.menu.add("Move to Bin") // soft delete
        pm.setOnMenuItemClickListener {
            when (it.title) {
                "Edit" -> (activity as? OnNoteAction)?.onEditNote(note.id)
                "Pin" -> vm.saveNote(note.id, note.title, note.content, true)
                "Unpin" -> vm.saveNote(note.id, note.title, note.content, false)
                "Move to Bin" -> vm.softDelete(note.id)
            }
            true
        }
        pm.show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }

    // Adapter
    private class NoteDiff : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(o: Note, n: Note) = o.id == n.id
        override fun areContentsTheSame(o: Note, n: Note) = o == n
    }
    private inner class NotesAdapter(
        val onClick: (Note) -> Unit,
        val onLong: (View, Note) -> Unit
    ) : ListAdapter<Note, NotesAdapter.VH>(NoteDiff()) {

        inner class VH(v: View) : RecyclerView.ViewHolder(v) {
            val title: TextView = v.findViewById(R.id.tvTitle)
            val snippet: TextView = v.findViewById(R.id.tvSnippet)
            val meta: TextView = v.findViewById(R.id.tvMeta)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = layoutInflater.inflate(R.layout.item_note, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(h: VH, pos: Int) {
            val item = getItem(pos)
            h.title.text = if (item.pinned) "📌 ${item.title}" else item.title
            h.snippet.text = item.content.take(120).replace("\n", " ")
            val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
            h.meta.text = "Updated: ${sdf.format(Date(item.updatedAt))}"
            h.itemView.setOnClickListener { onClick(item) }
            h.itemView.setOnLongClickListener { onLong(it, item); true }
        }
    }
}
