package my.edu.umt.campusconnect.partC

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import my.edu.umt.campusconnect.databinding.ActivityShortRangeBinding

class ShortRangeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShortRangeBinding

    private val askBluetooth = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showPaired()
        } else {
            binding.tvPaired.text = "Permission denied: cannot list paired devices"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShortRangeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pm = packageManager
        binding.tvFeatures.text = buildString {
            appendLine("Bluetooth: ${pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)}")
            appendLine("BLE: ${pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)}")
            appendLine("Wi-Fi Direct: ${pm.hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)}")
            appendLine("NFC: ${pm.hasSystemFeature(PackageManager.FEATURE_NFC)}")
        }

        binding.btnPaired.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                askBluetooth.launch(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                showPaired()
            }
        }

        binding.btnNfc.setOnClickListener {
            val nfc = NfcAdapter.getDefaultAdapter(this)
            binding.tvNfc.text = when {
                nfc == null -> "No NFC hardware"
                !nfc.isEnabled -> "NFC is switched off"
                else -> "NFC is on"
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun showPaired() {
        val adapter = (getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
        val list = adapter?.bondedDevices?.joinToString("\n") { "${it.name} (${it.address})" }
        binding.tvPaired.text = list?.ifEmpty { "No paired devices" } ?: "No Bluetooth adapter"
    }
}
