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

class BinFragment : Fragment() {

    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val vm: NotesViewModel by activityViewModels()

    private val adapter by lazy { BinAdapter(
        onLong = { v, n -> showMenu(v, n) }
    )}

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentListBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.rvNotes.layoutManager = LinearLayoutManager(requireContext())
        b.rvNotes.adapter = adapter
        b.fabAdd.hide() // no add in bin

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.notesDeleted.collect { list -> adapter.submitList(list) }
            }
        }
    }

    private fun showMenu(anchor: View, note: Note) {
        val pm = PopupMenu(requireContext(), anchor)
        pm.menu.add("Restore")
        pm.menu.add("Delete permanently")
        pm.setOnMenuItemClickListener {
            when (it.title) {
                "Restore" -> vm.restore(note.id)
                "Delete permanently" -> vm.purge(note)
            }
            true
        }
        pm.show()
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }

    // Adapter (reuses item_note layout)
    private class NoteDiff : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(o: Note, n: Note) = o.id == n.id
        override fun areContentsTheSame(o: Note, n: Note) = o == n
    }
    private inner class BinAdapter(
        val onLong: (View, Note) -> Unit
    ) : ListAdapter<Note, BinAdapter.VH>(NoteDiff()) {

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
            h.title.text = "🗑 ${item.title}"
            h.snippet.text = item.content.take(120).replace("\n", " ")
            val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
            val whenDel = item.deletedAt?.let { sdf.format(Date(it)) } ?: "-"
            h.meta.text = "Deleted: $whenDel"
            h.itemView.setOnLongClickListener { onLong(it, item); true }
            h.itemView.setOnClickListener { /* ignore taps in bin */ }
        }
    }
}
