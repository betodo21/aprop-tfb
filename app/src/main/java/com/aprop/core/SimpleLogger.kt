package com.aprop.core

import android.util.Log

object SimpleLogger {
    private const val TAG = "ApropLog"
    fun d(msg: String) = Log.d(TAG, msg)
    fun e(msg: String, t: Throwable? = null) = Log.e(TAG, msg, t)
}
