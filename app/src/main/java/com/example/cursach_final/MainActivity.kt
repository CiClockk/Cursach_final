package com.example.cursach_final

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.cursach_final.databinding.ActivityMainBinding
import com.example.cursach_final.ui.dashboard.DashboardFragment
import com.example.cursach_final.ui.notifications.WaterNotification
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {
    private fun notification() {
        val name = "Water Reminder"
        val descriptionText = "Reminds to water the plant"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel("water_channel", name, importance).apply {
            description = descriptionText
        }

        val notificationManager: NotificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)



        notification()

        val navController = findNavController(R.id.nav_host_fragment_activity_main)
        binding.navView.setupWithNavController(navController)

        binding.fab.setOnClickListener {
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment_activity_main) as? NavHostFragment
            val currentFragment = navHostFragment
                ?.childFragmentManager
                ?.fragments
                ?.firstOrNull()

            if (currentFragment is DashboardFragment) {
                currentFragment.openAddCardFromFAB()
            }
        }
    }
}
