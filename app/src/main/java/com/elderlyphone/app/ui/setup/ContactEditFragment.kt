package com.elderlyphone.app.ui.setup

import android.content.res.ColorStateList
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import coil.load
import com.elderlyphone.app.ElderlyPhoneApplication
import com.elderlyphone.app.R
import com.elderlyphone.app.databinding.FragmentContactEditBinding
import com.elderlyphone.app.util.PermissionsHelper
import com.elderlyphone.app.util.PhotoUtils
import java.io.File

class ContactEditFragment : Fragment() {

    private var _binding: FragmentContactEditBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SetupViewModel by viewModels(ownerProducer = { requireActivity() })
    private var currentAudioPath: String? = null
    private var isRecording = false
    private val handler = Handler(Looper.getMainLooper())
    private var durationRunnable: Runnable? = null
    private var durationSeconds = 0

    private val pulseAnim: AlphaAnimation by lazy {
        AlphaAnimation(0.5f, 0.1f).apply {
            duration = 600
            repeatMode = Animation.REVERSE
            repeatCount = Animation.INFINITE
        }
    }

    private val takePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            val path = PhotoUtils.saveContactPhoto(requireContext(), it)
            viewModel.setPhotoPath(path)
            binding.ivPhoto.load(File(path)) {
                crossfade(200)
                placeholder(R.drawable.ic_person_placeholder)
            }
            binding.ivPhotoOverlay.visibility = View.GONE
        }
    }

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val path = PhotoUtils.saveContactPhotoFromUri(requireContext(), it)
            path?.let { p ->
                viewModel.setPhotoPath(p)
                binding.ivPhoto.load(File(p)) {
                    crossfade(200)
                    placeholder(R.drawable.ic_person_placeholder)
                }
                binding.ivPhotoOverlay.visibility = View.GONE
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as ElderlyPhoneApplication
        val audioRecorder = app.audioRecorder
        val audioPlayer = app.audioPlayer

        // Photo
        binding.btnTakePhoto.setOnClickListener {
            PermissionsHelper.requestSetupPermissions(requireActivity()) { takePhotoLauncher.launch(null) }
        }
        binding.cvPhoto.setOnLongClickListener {
            PermissionsHelper.requestSetupPermissions(requireActivity()) { pickPhotoLauncher.launch("image/*") }
            true
        }

        // Recording — tap the whole card
        binding.cvRecord.setOnClickListener {
            PermissionsHelper.requestAudioPermission(requireActivity()) {
                if (isRecording) stopRecording(audioRecorder, audioPlayer)
                else startRecording(audioRecorder, audioPlayer)
            }
        }

        // Play
        binding.btnPlayRecording.setOnClickListener {
            currentAudioPath?.let { audioPlayer.playFile(it) }
        }

        // Rerecord
        binding.btnRerecord.setOnClickListener {
            currentAudioPath?.let {
                audioRecorder.deleteRecording(it)
                currentAudioPath = null
                viewModel.setAudioPath(null)
            }
            showRecordIdle()
            PermissionsHelper.requestAudioPermission(requireActivity()) {
                startRecording(audioRecorder, audioPlayer)
            }
        }

        // Delete
        binding.btnDeleteRecording.setOnClickListener {
            audioRecorder.deleteRecording(currentAudioPath)
            currentAudioPath = null
            viewModel.setAudioPath(null)
            showRecordIdle()
        }

        // Save
        binding.btnSave.setOnClickListener {
            val phone = binding.etPhone.text?.toString()?.trim() ?: ""
            val ttsName = binding.etTtsName.text?.toString()?.trim() ?: ""

            if (phone.isEmpty()) {
                Toast.makeText(requireContext(), "请输入电话号码", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (ttsName.isEmpty()) {
                Toast.makeText(requireContext(), "请输入语音播报名", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (viewModel.getPhotoPath() == null) {
                Toast.makeText(requireContext(), "请拍照或长按照片选图片", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (viewModel.getAudioPath() == null) {
                Toast.makeText(requireContext(), "请录一段语音名", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.saveContact(
                phone = phone,
                ttsName = ttsName,
                isFrequent = binding.cbFrequent.isChecked
            )
        }

        // Delete contact
        binding.btnDelete.setOnClickListener { viewModel.deleteContact() }

        // Editing existing contact
        viewModel.editingContact.observe(viewLifecycleOwner) { contact ->
            contact?.let {
                binding.etPhone.setText(it.phoneNumber)
                binding.etTtsName.setText(it.ttsName)
                binding.cbFrequent.isChecked = it.isFrequent
                binding.btnDelete.visibility = View.VISIBLE

                val photoFile = File(it.photoPath)
                if (photoFile.exists()) {
                    binding.ivPhoto.load(photoFile) {
                        crossfade(200)
                        placeholder(R.drawable.ic_person_placeholder)
                    }
                    binding.ivPhotoOverlay.visibility = View.GONE
                }

                currentAudioPath = it.audioPath
                if (!it.audioPath.isNullOrEmpty() && File(it.audioPath).exists()) {
                    showRecordDone()
                }
            } ?: run {
                binding.btnDelete.visibility = View.GONE
            }
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                viewModel.resetSaved()
                Toast.makeText(requireContext(), "已保存", Toast.LENGTH_SHORT).show()
                (requireActivity() as? SetupActivity)?.showContactList()
            }
        }

        viewModel.deleted.observe(viewLifecycleOwner) { deleted ->
            if (deleted) {
                viewModel.resetDeleted()
                Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show()
                (requireActivity() as? SetupActivity)?.showContactList()
            }
        }
    }

    private fun startRecording(recorder: com.elderlyphone.app.util.AudioRecorder, player: com.elderlyphone.app.util.AudioPlayer) {
        try {
            player.stop()
            recorder.startRecording()
            isRecording = true
            binding.vRecordPulse.visibility = View.VISIBLE
            binding.vRecordPulse.startAnimation(pulseAnim)
            binding.ivRecordIcon.setImageResource(R.drawable.ic_mic)
            binding.ivRecordIcon.imageTintList = ColorStateList.valueOf(
                resources.getColor(R.color.end_call_red, null))
            binding.tvRecordHint.text = "正在录音..."
            binding.tvRecordHint.setTextColor(resources.getColor(R.color.end_call_red, null))
            binding.llRecordActions.visibility = View.GONE
            binding.tvRecordDuration.visibility = View.VISIBLE

            // Duration counter
            durationSeconds = 0
            binding.tvRecordDuration.text = "0:00"
            durationRunnable = object : Runnable {
                override fun run() {
                    durationSeconds++
                    if (durationSeconds >= 5) {
                        stopRecording(recorder, player)
                        return
                    }
                    val sec = durationSeconds % 60
                    binding.tvRecordDuration.text = "0:0$sec"
                    handler.postDelayed(this, 1000)
                }
            }
            handler.postDelayed(durationRunnable!!, 1000)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "录音失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun stopRecording(recorder: com.elderlyphone.app.util.AudioRecorder, player: com.elderlyphone.app.util.AudioPlayer) {
        durationRunnable?.let { handler.removeCallbacks(it) }
        isRecording = false

        binding.vRecordPulse.clearAnimation()
        binding.vRecordPulse.visibility = View.GONE
        binding.tvRecordDuration.visibility = View.GONE

        val path = recorder.stopRecording()
        currentAudioPath = path
        viewModel.setAudioPath(path)

        if (path != null) {
            showRecordDone()
            // Auto-play for confirmation
            handler.postDelayed({ player.playFile(path) }, 300)
        } else {
            showRecordIdle()
            binding.tvRecordHint.text = "录音太短，请重试"
        }
    }

    private fun showRecordIdle() {
        binding.vRecordPulse.clearAnimation()
        binding.vRecordPulse.visibility = View.GONE
        binding.ivRecordIcon.setImageResource(R.drawable.ic_mic)
        binding.ivRecordIcon.imageTintList = ColorStateList.valueOf(
            resources.getColor(R.color.primary, null))
        binding.tvRecordHint.text = "点按开始录音"
        binding.tvRecordHint.setTextColor(resources.getColor(R.color.text_secondary, null))
        binding.tvRecordDuration.visibility = View.GONE
        binding.llRecordActions.visibility = View.GONE
    }

    private fun showRecordDone() {
        binding.vRecordPulse.clearAnimation()
        binding.vRecordPulse.visibility = View.GONE
        binding.ivRecordIcon.setImageResource(R.drawable.ic_mic)
        binding.ivRecordIcon.imageTintList = ColorStateList.valueOf(
            resources.getColor(R.color.call_green, null))
        binding.tvRecordHint.text = "已录音"
        binding.tvRecordHint.setTextColor(resources.getColor(R.color.call_green, null))
        binding.tvRecordDuration.visibility = View.GONE
        binding.llRecordActions.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        durationRunnable?.let { handler.removeCallbacks(it) }
        _binding = null
    }
}
