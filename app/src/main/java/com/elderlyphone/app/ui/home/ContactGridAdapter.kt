package com.elderlyphone.app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elderlyphone.app.data.model.Contact
import com.elderlyphone.app.widget.PhotoContactView

class ContactGridAdapter(
    private val onContactClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactGridAdapter.ViewHolder>() {

    private var contacts: List<Contact> = emptyList()

    fun submitList(list: List<Contact>) {
        contacts = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = PhotoContactView(parent.context)
        view.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val contact = contacts[position]
        holder.view.bind(contact)
        holder.view.setOnClickListener { onContactClick(contact) }
    }

    override fun getItemCount(): Int = contacts.size

    class ViewHolder(val view: PhotoContactView) : RecyclerView.ViewHolder(view)
}
