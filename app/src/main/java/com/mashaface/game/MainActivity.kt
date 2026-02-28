package com.mashaface.game

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.animation.OvershootInterpolator
import android.view.animation.ScaleAnimation
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var makeupCanvas: MakeupCanvasView
    private lateinit var soundManager: SoundManager
    private lateinit var stageManager: StageManager

    private val toolButtons = mutableListOf<ImageView>()
    private val colorViews = mutableListOf<View>()

    private var selectedToolIndex = 0
    private var selectedColorIndex = 0

    // Stage tracking
    private var currentStageId = 0 // 0 = free play
    private val toolUsageCount = mutableMapOf<MakeupTool, Int>()
    private var totalStrokeCount = 0
    private var stageCompleted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupFullscreen()
        stageManager = StageManager(this)
        currentStageId = intent.getIntExtra("stage_id", 0)

        initViews()
        initSound()
        initTools()
        initColors()
        initActionButtons()
        updateStageHeader()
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

        // Set stroke listener for stage tracking
        makeupCanvas.onStrokeCompleted = { tool ->
            if (currentStageId > 0 && !stageCompleted) {
                toolUsageCount[tool] = (toolUsageCount[tool] ?: 0) + 1
                totalStrokeCount++
                checkStageCompletion()
            }
        }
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

        selectTool(0)
        makeupCanvas.currentTool = tools[0]
    }

    private fun selectTool(index: Int) {
        if (selectedToolIndex < toolButtons.size) {
            toolButtons[selectedToolIndex].setBackgroundResource(R.drawable.btn_tool)
        }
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

        selectColor(0)
        makeupCanvas.currentColor = colors[0]
    }

    private fun selectColor(index: Int) {
        val colors = MakeupTool.MAKEUP_COLORS

        if (selectedColorIndex < colorViews.size) {
            val prevDrawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colors[selectedColorIndex])
                setStroke(dpToPx(2), Color.parseColor("#FFB6C1"))
            }
            colorViews[selectedColorIndex].background = prevDrawable
        }

        selectedColorIndex = index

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
            // Reset stage tracking
            toolUsageCount.clear()
            totalStrokeCount = 0
            stageCompleted = false
        }
    }

    private fun updateStageHeader() {
        val stageHeader = findViewById<TextView>(R.id.stageHeaderText)
        if (currentStageId > 0) {
            val stage = StageManager.STAGES.find { it.id == currentStageId }
            if (stage != null) {
                stageHeader.text = getString(stage.titleRes)
                stageHeader.visibility = View.VISIBLE
            }
        } else {
            stageHeader.text = getString(R.string.free_play)
            stageHeader.visibility = View.VISIBLE
        }
    }

    private fun checkStageCompletion() {
        if (stageCompleted) return

        val stars = stageManager.checkCompletion(currentStageId, toolUsageCount, totalStrokeCount)
        if (stars > 0) {
            stageCompleted = true
            stageManager.completeStage(currentStageId, stars)
            showCompletionDialog(stars)
        }
    }

    private fun showCompletionDialog(stars: Int) {
        val stage = StageManager.STAGES.find { it.id == currentStageId } ?: return

        val starsText = buildString {
            for (i in 1..3) {
                append(if (i <= stars) "\u2605" else "\u2606")
            }
        }

        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(24), dpToPx(20), dpToPx(24), dpToPx(12))
        }

        val congrats = TextView(this).apply {
            text = getString(R.string.stage_complete_title)
            textSize = 24f
            setTextColor(Color.parseColor("#D4457A"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        dialogLayout.addView(congrats)

        val starsView = TextView(this).apply {
            text = starsText
            textSize = 40f
            setTextColor(Color.parseColor("#FFD700"))
            gravity = Gravity.CENTER
            setPadding(0, dpToPx(8), 0, dpToPx(8))
        }
        dialogLayout.addView(starsView)

        val desc = TextView(this).apply {
            text = getString(R.string.stage_complete_desc, getString(stage.titleRes))
            textSize = 16f
            setTextColor(Color.parseColor("#666666"))
            gravity = Gravity.CENTER
        }
        dialogLayout.addView(desc)

        AlertDialog.Builder(this)
            .setView(dialogLayout)
            .setPositiveButton(R.string.btn_next_stage) { _, _ ->
                finish()
            }
            .setNegativeButton(R.string.btn_keep_playing) { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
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

    override fun onDestroy() {
        soundManager.release()
        super.onDestroy()
    }
}
