package com.example.cursach_final.ui.notifications

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.cursach_final.R
import com.example.cursach_final.data.AppDatabase
import kotlinx.coroutines.launch

class NotificationFragment : Fragment() {

    private lateinit var beforeWatering: View
    private lateinit var afterWatering: View
    private lateinit var btnWater: Button
    private lateinit var btnHome: Button

    private var title: String = ""
    private var description: String = ""
    private var wateringInterval: Long = 0L // milliseconds
    private var lastWateringTime: Long = 0L
    private var imagePaths: ArrayList<String>? = null
    private var createdTime: Long = 0L
    private var cardId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            title = it.getString("title") ?: ""
            description = it.getString("description") ?: ""
            imagePaths = it.getStringArrayList("imagePaths")
            createdTime = it.getLong("createdTime", System.currentTimeMillis())
            cardId = it.getInt("cardId", -1)

            // lastWateringTime may be provided by caller (CardDetailFragment)
            lastWateringTime = it.getLong("lastWateringTime", 0L)

            // support two possible keys:
            // - "wateringInterval" (milliseconds, legacy/explicit)
            // - "wateringIntervalMinutes" (minutes, used in CardDetailFragment in your repo)
            wateringInterval = if (it.containsKey("wateringInterval")) {
                it.getLong("wateringInterval", 0L)
            } else if (it.containsKey("wateringIntervalMinutes")) {
                val mins = it.getLong("wateringIntervalMinutes", 0L)
                mins * 60L * 1000L
            } else {
                0L
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_notifications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        beforeWatering = view.findViewById(R.id.before_watering)
        afterWatering = view.findViewById(R.id.after_watering)
        btnWater = view.findViewById(R.id.btn_water)
        btnHome = view.findViewById(R.id.btn_home)

        val sharedPref = requireContext().getSharedPreferences("plants", Context.MODE_PRIVATE)

        lastWateringTime = sharedPref.getLong("${title}_lastWateringTime", lastWateringTime)

        val currentTime = System.currentTimeMillis()
        val nextWateringTimeLocal = lastWateringTime + wateringInterval
        val needsWatering = currentTime >= nextWateringTimeLocal

        if (needsWatering) {
            beforeWatering.visibility = View.VISIBLE
            afterWatering.visibility = View.GONE
        } else {
            beforeWatering.visibility = View.GONE
            afterWatering.visibility = View.VISIBLE
        }

        btnWater.setOnClickListener {
            val now = System.currentTimeMillis()
            val nextTime = now + wateringInterval

            sharedPref.edit()
                .putLong("${title}_lastWateringTime", now)
                .putLong("${title}_nextWateringTime", nextTime)
                .apply()

            if (cardId != -1) {
                lifecycleScope.launch {
                    try {
                        AppDatabase.getDatabase(requireContext()).cardDao().updateNextWateringTime(
                            cardId,
                            nextTime
                        )
                        Log.d("NotificationFragment", "БД обновлена крч nextWateringTime=$nextTime for cardId=$cardId")
                    } catch (e: Exception) {
                        Log.e("NotificationFragment", "Не получилось обновить( nextWateringTime", e)
                    }
                }
            } else {
                Log.w("NotificationFragment", "нету cardId")
            }

            lastWateringTime = now
            beforeWatering.visibility = View.GONE
            afterWatering.visibility = View.VISIBLE
        }

        btnHome.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("cardId", cardId)
                putString("title", title)
                putString("description", description)
                putStringArrayList("imagePaths", imagePaths)
                putLong("createdTime", createdTime)
                putLong("wateringInterval", wateringInterval)
                putLong("lastWateringTime", lastWateringTime)
            }

            findNavController().navigate(
                R.id.action_notification_to_dashboard,
                bundle
            )
        }

        activity?.findViewById<View>(R.id.navView)?.visibility = View.GONE
        activity?.findViewById<View>(R.id.fab)?.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        activity?.findViewById<View>(R.id.navView)?.visibility = View.VISIBLE
        activity?.findViewById<View>(R.id.fab)?.visibility = View.VISIBLE
    }
}
