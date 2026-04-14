package edu.temple.myapplication

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.IBinder
import android.view.Menu
import android.view.MenuItem
import android.widget.Button

class MainActivity : AppCompatActivity() {

    lateinit var timerBinder: TimerService.TimerBinder
    var isConnected = false;

    val serviceConnection = object : ServiceConnection{
        override fun onServiceConnected(p0: ComponentName?, p1: IBinder?) {
            timerBinder = p1 as TimerService.TimerBinder
            isConnected = true;
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            isConnected = false;
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindService(Intent(this, TimerService::class.java), serviceConnection, BIND_AUTO_CREATE)

        findViewById<Button>(R.id.startButton).setOnClickListener {
            if(!isConnected) return@setOnClickListener
            if(!timerBinder.isRunning && !timerBinder.paused){
                timerBinder.start(10)
                findViewById<Button>(R.id.startButton).text = "Pause"
            } else if (timerBinder.isRunning){
                timerBinder.pause()
                findViewById<Button>(R.id.startButton).text = "Un Pause"
            } else if (timerBinder.paused){
                timerBinder.pause()
                findViewById<Button>(R.id.startButton).text = "pause"
            }
        }
        
        findViewById<Button>(R.id.stopButton).setOnClickListener {
            if(isConnected) timerBinder.stop()
        }


    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu, menu)

        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem) = when(item.itemId){
            R.id.action_Start -> {
                if(!timerBinder.isRunning && !timerBinder.paused){
                    timerBinder.start(10)
                    findViewById<Button>(R.id.startButton).text = "Pause"
                } else if (timerBinder.isRunning){
                    timerBinder.pause()
                    findViewById<Button>(R.id.startButton).text = "Un Pause"
                } else if (timerBinder.paused){
                    timerBinder.pause()
                    findViewById<Button>(R.id.startButton).text = "pause"
                }

                true}
            R.id.action_Stop -> {

                if(isConnected) timerBinder.stop()
                true}
            else -> false
        }



    override fun onDestroy(){
        unbindService(serviceConnection)
        super.onDestroy()

    }
}