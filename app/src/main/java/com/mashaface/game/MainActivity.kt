package com.mashaface.game

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.animation.AnimationUtils
import android.view.animation.OvershootInterpolator
import android.view.animation.ScaleAnimation
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : AppCompatActivity() {

    private lateinit var makeupCanvas: MakeupCanvasView
    private lateinit var soundManager: SoundManager

    private lateinit var adViewTop: AdView
    private lateinit var adViewMiddle: AdView
    private lateinit var adViewBottom: AdView

    private val toolButtons = mutableListOf<ImageView>()
    private val colorViews = mutableListOf<View>()

    private var selectedToolIndex = 0
    private var selectedColorIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupFullscreen()
        initViews()
        initSound()
        initTools()
        initColors()
        initActionButtons()
        initAds()
    }

    private fun setupFullscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )
        }
    }

    private fun initViews() {
        makeupCanvas = findViewById(R.id.makeupCanvasView)

        adViewTop = findViewById(R.id.adViewTop)
        adViewMiddle = findViewById(R.id.adViewMiddle)
        adViewBottom = findViewById(R.id.adViewBottom)
    }

    private fun initSound() {
        soundManager = SoundManager(this)
        soundManager.initialize()
        makeupCanvas.soundManager = soundManager
    }

    private fun initTools() {
        val toolIds = listOf(
            R.id.btnLipstick,
            R.id.btnBlush,
            R.id.btnEyeshadow,
            R.id.btnEyeliner,
            R.id.btnStickers,
            R.id.btnEraser
        )
        val tools = MakeupTool.entries

        for ((index, id) in toolIds.withIndex()) {
            val btn = findViewById<ImageView>(id)
            toolButtons.add(btn)

            btn.setOnClickListener {
                selectTool(index)
                makeupCanvas.currentTool = tools[index]
                animateBounce(btn)
            }
        }

        // Default selection
        selectTool(0)
        makeupCanvas.currentTool = tools[0]
    }

    private fun selectTool(index: Int) {
        // Deselect previous
        if (selectedToolIndex < toolButtons.size) {
            toolButtons[selectedToolIndex].setBackgroundResource(R.drawable.btn_tool)
        }
        // Select new
        selectedToolIndex = index
        if (index < toolButtons.size) {
            toolButtons[index].setBackgroundResource(R.drawable.btn_tool_selected)
        }
    }

    private fun initColors() {
        val colorIds = listOf(
            R.id.colorRed, R.id.colorPink, R.id.colorOrange,
            R.id.colorPurple, R.id.colorBlue, R.id.colorGreen,
            R.id.colorGold, R.id.colorMagenta, R.id.colorBrown,
            R.id.colorBlack
        )
        val colors = MakeupTool.MAKEUP_COLORS

        for ((index, id) in colorIds.withIndex()) {
            val view = findViewById<View>(id)
            colorViews.add(view)

            // Set the background color
            val drawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colors[index])
                setStroke(dpToPx(2), Color.parseColor("#FFB6C1"))
            }
            view.background = drawable

            view.setOnClickListener {
                selectColor(index)
                makeupCanvas.currentColor = colors[index]
            }
        }

        // Default: first color selected
        selectColor(0)
        makeupCanvas.currentColor = colors[0]
    }

    private fun selectColor(index: Int) {
        val colors = MakeupTool.MAKEUP_COLORS

        // Reset previous selection border
        if (selectedColorIndex < colorViews.size) {
            val prevDrawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colors[selectedColorIndex])
                setStroke(dpToPx(2), Color.parseColor("#FFB6C1"))
            }
            colorViews[selectedColorIndex].background = prevDrawable
        }

        selectedColorIndex = index

        // Highlight new selection with white thick border
        if (index < colorViews.size) {
            val drawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colors[index])
                setStroke(dpToPx(3), Color.WHITE)
            }
            colorViews[index].background = drawable
            animateBounce(colorViews[index])
        }
    }

    private fun initActionButtons() {
        findViewById<View>(R.id.btnUndo).setOnClickListener {
            makeupCanvas.undo()
            animateBounce(it)
        }

        findViewById<View>(R.id.btnReset).setOnClickListener {
            makeupCanvas.reset()
            animateBounce(it)
        }
    }

    private fun initAds() {
        Thread {
            MobileAds.initialize(this) {}
        }.start()

        val adRequest = AdRequest.Builder().build()
        adViewTop.loadAd(adRequest)
        adViewMiddle.loadAd(adRequest)
        adViewBottom.loadAd(adRequest)
    }

    private fun animateBounce(view: View) {
        val anim = ScaleAnimation(
            1f, 1.2f, 1f, 1.2f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 150
            repeatMode = ScaleAnimation.REVERSE
            repeatCount = 1
            interpolator = OvershootInterpolator()
        }
        view.startAnimation(anim)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onPause() {
        adViewTop.pause()
        adViewMiddle.pause()
        adViewBottom.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adViewTop.resume()
        adViewMiddle.resume()
        adViewBottom.resume()
    }

    override fun onDestroy() {
        adViewTop.destroy()
        adViewMiddle.destroy()
        adViewBottom.destroy()
        soundManager.release()
        super.onDestroy()
    }
}
