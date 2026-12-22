package com.example.knifebot

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.*
import android.widget.*

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private lateinit var panel: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var delayMs = 600L      // time between taps
    private var tapX = 0f
    private var tapY = 0f

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            TapService.instance?.tap(tapX, tapY)
            handler.postDelayed(this, delayMs)
        }
    }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val ch = NotificationChannel("kb", "Knife Bot", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        startForeground(1, Notification.Builder(this, "kb").setContentTitle("Knife Bot running")
            .setSmallIcon(android.R.drawable.ic_media_play).build())

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val dm = resources.displayMetrics
        tapX = dm.widthPixels / 2f      // default: tap the middle of the screen
        tapY = dm.heightPixels * 0.8f   // and low, where throw buttons usually are

        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val go = Button(this).apply { text = "GO" }
        go.setOnClickListener {
            running = !running
            go.text = if (running) "STOP" else "GO"
            if (running) handler.post(loop)
        }
        val menu = Button(this).apply { text = "MENU" }
        panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE
            setBackgroundColor(0xDD222222.toInt()); setPadding(20, 20, 20, 20) }
        menu.setOnClickListener {
            panel.visibility = if (panel.visibility == View.GONE) View.VISIBLE else View.GONE
        }

        val label = TextView(this).apply { setTextColor(0xFFFFFFFF.toInt()); text = "Tap delay: 600 ms" }
        val bar = SeekBar(this).apply { max = 1950; progress = 550 }
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, v: Int, u: Boolean) {
                delayMs = (v + 50).toLong(); label.text = "Tap delay: $delayMs ms"
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        panel.addView(label); panel.addView(bar)
        root.addView(go); root.addView(menu); root.addView(panel)

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 20; y = 200 }

        // drag the whole overlay by touching the GO button and moving
        go.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0; var sy = 0; var tx = 0f; var ty = 0f; var moved = false
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { sx = lp.x; sy = lp.y; tx = e.rawX; ty = e.rawY; moved = false }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (e.rawX - tx).toInt(); val dy = (e.rawY - ty).toInt()
                        if (Math.abs(dx) + Math.abs(dy) > 15) moved = true
                        if (moved) { lp.x = sx + dx; lp.y = sy + dy; wm.updateViewLayout(root, lp) }
                    }
                    MotionEvent.ACTION_UP -> if (!moved) v.performClick()
                }
                return true
            }
        })
        wm.addView(root, lp)
    }

    override fun onDestroy() {
        running = false
        if (::root.isInitialized) wm.removeView(root)
        super.onDestroy()
    }
}
