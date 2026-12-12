package com.phantomguard

import android.app.Activity
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.ImageView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EvidenceGalleryActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 28)
            setBackgroundColor(0xFF101116.toInt())
        }
        val title = TextView(this).apply {
            text = "SAVED EVIDENCE"
            textSize = 22f
            setTextColor(0xFFFF4357.toInt())
            setPadding(0, 0, 0, 16)
        }
        column.addView(title)

        val photos = IncidentStore.readPhotos(this)
        if (photos.isEmpty()) {
            column.addView(TextView(this).apply {
                text = "No evidence photos yet. Open the front camera from PhantomGuard and capture a photo."
                textSize = 15f
                setTextColor(0xFFE6E6EA.toInt())
            })
        } else {
            val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault())
            photos.forEach { photo ->
                val file = java.io.File(photo.path)
                val metadata = TextView(this).apply {
                    text = formatter.format(Date(photo.timestamp))
                    textSize = 13f
                    setTextColor(0xFFB9BBC5.toInt())
                    setPadding(0, 12, 0, 6)
                }
                column.addView(metadata)
                if (file.exists()) {
                    val image = ImageView(this).apply {
                        setImageBitmap(BitmapFactory.decodeFile(file.absolutePath))
                        adjustViewBounds = true
                        scaleType = ImageView.ScaleType.FIT_CENTER
                        maxHeight = (resources.displayMetrics.density * 360).toInt()
                    }
                    column.addView(image, ViewGroup.LayoutParams(-1, -2))
                } else {
                    column.addView(TextView(this).apply {
                        text = "Photo file is no longer available."
                        setTextColor(0xFFFF6575.toInt())
                    })
                }
            }
        }

        scroll.addView(column)
        setContentView(scroll)
    }
}
