package com.example.thusa_final

import android.content.Context
import java.util.Locale

object LanguageHelper {
    fun setLocale(context: Context, languageCode : String) : Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = context.resources.configuration
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}