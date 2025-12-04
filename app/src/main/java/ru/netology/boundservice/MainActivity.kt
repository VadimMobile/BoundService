package ru.netology.boundservice

import android.app.Service
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Binder
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    private lateinit var mService: LocalService
    private var mBound: Boolean = false
    private lateinit var number: EditText
    private lateinit var square: Button
    private val tag = "MainActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        number = findViewById(R.id.number)
        square = findViewById(R.id.square)
        squaringNumber()
    }
    fun squaringNumber() {
        square.setOnClickListener {
            val text = number.text.toString()

            if (text.isEmpty()) {
                Toast.makeText(
                    this,
                    "Введите число",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            val value = text.toInt()

            if (mBound) {
                val result = mService.squareNumber(value)
                number.setText(result.toString())
            }
        }
    }

    private val mConnection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as LocalService.LocalBinder
            mService = binder.getService()
            mBound = true
        }

        override fun onServiceDisconnected(className: ComponentName) {
            Log.e(tag, "onServiceDisconnected")
            mBound = false
        }
    }

    override fun onStart() {
        super.onStart()
        Intent(this, LocalService::class.java).also { intent ->
            bindService(intent, mConnection,BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        if (mBound) {
            unbindService(mConnection)
            mBound = false
        }
    }
}

class LocalService : Service() {
    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): LocalService = this@LocalService
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    fun squareNumber(value: Int): Int {
        return value * value
    }
}

