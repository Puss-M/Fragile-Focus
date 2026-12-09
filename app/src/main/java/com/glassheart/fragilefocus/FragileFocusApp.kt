package com.glassheart.fragilefocus

import android.app.Application
import com.glassheart.fragilefocus.domain.PetManager
import com.glassheart.fragilefocus.monitoring.ToxicityCalculator

class FragileFocusApp : Application() {
    val petManager by lazy { PetManager(ToxicityCalculator()) }
}
