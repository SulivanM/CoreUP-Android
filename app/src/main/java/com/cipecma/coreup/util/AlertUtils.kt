package com.cipecma.coreup.util

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.graphics.toColorInt
import com.cipecma.coreup.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object AlertUtils {

    @SuppressLint("InflateParams")
    fun showToast(context: Context, message: String, isError: Boolean = false) {
        val activity = context as? Activity ?: return
        if (activity.isFinishing || activity.isDestroyed) return
        
        val rootView = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
        val inflater = LayoutInflater.from(context)
        val toastView = inflater.inflate(R.layout.custom_toast, rootView, false)
        val text = toastView.findViewById<TextView>(R.id.toast_text)
        text.text = message
        
        val iconRes = if (isError) R.drawable.ic_delete else R.drawable.ic_fitness
        val color = if (isError) "#F44336".toColorInt() else "#00FF88".toColorInt()
        
        val drawable = AppCompatResources.getDrawable(context, iconRes)
        drawable?.setTint(color)
        text.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)

        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            topMargin = 100
        }
        toastView.layoutParams = params

        rootView.addView(toastView)

        toastView.alpha = 0f
        toastView.translationY = -50f
        toastView.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(400)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                if (activity.isFinishing || activity.isDestroyed) return@withEndAction
                toastView.postDelayed({
                    if (activity.isFinishing || activity.isDestroyed) return@postDelayed
                    toastView.animate()
                        .alpha(0f)
                        .translationY(-50f)
                        .setDuration(400)
                        .setInterpolator(AccelerateDecelerateInterpolator())
                        .withEndAction { rootView.removeView(toastView) }
                        .start()
                }, 2500)
            }
            .start()
    }

    fun showSuccess(context: Context, message: String, onDismiss: (() -> Unit)? = null) {
        showToast(context, message, false)
        onDismiss?.invoke()
    }

    fun showError(context: Context, message: String) {
        showToast(context, message, true)
    }

    fun hideKeyboard(activity: Activity) {
        val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        activity.currentFocus?.let {
            imm?.hideSoftInputFromWindow(it.windowToken, 0)
        }
    }

    fun showConfirmation(
        context: Context,
        title: String,
        message: String,
        positiveButtonText: String = "OUI",
        negativeButtonText: String = "ANNULER",
        isDestructive: Boolean = false,
        onConfirm: () -> Unit
    ) {
        val builder = MaterialAlertDialogBuilder(context, R.style.ThemeOverlay_CoreUP_MaterialAlertDialog)
            .setTitle(title.uppercase())
            .setMessage(message)
            .setPositiveButton(positiveButtonText) { _, _ -> onConfirm() }
            .setNegativeButton(negativeButtonText, null)
        
        val dialog = builder.show()
        if (isDestructive) {
            dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE)
                ?.setTextColor(ContextCompat.getColor(context, R.color.error_red))
        }
    }

    fun showInputDialog(
        context: Context,
        title: String,
        hint: String,
        onConfirm: (String) -> Unit
    ) {
        val editText = EditText(context).apply {
            this.hint = hint
            setPadding(60, 40, 60, 40)
            setTextColor(ContextCompat.getColor(context, R.color.spacex_white))
            setHintTextColor(ContextCompat.getColor(context, R.color.spacex_white_30))
            background = AppCompatResources.getDrawable(context, R.drawable.bg_glass_card)
        }
        val container = FrameLayout(context).apply {
            addView(editText)
            setPadding(40, 20, 40, 20)
        }
        MaterialAlertDialogBuilder(context, R.style.ThemeOverlay_CoreUP_MaterialAlertDialog)
            .setTitle(title.uppercase())
            .setView(container)
            .setPositiveButton("VALIDER") { _, _ -> onConfirm(editText.text.toString()) }
            .setNegativeButton("ANNULER", null)
            .show()
    }

    fun showCustomDialog(
        context: Context,
        view: View,
        title: String? = null,
        positiveButtonText: String? = "CONFIRMER",
        negativeButtonText: String? = "ANNULER",
        onConfirm: (() -> Unit)? = null
    ): AlertDialog {
        val builder = MaterialAlertDialogBuilder(context, R.style.ThemeOverlay_CoreUP_MaterialAlertDialog)
            .setView(view)
        title?.let { builder.setTitle(it.uppercase()) }
        if (positiveButtonText != null) {
            builder.setPositiveButton(positiveButtonText) { _, _ -> onConfirm?.invoke() }
        }
        if (negativeButtonText != null) {
            builder.setNegativeButton(negativeButtonText, null)
        }
        return builder.show()
    }
}
