package com.elderlyphone.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.elderlyphone.app.R
import com.elderlyphone.app.databinding.FragmentHomeBinding
import com.elderlyphone.app.ui.call.InCallActivity
import com.elderlyphone.app.ui.dialpad.DialPadFragment
import com.elderlyphone.app.ui.setup.SetupActivity

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: ContactGridAdapter
    private var emergencyLongPressHandler: Handler? = null
    private var emergencyLongPressRunnable: Runnable? = null
    private var emptyAreaLongPressHandler: Handler? = null
    private var emptyAreaLongPressRunnable: Runnable? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupContactGrid()
        setupEmergencyButton()
        setupBottomNav()
        setupEmptyAreaLongPress()
        observeViewModel()
    }

    private fun setupContactGrid() {
        adapter = ContactGridAdapter { contact ->
            viewModel.onContactTapped(contact)
        }
        binding.rvContacts.adapter = adapter
        binding.rvContacts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvContacts.setHasFixedSize(true)
    }

    private fun setupEmergencyButton() {
        binding.btnEmergency.setOnTouchListener { v, event ->
            when (event.action) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    emergencyLongPressHandler = Handler(Looper.getMainLooper())
                    emergencyLongPressRunnable = Runnable {
                        viewModel.onEmergencyLongPressed()
                    }
                    emergencyLongPressHandler?.postDelayed(
                        emergencyLongPressRunnable!!, 2000L
                    )
                    true
                }
                android.view.MotionEvent.ACTION_UP,
                android.view.MotionEvent.ACTION_CANCEL -> {
                    emergencyLongPressRunnable?.let {
                        emergencyLongPressHandler?.removeCallbacks(it)
                    }
                    emergencyLongPressHandler = null
                    emergencyLongPressRunnable = null
                    true
                }
                else -> false
            }
        }
    }

    private fun setupBottomNav() {
        binding.btnDialPad.setOnClickListener {
            viewModel.onDialPadClicked()
        }
        binding.btnAddContact.setOnClickListener {
            viewModel.onAddContactClicked()
        }
    }

    private fun setupEmptyAreaLongPress() {
        binding.rvContacts.setOnLongClickListener {
            emptyAreaLongPressHandler = Handler(Looper.getMainLooper())
            emptyAreaLongPressRunnable = Runnable {
                viewModel.onEmptyAreaLongPressed()
            }
            emptyAreaLongPressHandler?.postDelayed(
                emptyAreaLongPressRunnable!!, 5000L
            )
            true
        }
        binding.rvContacts.setOnTouchListener { _, event ->
            if (event.action == android.view.MotionEvent.ACTION_UP ||
                event.action == android.view.MotionEvent.ACTION_CANCEL
            ) {
                emptyAreaLongPressRunnable?.let {
                    emptyAreaLongPressHandler?.removeCallbacks(it)
                }
                emptyAreaLongPressHandler = null
                emptyAreaLongPressRunnable = null
            }
            false
        }
    }

    private fun observeViewModel() {
        viewModel.contacts.observe(viewLifecycleOwner) { contacts ->
            adapter.submitList(contacts)
            if (contacts.isEmpty()) {
                binding.tvEmptyHint.visibility = View.VISIBLE
                binding.rvContacts.visibility = View.GONE
            } else {
                binding.tvEmptyHint.visibility = View.GONE
                binding.rvContacts.visibility = View.VISIBLE
            }
        }

        viewModel.navigateToCall.observe(viewLifecycleOwner) { contact ->
            contact?.let {
                viewModel.resetNavigateToCall()
                val intent = Intent(requireContext(), InCallActivity::class.java).apply {
                    putExtra("phone_number", it.phoneNumber)
                    putExtra("tts_name", it.ttsName)
                    putExtra("photo_path", it.photoPath)
                    putExtra("contact_id", it.id)
                }
                startActivity(intent)
            }
        }

        viewModel.navigateToDialPad.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                viewModel.resetNavigateToDialPad()
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, DialPadFragment())
                    .addToBackStack(null)
                    .commitAllowingStateLoss()
            }
        }

        viewModel.navigateToAddContact.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                viewModel.resetNavigateToAddContact()
                val intent = Intent(requireContext(), SetupActivity::class.java)
                startActivity(intent)
            }
        }

        viewModel.navigateToSetup.observe(viewLifecycleOwner) { navigate ->
            if (navigate) {
                viewModel.resetNavigateToSetup()
                val intent = Intent(requireContext(), SetupActivity::class.java)
                startActivity(intent)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        emergencyLongPressRunnable?.let { emergencyLongPressHandler?.removeCallbacks(it) }
        emptyAreaLongPressRunnable?.let { emptyAreaLongPressHandler?.removeCallbacks(it) }
        emergencyLongPressHandler = null
        emptyAreaLongPressHandler = null
        _binding = null
    }
}
