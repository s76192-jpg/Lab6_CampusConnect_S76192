package my.edu.umt.campusconnect.partE

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import my.edu.umt.campusconnect.databinding.ActivityNotificationTargetBinding

class NotificationTargetActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_MSG = "extra_msg"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityNotificationTargetBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvMessage.text = intent.getStringExtra(EXTRA_MSG) ?: "No message"
        binding.btnDone.setOnClickListener { finish() }
    }
}
