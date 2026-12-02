package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.example.ime.GlassKeyboardService
import com.example.model.ImeActivationStatus

object ImeStatusHelper {

    fun checkStatus(context: Context): ImeActivationStatus {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return ImeActivationStatus()

        val ourPackage = context.packageName
        val expectedComponent = ComponentName(ourPackage, GlassKeyboardService::class.java.name)
        val expectedShortId = expectedComponent.flattenToShortString()
        val expectedFullId = expectedComponent.flattenToString()

        val enabledList = runCatching { imm.enabledInputMethodList }.getOrDefault(emptyList())
        val isEnabled = enabledList.any { info ->
            info.packageName == ourPackage ||
                info.id == expectedShortId ||
                info.id == expectedFullId
        }

        val currentDefault = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }.getOrNull().orEmpty()

        val isDefault = currentDefault == expectedShortId ||
            currentDefault == expectedFullId ||
            currentDefault.startsWith("$ourPackage/")

        return ImeActivationStatus(
            isEnabledInSystem = isEnabled,
            isDefaultIme = isDefault
        )
    }

    fun openSystemImeSettings(context: Context) {
        val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun showImePicker(context: Context): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return false
        imm.showInputMethodPicker()
        return true
    }
}
