package com.example.cursach_final.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.cursach_final.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class CardDetailFragment : Fragment() {

    private fun formatTimestamp(timestamp: Long): String {
        if (timestamp == 0L) return "не задан"
        val sdf = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_card_detail, container, false)

        val cardId = arguments?.getInt("cardId") ?: -1
        val title = arguments?.getString("title") ?: "Без названия"
        val description = arguments?.getString("description") ?: "Нет описания"
        val imagePaths = arguments?.getStringArrayList("imagePaths") ?: arrayListOf()
        val createdTime = arguments?.getLong("createdTime") ?: System.currentTimeMillis()
        val wateringIntervalMinutes = arguments?.getLong("wateringIntervalMinutes") ?: 0L
        var lastWateringTime = arguments?.getLong("lastWateringTime") ?: createdTime

        val sharedPref = requireContext().getSharedPreferences("plants", Context.MODE_PRIVATE)
        lastWateringTime = sharedPref.getLong("${title}_lastWateringTime", lastWateringTime)

        var nextWateringTime = 0L

        if (wateringIntervalMinutes > 0) {
            nextWateringTime = lastWateringTime + wateringIntervalMinutes * 60 * 1000
        }

        val titleTextViewTop = view.findViewById<TextView>(R.id.detailTitle)
        val titleTextViewMain = view.findViewById<TextView>(R.id.infoTitle)
        val descriptionTextView = view.findViewById<TextView>(R.id.infoMain)
        val createdDateTextView = view.findViewById<TextView>(R.id.createdDate)
        val wateringDateTextView = view.findViewById<TextView>(R.id.wateringDate)
        val lastWateredTextView = view.findViewById<TextView>(R.id.waterredTime)
        val backButton = view.findViewById<ImageButton>(R.id.backButton)
        val wateringButton = view.findViewById<ImageButton>(R.id.wateringButton)
        val imageCarousel = view.findViewById<ViewPager2>(R.id.imageCarousel)
        val mainImageView = view.findViewById<ImageView>(R.id.detailImage)
        val copyImageView = view.findViewById<ImageView>(R.id.detailImage_copy)

        titleTextViewTop.text = title
        titleTextViewMain.text = title
        descriptionTextView.text = description
        createdDateTextView.text = "Создано: ${formatTimestamp(createdTime)}"
        lastWateredTextView.text = "Полито: ${formatTimestamp(lastWateringTime)}"
        wateringDateTextView.text = "Следующий полив: ${formatTimestamp(nextWateringTime)}"

        if (imagePaths.isNotEmpty()) {
            Glide.with(this).load(File(imagePaths[0])).into(mainImageView)
            Glide.with(this).load(File(imagePaths[0])).into(copyImageView)
            val carouselImages =
                if (imagePaths.size > 1) imagePaths.subList(1, imagePaths.size) else imagePaths
            imageCarousel.adapter = ImageCarouselAdapter(carouselImages)
        } else {
            Glide.with(this).load(R.drawable.plant_1).into(mainImageView)
            Glide.with(this).load(R.drawable.plant_1).into(copyImageView)
            imageCarousel.adapter = ImageCarouselAdapter(
                listOf("android.resource://${requireContext().packageName}/${R.drawable.plant_1}")
            )
        }

        wateringButton.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("cardId", cardId)
                putString("title", title)
                putString("description", description)
                putStringArrayList("imagePaths", imagePaths)
                putLong("createdTime", createdTime)
                putLong("wateringIntervalMinutes", wateringIntervalMinutes)
                putLong("lastWateringTime", lastWateringTime)
                putLong("nextWateringTime", nextWateringTime)
            }
            findNavController().navigate(R.id.navigation_notifications, bundle)
        }

        (imageCarousel.getChildAt(0) as? RecyclerView)?.apply {
            clipToPadding = false
            clipChildren = false
        }

        backButton.setOnClickListener { findNavController().popBackStack() }

        Log.d("CardDetailFragment", "imagePaths: $imagePaths")
        return view
    }
}
