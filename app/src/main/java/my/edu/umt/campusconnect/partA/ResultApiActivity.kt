package my.edu.umt.campusconnect.partA

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import my.edu.umt.campusconnect.databinding.ActivityResultApiBinding

class ResultApiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResultApiBinding

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                binding.imgPreview.setImageURI(uri)
                binding.tvInfo.text = "Picked: $uri"
            } else {
                binding.tvInfo.text = "No image chosen"
            }
        }

    private val takePhoto =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
            if (bmp != null) {
                binding.imgPreview.setImageBitmap(bmp)
                binding.tvInfo.text = "Photo taken (${bmp.width}x${bmp.height})"
            } else {
                binding.tvInfo.text = "No photo taken"
            }
        }

    private val askChoice =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
            binding.tvInfo.text = if (r.resultCode == RESULT_OK) {
                "Choice: ${r.data?.getStringExtra(ChoiceActivity.EXTRA_CHOICE)}"
            } else {
                "Cancelled"
            }
        }

    private val askLocation =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            binding.tvInfo.text = if (granted) "Permission granted" else "Permission denied"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultApiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPick.setOnClickListener { pickImage.launch("image/*") }
        binding.btnPhoto.setOnClickListener { takePhoto.launch(null) }
        binding.btnAsk.setOnClickListener {
            askChoice.launch(Intent(this, ChoiceActivity::class.java))
        }
        binding.btnPermission.setOnClickListener {
            askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }
}
