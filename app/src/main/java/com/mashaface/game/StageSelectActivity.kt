package com.mashaface.game

import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.animation.OvershootInterpolator
import android.view.animation.ScaleAnimation
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class StageSelectActivity : AppCompatActivity() {

    private lateinit var stageManager: StageManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupFullscreen()

        stageManager = StageManager(this)

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            val gradientDrawable = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#FFF0F5"),
                    Color.parseColor("#FFE0F0"),
                    Color.parseColor("#E8D0F5"),
                    Color.parseColor("#D5C0F0")
                )
            )
            background = gradientDrawable
            setPadding(dpToPx(16), dpToPx(24), dpToPx(16), dpToPx(24))
        }

        // Title
        val titleText = TextView(this).apply {
            text = getString(R.string.stages_title)
            textSize = 32f
            setTextColor(Color.parseColor("#D4457A"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dpToPx(8), 0, dpToPx(24))
            // Add shadow
            setShadowLayer(4f, 2f, 2f, Color.parseColor("#40000000"))
        }
        rootLayout.addView(titleText, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // Stage cards
        for (stage in StageManager.STAGES) {
            val card = createStageCard(stage)
            val cardParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dpToPx(16), dpToPx(8), dpToPx(16), dpToPx(8))
            }
            rootLayout.addView(card, cardParams)
        }

        // Free play button
        val freePlayBtn = createFreePlayButton()
        val freePlayParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.CENTER
            topMargin = dpToPx(20)
        }
        rootLayout.addView(freePlayBtn, freePlayParams)

        setContentView(rootLayout)
    }

    override fun onRestart() {
        super.onRestart()
        // Refresh stage cards when returning from gameplay
        val intent = intent
        finish()
        startActivity(intent)
        overridePendingTransition(0, 0)
    }

    private fun createStageCard(stage: StageManager.Stage): View {
        val isUnlocked = stageManager.isStageUnlocked(stage.id)
        val isCompleted = stageManager.isStageCompleted(stage.id)
        val stars = stageManager.getStageStars(stage.id)

        val cardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14))

            // Card background
            val bgDrawable = GradientDrawable().apply {
                cornerRadius = dpToPx(20).toFloat()
                if (isUnlocked) {
                    if (isCompleted) {
                        setColor(Color.parseColor("#FFF0E6"))
                        setStroke(dpToPx(3), Color.parseColor("#FFD700"))
                    } else {
                        setColor(Color.parseColor("#FFFFFF"))
                        setStroke(dpToPx(2), Color.parseColor("#FFB6C1"))
                    }
                } else {
                    setColor(Color.parseColor("#F0F0F0"))
                    setStroke(dpToPx(2), Color.parseColor("#CCCCCC"))
                }
            }
            background = bgDrawable
            elevation = if (isUnlocked) dpToPx(4).toFloat() else dpToPx(1).toFloat()

            if (isUnlocked) {
                setOnClickListener {
                    animateBounce(it)
                    it.postDelayed({
                        launchStage(stage.id)
                    }, 200)
                }
            }
            isClickable = isUnlocked
            isFocusable = isUnlocked
            alpha = if (isUnlocked) 1.0f else 0.6f
        }

        // Stage number circle
        val numberCircle = FrameLayout(this).apply {
            val circleDrawable = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                if (isCompleted) {
                    setColor(Color.parseColor("#FFD700"))
                } else if (isUnlocked) {
                    setColor(Color.parseColor("#FF69B4"))
                } else {
                    setColor(Color.parseColor("#BBBBBB"))
                }
            }
            background = circleDrawable
        }
        val numberText = TextView(this).apply {
            text = if (isUnlocked) "${stage.id}" else "?"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        numberCircle.addView(numberText, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val circleParams = LinearLayout.LayoutParams(dpToPx(48), dpToPx(48)).apply {
            marginEnd = dpToPx(14)
        }
        cardLayout.addView(numberCircle, circleParams)

        // Text content
        val textLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val titleView = TextView(this).apply {
            text = getString(stage.titleRes)
            textSize = 18f
            setTextColor(if (isUnlocked) Color.parseColor("#333333") else Color.parseColor("#999999"))
            typeface = Typeface.DEFAULT_BOLD
        }
        textLayout.addView(titleView)

        val descView = TextView(this).apply {
            text = getString(stage.descriptionRes)
            textSize = 13f
            setTextColor(if (isUnlocked) Color.parseColor("#666666") else Color.parseColor("#AAAAAA"))
        }
        textLayout.addView(descView)

        // Stars row
        if (isCompleted && stars > 0) {
            val starsLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dpToPx(4), 0, 0)
            }
            for (i in 1..3) {
                val starView = TextView(this).apply {
                    text = if (i <= stars) "\u2605" else "\u2606"
                    textSize = 18f
                    setTextColor(if (i <= stars) Color.parseColor("#FFD700") else Color.parseColor("#CCCCCC"))
                }
                starsLayout.addView(starView)
            }
            textLayout.addView(starsLayout)
        }

        val textParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        cardLayout.addView(textLayout, textParams)

        // Lock icon or checkmark
        if (!isUnlocked) {
            val lockText = TextView(this).apply {
                text = "\uD83D\uDD12"
                textSize = 24f
            }
            cardLayout.addView(lockText)
        } else if (isCompleted) {
            val checkText = TextView(this).apply {
                text = "\u2714"
                textSize = 24f
                setTextColor(Color.parseColor("#4CAF50"))
            }
            cardLayout.addView(checkText)
        }

        return cardLayout
    }

    private fun createFreePlayButton(): View {
        val button = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dpToPx(28), dpToPx(14), dpToPx(28), dpToPx(14))
            val bgDrawable = GradientDrawable().apply {
                cornerRadius = dpToPx(28).toFloat()
                setColor(Color.parseColor("#FF69B4"))
            }
            background = bgDrawable
            elevation = dpToPx(6).toFloat()

            setOnClickListener {
                animateBounce(it)
                it.postDelayed({
                    launchFreePlay()
                }, 200)
            }
        }

        val text = TextView(this).apply {
            this.text = getString(R.string.free_play)
            textSize = 18f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        button.addView(text)

        return button
    }

    private fun launchStage(stageId: Int) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("stage_id", stageId)
        }
        startActivity(intent)
    }

    private fun launchFreePlay() {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("stage_id", 0) // 0 = free play
        }
        startActivity(intent)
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

    private fun animateBounce(view: View) {
        val anim = ScaleAnimation(
            1f, 1.08f, 1f, 1.08f,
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
}
