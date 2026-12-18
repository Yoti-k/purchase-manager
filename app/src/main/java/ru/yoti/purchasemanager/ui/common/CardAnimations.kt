package ru.yoti.purchasemanager.ui.common

import android.view.View
import android.view.animation.OvershootInterpolator

object CardAnimations {
    fun show(view: View) {
        view.animate().cancel()
        view.alpha = 0f
        view.translationY = 72f
        view.scaleX = 0.82f
        view.scaleY = 0.82f
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(650)
            .setInterpolator(OvershootInterpolator(0.7f))
            .start()
    }

    fun hide(view: View, onEnd: () -> Unit) {
        view.animate().cancel()
        view.animate()
            .alpha(0f)
            .translationX(48f)
            .scaleX(0.88f)
            .scaleY(0.88f)
            .setDuration(280)
            .withEndAction {
                view.alpha = 1f
                view.translationX = 0f
                view.translationY = 0f
                view.scaleX = 1f
                view.scaleY = 1f
                onEnd()
            }
            .start()
    }

    fun reset(view: View) {
        view.animate().cancel()
        view.alpha = 1f
        view.translationX = 0f
        view.translationY = 0f
        view.scaleX = 1f
        view.scaleY = 1f
    }
}
