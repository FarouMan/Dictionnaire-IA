package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TtsSpeaker(context: Context) {

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private val _isReady = MutableStateFlow(false)
  val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

  private var tts: TextToSpeech? = null

  init {
    tts =
      TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          _isReady.value = true
          tts?.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
              override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
              }

              override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
              }

              @Deprecated("Deprecated in Java")
              override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
              }
            }
          )
        }
      }
  }

  fun speak(text: String, langCode: String) {
    val engine = tts ?: return
    val clean = text.trim()
    if (clean.isEmpty()) return
    val locale = if (langCode == "fr") Locale.FRENCH else Locale.US
    engine.language = locale
    engine.setSpeechRate(0.95f)
    engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "lexiglass_utterance")
  }

  fun stop() {
    tts?.stop()
    _isSpeaking.value = false
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}
