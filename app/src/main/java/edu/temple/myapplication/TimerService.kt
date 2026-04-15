package edu.temple.myapplication

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.util.Log
import androidx.core.content.edit

@Suppress("ControlFlowWithEmptyBody")
class TimerService : Service() {

    private var isRunning = false

    private var timerHandler : Handler? = null

    lateinit var t: TimerThread

    private var paused = false

    private val preferences by lazy {
        getSharedPreferences("timmer_pref", Context.MODE_PRIVATE)
    }

    private var currValue = 0

    inner class TimerBinder : Binder() {

        // Check if Timer is already running


        // Start a new timer
        fun start(startValue: Int){

            if (!isRunning){
                paused = false
                currValue = startValue
                t= TimerThread(startValue)
                t.start()
                isRunning = true
            }
        }

        // Receive updates from Service
        fun setHandler(handler: Handler) {
            timerHandler = handler
        }

        // Stop a currently running timer
        fun stop() {
            if (::t.isInitialized) {
                t.interrupt()
            }
            isRunning = false
            paused = false
            preferences.edit { remove("paused_value") }
        }

        // Pause a running timer
        fun pause() {
            if(::t.isInitialized && isRunning){
                paused = true
                preferences.edit { putInt("paused_value", currValue) }
                t.interrupt() // Interrupt the thread so it stops
                isRunning = false
            }
        }

        fun getSavedValue(): Int{
            return preferences.getInt("paused_value", -1)
        }

    }

    override fun onCreate() {
        super.onCreate()

        Log.d("TimerService status", "Created")
    }

    override fun onBind(intent: Intent): IBinder {
        return TimerBinder()
    }


    inner class TimerThread(private val startValue: Int) : Thread() {

        override fun run() {
            try {
                for (i in startValue downTo 0)  {
                    Log.d("Countdown", i.toString())
                    currValue = i
                    timerHandler?.sendEmptyMessage(i)

                    sleep(1000)
                }
                isRunning = false
                paused = false
                preferences.edit { remove("paused_value")}
            } catch (e: InterruptedException) {
                Log.d("Timer interrupted", e.toString())
                // If we interrupted it but NOT for a pause (e.g. stop or unbind-clear),
                // the isRunning/paused state is handled by the caller.
            } finally {
                isRunning = false
            }
        }

    }

    override fun onUnbind(intent: Intent?): Boolean {
       if(!paused){
           preferences.edit { remove("paused_value") }
       }
        if(::t.isInitialized && isRunning){
            t.interrupt()
            isRunning = false
        }
        return true
    }

    override fun onDestroy() {
        super.onDestroy()

        Log.d("TimerService status", "Destroyed")
    }
}