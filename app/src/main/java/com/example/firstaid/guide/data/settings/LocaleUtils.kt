package com.example.firstaid.guide.data.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

object LocaleUtils {
    fun languageToLocale(language: String): Locale? = when (language) {
        "es" -> Locale("es", "ES")
        "en" -> Locale("en", "US")
        else -> null
    }

    @SuppressLint("NewApi")
    fun applyLocale(base: Context, language: String): Context {
        val locale = languageToLocale(language) ?: return base
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(locale))
        return base.createConfigurationContext(config)
    }
}


