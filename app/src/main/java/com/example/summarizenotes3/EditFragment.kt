package com.example.summarizenotes3

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.summarizenotes3.databinding.FragmentEditBinding
import com.google.android.material.snackbar.Snackbar

// Flow + lifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class EditFragment : Fragment() {

    private var _b: FragmentEditBinding? = null
    private val b get() = _b!!
    private val vm: NotesViewModel by activityViewModels()

    private var editingId: Long? = null
    private var readStart: Long? = null
    private var accessible = false

    companion object {
        fun newInstance(id: Long?): EditFragment = EditFragment().apply {
            arguments = Bundle().apply { if (id != null) putLong("id", id) }
        }
    }

    fun onAccessibleToggled(on: Boolean) { accessible = on; applyAccessibleStyle() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentEditBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val id = arguments?.getLong("id", -1L) ?: -1L
        if (id > 0) {
            vm.getNote(id) { note ->
                if (note != null) {
                    editingId = note.id
                    b.etTitle.setText(note.title)
                    b.etContent.setText(note.content)
                    b.cbPinned.isChecked = note.pinned
                }
            }
        }

        b.btnBack.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }

        b.btnSave.setOnClickListener {
            val title = b.etTitle.text?.toString()?.trim().orEmpty()
            val content = b.etContent.text?.toString()?.trim().orEmpty()
            if (title.isBlank() || content.isBlank()) {
                Snackbar.make(b.root, "Please enter title and content", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            vm.saveNote(editingId, title, content, b.cbPinned.isChecked)
            Snackbar.make(b.root, if (editingId == null) "Note saved" else "Note updated", Snackbar.LENGTH_SHORT).show()
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        b.btnSummarize.setOnClickListener {
            val text = b.etContent.text?.toString()?.trim().orEmpty()
            if (text.length < 30) {
                Snackbar.make(b.root, "Add ≥ 30 characters to summarize", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            b.tvSummary.text = TextRankSummarizer.summarize(text, maxSentences = 5)
            applyAccessibleStyle()
        }

        b.btnStartRead.setOnClickListener {
            readStart = System.currentTimeMillis()
            Snackbar.make(b.root, "Timer started", Snackbar.LENGTH_SHORT).show()
        }
        b.btnStopRead.setOnClickListener {
            val start = readStart
            val nid = editingId
            if (start != null && nid != null) {
                val dur = System.currentTimeMillis() - start
                vm.logRead(noteId = nid, a11y = accessible, durMs = dur)
                Snackbar.make(b.root, "Logged ${dur/1000.0}s", Snackbar.LENGTH_SHORT).show()
                readStart = null
            } else {
                Snackbar.make(b.root, "Open a note and start timer first", Snackbar.LENGTH_SHORT).show()
            }
        }

        // Collect settings and apply style live
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Accessible mode
                launch {
                    vm.accessible.collect { on ->
                        accessible = on
                        applyAccessibleStyle()
                    }
                }
                // Summary text size (SP)
                launch {
                    vm.summaryTextSp.collect {
                        applyAccessibleStyle()
                    }
                }
            }
        }
    }

    private fun applyAccessibleStyle() {
        val a11y = vm.accessible.value ?: false
        val sp = vm.summaryTextSp.value ?: 14
        b.tvSummary.textSize = sp.toFloat()
        b.tvSummary.setLineSpacing(if (a11y) 6f else 2f, 1f)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _b = null
    }
}
