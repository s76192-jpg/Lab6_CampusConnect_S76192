package my.edu.umt.campusconnect.partA

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.io.Serializable

@Parcelize
data class Student(val name: String, val matric: String, val cgpa: Double) : Parcelable

data class StudentS(val name: String, val matric: String, val cgpa: Double) : Serializable

// StudentRepo
object StudentRepository {
    private val data = mapOf(
        1 to Student("Aina", "S12345", 3.65),
        2 to Student("Hakim", "S12346", 3.20)
    )
    fun find(id: Int): Student? = data[id]
}