package com.ranaaclskn.formfit

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ranaaclskn.formfit.data.AndroidContext
import com.ranaaclskn.formfit.ui.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidContext.app = applicationContext
        AndroidContext.activity = java.lang.ref.WeakReference(this)
        // Uygulama açık renkli: telefon koyu moddayken de sistem çubuğu simgeleri koyu olsun
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
        )
        setContent { App() }
    }
}
