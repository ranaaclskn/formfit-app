package com.ranaaclskn.formfit.ui

/** Bilgisayar sürümünde sesli koç yok; söylenecek cümleler konsola yazılır. */
actual object Speech {
    actual fun speak(text: String) = println("🔊 $text")
    actual fun stop() = Unit
}
