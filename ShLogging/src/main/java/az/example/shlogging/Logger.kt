package az.example.shlogging

import android.util.Log

object Logger {
    fun debug(message:String){
        Log.d("Logger", message)
    }
}