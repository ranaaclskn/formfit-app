package com.ranaaclskn.formfit.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ranaaclskn.formfit.model.PoseFrame

/** Bilgisayar sürümünde kamera ve MediaPipe yok; ekran düzenini görmek için boş alan gösterilir. */
@Composable
actual fun CameraPoseView(
    frontCamera: Boolean,
    onPose: (PoseFrame?) -> Unit,
    modifier: Modifier,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(
            "Kamera analizi bilgisayar sürümünde yok.\nHareket sayımı için uygulamayı telefonda aç.",
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(32.dp),
        )
    }
}
