package my.edu.umt.campusconnect.partE

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import my.edu.umt.campusconnect.databinding.ActivityNotificationBinding

class NotificationActivity : AppCompatActivity() {

    companion object {
        const val CH_UPDATES = "updates"
        const val CH_URGENT = "urgent"
    }

    private lateinit var binding: ActivityNotificationBinding
    private var pendingChannel = CH_UPDATES
    private var nextId = 1

    private val askPost = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            send(pendingChannel)
        } else {
            Snackbar.make(binding.root, "Notifications are off for this app.", Snackbar.LENGTH_LONG)
                .setAction("Settings") { openNotificationSettings() }
                .show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        createChannels()

        binding.btnDefault.setOnClickListener { notifyOn(CH_UPDATES) }
        binding.btnUrgent.setOnClickListener { notifyOn(CH_URGENT) }
    }

    private fun createChannels() {
        val mgr = getSystemService(NotificationManager::class.java)
        mgr.createNotificationChannel(
            NotificationChannel(CH_UPDATES, "Updates", NotificationManager.IMPORTANCE_DEFAULT)
        )
        mgr.createNotificationChannel(
            NotificationChannel(CH_URGENT, "Urgent", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    private fun notifyOn(channelId: String) {
        pendingChannel = channelId
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            askPost.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            send(channelId)
        }
    }

    @SuppressLint("MissingPermission")
    private fun send(channelId: String) {
        val openIntent = Intent(this, NotificationTargetActivity::class.java).apply {
            putExtra(NotificationTargetActivity.EXTRA_MSG, "Opened from channel: $channelId")
        }
        val pi = PendingIntent.getActivity(
            this,
            nextId,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("CampusConnect ($channelId)")
            .setContentText("Tap to open target screen")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(this).notify(nextId++, notification)
    }

    private fun openNotificationSettings() {
        startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        })
    }
}
