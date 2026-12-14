package my.edu.umt.campusconnect.partA

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import my.edu.umt.campusconnect.databinding.ActivityExplicitSenderBinding

class ExplicitSenderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityExplicitSenderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSend.setOnClickListener {
            val intent = Intent(this, ExplicitReceiverActivity::class.java)
            // Step 4 version:
            // intent.putExtra(ExplicitReceiverActivity.EXTRA_NAME, binding.etName.text.toString())
            // intent.putExtra(ExplicitReceiverActivity.EXTRA_YEAR, 2)

            // Step 7 Bundle version:
            val extras = Bundle().apply {
                putString(ExplicitReceiverActivity.EXTRA_NAME, binding.etName.text.toString())
                putInt(ExplicitReceiverActivity.EXTRA_YEAR, 2)
            }
            intent.putExtras(extras)
            startActivity(intent)
        }
    }
}