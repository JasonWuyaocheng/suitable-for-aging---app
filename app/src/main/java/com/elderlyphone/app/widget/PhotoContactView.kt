package com.elderlyphone.app.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import coil.load
import coil.transform.RoundedCornersTransformation
import com.elderlyphone.app.R
import com.elderlyphone.app.data.model.Contact
import java.io.File

class PhotoContactView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    init {
        LayoutInflater.from(context).inflate(R.layout.item_contact_grid, this, true)
        minimumWidth = resources.getDimensionPixelSize(R.dimen.min_touch_target)
        minimumHeight = resources.getDimensionPixelSize(R.dimen.min_touch_target)
    }

    fun bind(contact: Contact) {
        contentDescription = contact.ttsName
        val imageView = findViewById<android.widget.ImageView>(R.id.iv_contact_photo)
        val photoFile = File(contact.photoPath)
        imageView.load(photoFile) {
            crossfade(300)
            placeholder(R.drawable.ic_person_placeholder)
            error(R.drawable.ic_person_placeholder)
            transformations(RoundedCornersTransformation(24f))
        }
    }
}
