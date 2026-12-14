package my.edu.umt.campusconnect.partC

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import my.edu.umt.campusconnect.databinding.ActivityWebSocketBinding
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

class WebSocketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWebSocketBinding
    private val client = OkHttpClient()
    private var socket: WebSocket? = null

    private val listener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            runOnUiThread {
                binding.tvStatus.text = "Status: connected"
                log("Connected")
            }
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            log("Received: $text")
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(1000, null)
            log("Closing: $code")
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            runOnUiThread {
                binding.tvStatus.text = "Status: closed"
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            runOnUiThread {
                binding.tvStatus.text = "Status: failed"
                log("Failure: ${t.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWebSocketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnConnect.setOnClickListener {
            val req = Request.Builder().url("wss://ws.postman-echo.com/raw").build()
            socket = client.newWebSocket(req, listener)
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString()
            if (socket?.send(text) == true) {
                log("Sent: $text")
            } else {
                log("Not connected")
            }
        }

        binding.btnDisconnect.setOnClickListener {
            socket?.close(1000, "bye")
        }
    }

    private fun log(line: String) {
        runOnUiThread {
            binding.tvLog.append("$line\n")
        }
    }

    override fun onStop() {
        super.onStop()
        socket?.close(1000, "screen hidden")
        socket = null
    }
}
