package com.example.ui.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Resolves Android string resources (values / values-en / values-de) strictly matching
 * the user's live in-app [AppLanguage] preference so runtime language switching and
 * Android string resources stay 100% synchronized.
 */
@Composable
fun rememberLocalizedResources(lang: AppLanguage): android.content.res.Resources {
    val context = LocalContext.current
    return remember(context, lang) {
        val locale = when (lang) {
            AppLanguage.TR -> Locale("tr")
            AppLanguage.EN -> Locale("en")
            AppLanguage.DE -> Locale("de")
        }
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        context.createConfigurationContext(config).resources
    }
}

fun Context.localizedAtlasString(lang: AppLanguage, @StringRes resId: Int, vararg args: Any): String {
    val locale = when (lang) {
        AppLanguage.TR -> Locale("tr")
        AppLanguage.EN -> Locale("en")
        AppLanguage.DE -> Locale("de")
    }
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    val res = createConfigurationContext(config).resources
    return if (args.isEmpty()) res.getString(resId) else res.getString(resId, *args)
}
