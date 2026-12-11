package com.example.codebloom.ui.quiz

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.codebloom.R
import com.google.android.material.card.MaterialCardView

enum class QuizOptionState { DEFAULT, CORRECT, WRONG }

/** Reusable A–D answer option with a separate letter badge and answer label. */
class QuizOptionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MaterialCardView(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Int) = (value * density).toInt()

    private val keyBadge = TextView(context).apply {
        gravity = Gravity.CENTER
        textSize = 14f
        typeface = Typeface.DEFAULT_BOLD
        includeFontPadding = false
        layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
    }

    private val answerLabel = TextView(context).apply {
        textSize = 14f
        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = dp(12)
        }
    }

    init {
        radius = dp(14).toFloat()
        strokeWidth = dp(1)
        cardElevation = 0f
        isClickable = true
        isFocusable = true
        rippleColor = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_border))

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            addView(keyBadge)
            addView(answerLabel)
        }
        addView(content, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))
        bindOption("", "", QuizOptionState.DEFAULT, enabled = true)
    }

    fun bindOption(key: String, answer: String, state: QuizOptionState, enabled: Boolean) {
        keyBadge.text = key
        answerLabel.text = answer
        isEnabled = enabled
        isClickable = enabled

        val (cardColor, borderColor, badgeColor, badgeTextColor) = when (state) {
            QuizOptionState.DEFAULT -> Quad(
                R.color.surface_card,
                R.color.surface_border,
                R.color.brand_mint_soft,
                R.color.brand_leaf_green
            )
            QuizOptionState.CORRECT -> Quad(
                R.color.brand_mint_soft,
                R.color.brand_leaf_green,
                R.color.brand_leaf_green,
                R.color.surface_card
            )
            QuizOptionState.WRONG -> Quad(
                R.color.status_danger_soft,
                R.color.status_collapse_red,
                R.color.status_collapse_red,
                R.color.surface_card
            )
        }

        setCardBackgroundColor(ContextCompat.getColor(context, cardColor))
        setStrokeColor(ContextCompat.getColor(context, borderColor))
        keyBadge.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(9).toFloat()
            setColor(ContextCompat.getColor(context, badgeColor))
        }
        keyBadge.setTextColor(ContextCompat.getColor(context, badgeTextColor))
    }

    private data class Quad(val first: Int, val second: Int, val third: Int, val fourth: Int)
}
