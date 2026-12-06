package com.example.codebloom.ui.builder

import android.animation.ObjectAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.view.animation.OvershootInterpolator
import com.example.codebloom.R

/** Renders the current assembly stage for each of CodeBloom's three chapter objects. */
class BuilderStageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val imageView = ImageView(context).apply {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT, Gravity.CENTER)
        scaleType = ImageView.ScaleType.FIT_CENTER
        contentDescription = context.getString(R.string.builder_object_description)
    }
    private var lastDrawableRes = 0

    init {
        addView(imageView)
    }

    fun setStage(chapter: Int, stage: Int, isFailed: Boolean = false) {
        val drawableRes = resolveDrawable(chapter, stage, isFailed)
        if (drawableRes == lastDrawableRes) return
        lastDrawableRes = drawableRes
        imageView.setImageResource(drawableRes)
        imageView.contentDescription = context.getString(
            when (chapter) {
                1 -> if (isFailed) R.string.builder_flower_failed else R.string.builder_flower
                2 -> if (isFailed) R.string.builder_rocket_failed else R.string.builder_rocket
                else -> if (isFailed) R.string.builder_robot_failed else R.string.builder_robot
            }
        )
        imageView.animate().cancel()
        imageView.scaleX = 0.82f
        imageView.scaleY = 0.82f
        imageView.alpha = 0.4f
        imageView.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(320)
            .setInterpolator(OvershootInterpolator(1.4f))
            .start()
    }

    fun playShakeAnimation() {
        ObjectAnimator.ofFloat(imageView, "translationX", 0f, -18f, 18f, -14f, 14f, -8f, 8f, 0f)
            .apply {
                duration = 380
                start()
            }
    }

    companion object {
        fun resolveDrawable(chapter: Int, stage: Int, isFailed: Boolean): Int {
            val safeStage = stage.coerceIn(1, 5)
            return when (chapter) {
                1 -> if (isFailed) R.drawable.ic_flower_failed else when (safeStage) {
                    1 -> R.drawable.ic_flower_1_pot
                    2 -> R.drawable.ic_flower_2_stem
                    3 -> R.drawable.ic_flower_3_leaf
                    4 -> R.drawable.ic_flower_4_bud
                    else -> R.drawable.ic_flower_5_bloom
                }
                2 -> if (isFailed) R.drawable.ic_rocket_failed else when (safeStage) {
                    1 -> R.drawable.ic_rocket_1_nozzle
                    2 -> R.drawable.ic_rocket_2_body
                    3 -> R.drawable.ic_rocket_3_fins
                    4 -> R.drawable.ic_rocket_4_cone
                    else -> R.drawable.ic_rocket_5_launch
                }
                else -> if (isFailed) R.drawable.ic_robot_failed else when (safeStage) {
                    1 -> R.drawable.ic_robot_1_legs
                    2 -> R.drawable.ic_robot_2_torso
                    3 -> R.drawable.ic_robot_3_arms
                    4 -> R.drawable.ic_robot_4_head
                    else -> R.drawable.ic_robot_5_active
                }
            }
        }
    }
}
