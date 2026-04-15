package edu.temple.myapplication

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.Button
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private  var timerBinder: TimerService.TimerBinder? = null
    var isConnected = false;

    private lateinit var textView: TextView

    private  val defaultValue = 100

    private val handler = Handler(Looper.getMainLooper()) {
        msg ->
        textView.text = msg.what.toString()
        true
    }

    private val serviceConnection = object : ServiceConnection{
        override fun onServiceConnected(p0: ComponentName?, p1: IBinder?) {
            timerBinder = p1 as TimerService.TimerBinder
            timerBinder?.setHandler(handler)
            isConnected = true;
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            timerBinder = null
            isConnected = false;
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textView = findViewById(R.id.textView)

        bindService(Intent(this, TimerService::class.java), serviceConnection, BIND_AUTO_CREATE)

        findViewById<Button>(R.id.startButton).setOnClickListener {
            if(isConnected) {
                val savedValue = timerBinder?.getSavedValue() ?: -1
                val startValue = if (savedValue != -1) savedValue else defaultValue
                timerBinder?.start(startValue)
            }
        }
        
        findViewById<Button>(R.id.stopButton).setOnClickListener {
            if(isConnected){
                timerBinder?.pause()
            }
        }


    }
    override fun onDestroy(){
        if(isConnected){
            unbindService(serviceConnection)
            isConnected = false
        }
        super.onDestroy()
    }

    override fun onStop() {
        super.onStop()
        if(isConnected){
            unbindService(serviceConnection)
        }
        isConnected = false
    }
}