package com.example.summarizenotes3

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.summarizenotes3.databinding.FragmentSettingsBinding

// Flow collection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _b: FragmentSettingsBinding? = null
    private val b get() = _b!!
    private val vm: NotesViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentSettingsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Collect current settings
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    vm.accessible.collect { on ->
                        if (b.swAccessible.isPressed.not()) b.swAccessible.isChecked = on
                        applyPreview()
                    }
                }
                launch {
                    vm.summaryTextSp.collect { sp ->
                        if (!b.seekTextSize.isPressed) {
                            b.seekTextSize.progress = sp - 12 // 12..24 -> 0..12
                            applyPreview()
                        }
                    }
                }
            }
        }

        b.swAccessible.setOnCheckedChangeListener { _, isChecked ->
            vm.setAccessible(isChecked)
        }

        b.seekTextSize.max = 12 // maps to 12sp..24sp
        b.seekTextSize.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val sp = 12 + progress
                vm.setSummaryTextSp(sp)
                applyPreview()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun applyPreview() {
        val sp = vm.summaryTextSp.value ?: 14
        val a11y = vm.accessible.value ?: false
        b.tvPreview.textSize = sp.toFloat()
        b.tvPreview.setLineSpacing(if (a11y) 6f else 2f, 1f)
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
}
