package com.elderlyphone.app.ui.dialpad

import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.elderlyphone.app.ElderlyPhoneApplication
import com.elderlyphone.app.R
import com.elderlyphone.app.databinding.FragmentDialPadBinding

class DialPadFragment : Fragment() {

    private var _binding: FragmentDialPadBinding? = null
    private val binding get() = _binding!!
    private val enteredDigits = StringBuilder()
    private lateinit var voiceFeedback: com.elderlyphone.app.service.VoiceFeedbackManager
    private lateinit var phoneCallManager: com.elderlyphone.app.service.PhoneCallManager

    private val digits = arrayOf(
        '1', '2', '3',
        '4', '5', '6',
        '7', '8', '9',
        '*', '0', '#'
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDialPadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as ElderlyPhoneApplication
        voiceFeedback = app.voiceFeedback
        phoneCallManager = app.phoneCallManager

        buildDialPad()
        setupActionButtons()
    }

    private fun buildDialPad() {
        val grid = binding.gridDialPad
        val margin = resources.getDimensionPixelSize(R.dimen.dial_pad_spacing)

        for ((index, digit) in digits.withIndex()) {
            val button = createDialButton(digit)
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = 0
                columnSpec = GridLayout.spec(index % 3, 1f)
                rowSpec = GridLayout.spec(index / 3, 1f)
                setMargins(margin, margin, margin, margin)
            }
            grid.addView(button, params)
        }
    }

    private fun createDialButton(digit: Char): FrameLayout {
        val size = resources.getDimensionPixelSize(R.dimen.dial_button_size)
        return FrameLayout(requireContext()).apply {
            layoutParams = FrameLayout.LayoutParams(size, size)
            background = ContextCompat.getDrawable(context, R.drawable.bg_dial_button)
            isClickable = true
            isFocusable = true

            val textView = TextView(context).apply {
                text = digit.toString()
                setTextSize(TypedValue.COMPLEX_UNIT_PX, resources.getDimension(R.dimen.dial_button_text))
                setTextColor(ContextCompat.getColor(context, R.color.dial_button_text))
                gravity = Gravity.CENTER
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
            addView(textView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER })

            setOnClickListener {
                onDigitPressed(digit)
            }
        }
    }

    private fun onDigitPressed(digit: Char) {
        voiceFeedback.speakDigit(digit)
        enteredDigits.append(digit)
        updateDisplay()
    }

    private fun setupActionButtons() {
        binding.btnBack.setOnClickListener {
            // Go back to home
            parentFragmentManager.popBackStack()
            voiceFeedback.speakHome()
        }

        binding.btnDelete.setOnClickListener {
            if (enteredDigits.isNotEmpty()) {
                enteredDigits.deleteCharAt(enteredDigits.length - 1)
                updateDisplay()
                voiceFeedback.shortVibrate()
            }
        }

        binding.btnDelete.setOnLongClickListener {
            enteredDigits.clear()
            updateDisplay()
            voiceFeedback.shortVibrate()
            true
        }

        binding.btnCall.setOnClickListener {
            if (enteredDigits.isNotEmpty()) {
                phoneCallManager.call(enteredDigits.toString())
            }
        }
    }

    private fun updateDisplay() {
        val display = enteredDigits.toString()
        // Format with spaces for readability
        binding.tvDialDisplay.text = if (display.isNotEmpty()) {
            display.chunked(4).joinToString(" ")
        } else ""
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
