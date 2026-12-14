package com.ranaaclskn.formfit.ui

import androidx.compose.runtime.Composable

/**
 * Bu bileşen ekrandayken telefonun ekranı kendiliğinden kararmaz.
 * Antrenman ve setler arası dinlenme sırasında kullanıcı telefona dokunmaz; ekran kapanmasın.
 */
@Composable
expect fun KeepScreenOn()
