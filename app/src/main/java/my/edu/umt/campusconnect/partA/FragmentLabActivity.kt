package my.edu.umt.campusconnect.partA

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import my.edu.umt.campusconnect.R
import my.edu.umt.campusconnect.databinding.ActivityFragmentLabBinding

class FragmentLabActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityFragmentLabBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(
                    R.id.fcvHeader,
                    HeaderFragment.newInstance("Fragment communication lab")
                )
                .commit()
        }
    }
}
