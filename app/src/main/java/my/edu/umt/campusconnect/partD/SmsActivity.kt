package my.edu.umt.campusconnect.partD

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import my.edu.umt.campusconnect.databinding.ActivitySmsBinding

class SmsActivity : AppCompatActivity() {

    companion object {
        const val ACTION_SMS_SENT = "my.edu.umt.campusconnect.SMS_SENT"
    }

    private lateinit var binding: ActivitySmsBinding
    private var partsLeft = 0

    private val sentReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            partsLeft = (partsLeft - 1).coerceAtLeast(0)
            val result = if (resultCode == Activity.RESULT_OK) "Sent" else "Failed (code $resultCode)"
            binding.tvStatus.text = "$result. Parts left: $partsLeft"
        }
    }

    private val askSms = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sendDirect()
        } else {
            binding.tvStatus.text = "Permission denied. Use the SMS app option instead."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySmsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnApp.setOnClickListener {
            val number = binding.etNumber.text.toString().trim()
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).apply {
                putExtra("sms_body", binding.etMessage.text.toString())
            }
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                binding.tvStatus.text = "No SMS app available on this device"
            }
        }

        binding.btnPreview.setOnClickListener {
            val text = binding.etMessage.text.toString()
            val parts = smsManager().divideMessage(text)
            binding.tvStatus.text = "${text.length} characters = ${parts.size} SMS part(s)"
        }

        binding.btnDirect.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                sendDirect()
            } else {
                askSms.launch(Manifest.permission.SEND_SMS)
            }
        }
    }

    private fun smsManager(): SmsManager =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }

    @SuppressLint("MissingPermission")
    private fun sendDirect() {
        val number = binding.etNumber.text.toString().trim()
        val text = binding.etMessage.text.toString()
        if (number.isEmpty() || text.isBlank()) {
            binding.tvStatus.text = "Enter a number and a message"
            return
        }
        val mgr = smsManager()
        val parts = mgr.divideMessage(text)
        val sentIntent = PendingIntent.getBroadcast(
            this,
            0,
            Intent(ACTION_SMS_SENT).setPackage(packageName),
            PendingIntent.FLAG_IMMUTABLE
        )
        val intents = ArrayList(parts.map { sentIntent })
        partsLeft = parts.size
        mgr.sendMultipartTextMessage(number, null, parts, intents, null)
        binding.tvStatus.text = "Sending ${parts.size} part(s)..."
    }

    override fun onStart() {
        super.onStart()
        ContextCompat.registerReceiver(
            this,
            sentReceiver,
            IntentFilter(ACTION_SMS_SENT),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(sentReceiver)
    }
}
