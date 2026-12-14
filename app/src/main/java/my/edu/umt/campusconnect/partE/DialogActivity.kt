package my.edu.umt.campusconnect.partE

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import my.edu.umt.campusconnect.R
import my.edu.umt.campusconnect.databinding.ActivityDialogBinding
import java.util.Calendar

class DialogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDialogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDialogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportFragmentManager.setFragmentResultListener("confirm_request", this) { _, b ->
            binding.tvResult.text = "Submitted: ${b.getBoolean("answer")}"
        }

        binding.btnConfirm.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Delete entry?")
                .setMessage("This action cannot be undone.")
                .setNegativeButton("Cancel") { _, _ -> binding.tvResult.text = "Cancelled" }
                .setPositiveButton("Delete") { _, _ -> binding.tvResult.text = "Deleted" }
                .show()
        }

        binding.btnSingle.setOnClickListener {
            val cities = arrayOf("Kuala Nerus", "Kuala Terengganu", "Chukai", "Besut")
            var chosen = 0
            MaterialAlertDialogBuilder(this)
                .setTitle("Pick campus")
                .setSingleChoiceItems(cities, chosen) { _, which -> chosen = which }
                .setPositiveButton("OK") { _, _ -> binding.tvResult.text = cities[chosen] }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnMulti.setOnClickListener {
            val subjects = arrayOf("Kotlin", "UI", "Network", "Storage")
            val checked = booleanArrayOf(true, false, false, false)
            MaterialAlertDialogBuilder(this)
                .setTitle("Topics to revise")
                .setMultiChoiceItems(subjects, checked) { _, which, isChecked ->
                    checked[which] = isChecked
                }
                .setPositiveButton("OK") { _, _ ->
                    val picked = subjects.filterIndexed { i, _ -> checked[i] }
                    binding.tvResult.text = picked.joinToString()
                }
                .show()
        }

        binding.btnInput.setOnClickListener {
            val view = layoutInflater.inflate(R.layout.dialog_input, null)
            val et = view.findViewById<EditText>(R.id.etInput)
            MaterialAlertDialogBuilder(this)
                .setTitle("Nickname")
                .setView(view)
                .setPositiveButton("Save") { _, _ ->
                    binding.tvResult.text = "Saved: ${et.text}"
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, y, m, d -> binding.tvResult.text = "%04d-%02d-%02d".format(y, m + 1, d) },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.btnTime.setOnClickListener {
            val c = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, h, min -> binding.tvResult.text = "%02d:%02d".format(h, min) },
                c.get(Calendar.HOUR_OF_DAY),
                c.get(Calendar.MINUTE),
                true
            ).show()
        }

        binding.btnFragment.setOnClickListener {
            ConfirmDialogFragment().show(supportFragmentManager, "confirm")
        }
    }
}
