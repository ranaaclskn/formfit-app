package com.ranaaclskn.formfit.ui

import androidx.compose.runtime.Composable

/**
 * Koyu zeminli ekranlarda (kamera) sistem çubuğu simgelerini açık renge çevirir;
 * ekrandan çıkınca eski hâline döner. Uygulamanın geri kalanı açık renkli.
 */
@Composable
expect fun DarkSystemBars()
