package com.abosmra.app

import android.app.Application
import com.abosmra.app.domain.ArabicLatin
import java.util.Locale

class AboApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // عربي بأرقام لاتينية: أسماء الأشهر والأيام عربية والأرقام 0-9 في كل أجزاء التطبيق
        Locale.setDefault(ArabicLatin)
    }
}
