package my.edu.umt.campusconnect.partB

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Process
import android.util.Log

class CounterService : Service() {

    inner class LocalBinder : Binder() {
        fun getService(): CounterService = this@CounterService
    }

    private val binder = LocalBinder()
    private var counter = 0

    override fun onCreate() {
        super.onCreate()
        Log.d("LAB", "CounterService onCreate")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("LAB", "CounterService onStartCommand")
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder {
        Log.d("LAB", "CounterService onBind")
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d("LAB", "CounterService onUnbind")
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        Log.d("LAB", "CounterService onDestroy")
        super.onDestroy()
    }

    fun nextNumber(): Int = ++counter

    fun pid(): Int = Process.myPid()
}
