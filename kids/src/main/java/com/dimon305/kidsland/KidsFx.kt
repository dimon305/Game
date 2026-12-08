package com.dimon305.kidsland

import android.app.Activity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator

object KidsFx {

    fun celebrate(activity: Activity) {
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        val confetti = ConfettiView(activity)
        content.addView(
            confetti,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        confetti.burst()
    }

    fun press(view: View) {
        view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(60).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(140)
                .setInterpolator(OvershootInterpolator()).start()
        }.start()
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}
