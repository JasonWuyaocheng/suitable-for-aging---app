package com.elderlyphone.app.ui.setup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.elderlyphone.app.ElderlyPhoneApplication
import com.elderlyphone.app.R
import com.elderlyphone.app.data.model.Contact
import com.elderlyphone.app.databinding.ActivitySetupBinding
import java.io.File

class SetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetupBinding
    private val viewModel: SetupViewModel by lazy {
        ViewModelProvider(this)[SetupViewModel::class.java]
    }
    private lateinit var adapter: ContactListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }

        setupContactList()
        setupEmergencySettings()
        setupFab()

        if (intent.getBooleanExtra("add_new", false)) {
            openContactEdit(null)
        }
    }

    private fun setupContactList() {
        adapter = ContactListAdapter { contact -> openContactEdit(contact) }
        binding.rvContactList.adapter = adapter
        binding.rvContactList.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(this)

        viewModel.contacts.observe(this) { contacts ->
            adapter.submitList(contacts)
        }
    }

    private fun setupEmergencySettings() {
        val app = application as ElderlyPhoneApplication
        binding.etEmergencyNumber.setText(app.phoneCallManager.getEmergencyNumber())

        binding.btnSaveEmergency.setOnClickListener {
            val number = binding.etEmergencyNumber.text?.toString()?.trim() ?: ""
            if (number.isNotEmpty()) {
                app.phoneCallManager.setEmergencyNumber(number)
            }
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener { openContactEdit(null) }
    }

    private fun openContactEdit(contact: Contact?) {
        if (contact != null) {
            viewModel.startEditContact(contact)
        } else {
            viewModel.startNewContact()
        }
        binding.listContainer.visibility = View.GONE
        binding.editContainer.visibility = View.VISIBLE

        val fragment = ContactEditFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.edit_container, fragment)
            .commitAllowingStateLoss()
    }

    fun showContactList() {
        binding.listContainer.visibility = View.VISIBLE
        binding.editContainer.visibility = View.GONE
    }

    override fun onBackPressed() {
        if (binding.editContainer.visibility == View.VISIBLE) {
            showContactList()
        } else {
            super.onBackPressed()
        }
    }
}

private class ContactListAdapter(
    private val onItemClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactListAdapter.ViewHolder>() {

    private var contacts: List<Contact> = emptyList()

    fun submitList(list: List<Contact>) {
        contacts = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(contacts[position])
    }

    override fun getItemCount(): Int = contacts.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPhoto: ImageView = itemView.findViewById(R.id.iv_list_photo)
        private val tvName: TextView = itemView.findViewById(R.id.tv_list_name)
        private val tvPhone: TextView = itemView.findViewById(R.id.tv_list_phone)

        fun bind(contact: Contact) {
            tvName.text = contact.ttsName
            tvPhone.text = contact.phoneNumber
            val photoFile = File(contact.photoPath)
            ivPhoto.load(photoFile) {
                crossfade(200)
                placeholder(R.drawable.ic_person_placeholder)
                error(R.drawable.ic_person_placeholder)
                transformations(RoundedCornersTransformation(16f))
            }
            itemView.setOnClickListener { onItemClick(contact) }
        }
    }
}
