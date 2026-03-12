package com.cipecma.coreup.util

import android.content.Context
import androidx.core.content.ContextCompat
import com.cipecma.coreup.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object AlertUtils {

    fun showSuccess(context: Context, title: String, message: String, onDismiss: (() -> Unit)? = null) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                onDismiss?.invoke()
            }
            .setBackground(ContextCompat.getDrawable(context, android.R.color.background_dark))
            .show()
    }

    fun showError(context: Context, title: String, message: String) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    fun showInfo(context: Context, title: String, message: String) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    fun showConfirmation(context: Context, title: String, message: String, onConfirm: () -> Unit) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Oui") { _, _ -> onConfirm() }
            .setNegativeButton("Non", null)
            .show()
    }
}
