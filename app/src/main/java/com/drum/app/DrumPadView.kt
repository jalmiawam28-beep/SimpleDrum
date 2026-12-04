package com.drum.app

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.TextView

/**
 * Satu tombol drum pad: warna solid minimalis, animasi tekan sederhana,
 * dan label nama drum-nya.
 */
class DrumPadView(context: Context, label: String, private val color: Int, private val onHit: () -> Unit) :
    FrameLayout(context) {

    init {
        setBackgroundColor(color)
        val tv = TextView(context).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
            isAllCaps = true
        }
        addView(tv, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                alpha = 0.55f
                onHit()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                alpha = 1.0f
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
