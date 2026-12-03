package com.example.data.local

import android.content.Context

class AppPreferences(context: Context) {
  private val prefs =
    context.applicationContext.getSharedPreferences("lexiglass_prefs", Context.MODE_PRIVATE)

  var useMaterialYou: Boolean
    get() = prefs.getBoolean("use_material_you", true)
    set(value) = prefs.edit().putBoolean("use_material_you", value).apply()

  var isDarkTheme: Boolean
    get() = prefs.getBoolean("is_dark_theme", false)
    set(value) = prefs.edit().putBoolean("is_dark_theme", value).apply()
}
