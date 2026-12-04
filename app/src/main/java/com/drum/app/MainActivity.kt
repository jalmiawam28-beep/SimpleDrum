package com.drum.app

import android.graphics.Color
import android.os.Bundle
import android.widget.GridLayout
import androidx.appcompat.app.AppCompatActivity

/**
 * Tampilan utama: grid minimalis berisi 8 drum pad.
 * Setiap pad memutar suara sintetis sendiri lewat DrumSoundGenerator.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val grid = GridLayout(this).apply {
            rowCount = 4
            columnCount = 2
            setBackgroundColor(Color.parseColor("#121212"))
        }

        val pads = listOf(
            Triple("Kick", DrumSoundGenerator.DrumType.KICK, "#E53935"),
            Triple("Snare", DrumSoundGenerator.DrumType.SNARE, "#1E88E5"),
            Triple("Hi-Hat", DrumSoundGenerator.DrumType.HIHAT_CLOSED, "#43A047"),
            Triple("Hi-Hat Open", DrumSoundGenerator.DrumType.HIHAT_OPEN, "#00897B"),
            Triple("Tom Low", DrumSoundGenerator.DrumType.TOM_LOW, "#FB8C00"),
            Triple("Tom High", DrumSoundGenerator.DrumType.TOM_HIGH, "#FDD835"),
            Triple("Crash", DrumSoundGenerator.DrumType.CRASH, "#8E24AA"),
            Triple("Clap", DrumSoundGenerator.DrumType.CLAP, "#D81B60")
        )

        for ((label, type, colorHex) in pads) {
            val pad = DrumPadView(this, label, Color.parseColor(colorHex)) {
                DrumSoundGenerator.play(type)
            }
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(4, 4, 4, 4)
            }
            grid.addView(pad, params)
        }

        setContentView(grid)
    }
}
