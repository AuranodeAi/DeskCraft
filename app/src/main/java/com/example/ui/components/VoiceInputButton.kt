package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.security.InputSanitizer
import com.example.ui.theme.ChampagneGold
import java.util.Locale

/**
 * Reusable accessible Voice-to-Text icon button powered by Android's built-in
 * system speech recognizer intent (zero-permission, Play-policy compliant).
 */
@Composable
fun VoiceInputIconButton(
    prompt: String,
    onResult: (String) -> Unit,
    modifier: Modifier = Modifier,
    numericOnly: Boolean = false,
    tint: Color = ChampagneGold,
    testTagName: String = "voice_input_button"
) {
    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val matches = activityResult.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val rawSpoken = matches?.firstOrNull().orEmpty()
            if (rawSpoken.isNotBlank()) {
                val processed = if (numericOnly) {
                    InputSanitizer.extractDigitsFromVoice(rawSpoken)
                } else {
                    InputSanitizer.sanitizeText(rawSpoken, InputSanitizer.MAX_NOTES_LENGTH)
                }
                if (processed.isNotBlank()) {
                    onResult(processed)
                } else {
                    Toast.makeText(
                        context,
                        "Could not recognize valid input. Please try speaking again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    IconButton(
        onClick = {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
            try {
                speechLauncher.launch(intent)
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    "Voice typing is not available on this device.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        modifier = modifier.testTag(testTagName)
    ) {
        Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = "Voice input: $prompt",
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
