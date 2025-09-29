package com.example.firstaid.guide.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import java.util.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.firstaid.guide.data.settings.AppSettings

@Composable
fun rememberTextToSpeech(): TextToSpeech? {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    val languagePrefFlow = remember { AppSettings.getInstance(context).languageFlow }
    val languagePref by languagePrefFlow.collectAsState(initial = "system")

    DisposableEffect(Unit) {
        var localTts: TextToSpeech? = null

        localTts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Preferir español; si no está disponible, caer al idioma del sistema
                val preferred = when (languagePref) {
                    "es" -> Locale("es", "ES")
                    "en" -> Locale("en", "US")
                    else -> Locale.getDefault()
                }
                val result = localTts?.setLanguage(preferred)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    localTts?.language = Locale.getDefault()
                }

                // Opcional: normalizar voz para evitar cambios bruscos de velocidad/tono
                localTts?.setSpeechRate(1.0f)
                localTts?.setPitch(1.0f)
            }
        }

        tts = localTts

        onDispose {
            localTts?.stop()
            localTts?.shutdown()
        }
    }

    return tts
}
