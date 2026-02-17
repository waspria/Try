package com.randomnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                RandomNoteScreen()
            }
        }
    }
}

val ALL_NOTES = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")

val NOTE_COLORS = mapOf(
    "C" to Color(0xFFEF5350),
    "C♯" to Color(0xFFEC407A),
    "D" to Color(0xFFAB47BC),
    "D♯" to Color(0xFF7E57C2),
    "E" to Color(0xFF5C6BC0),
    "F" to Color(0xFF42A5F5),
    "F♯" to Color(0xFF29B6F6),
    "G" to Color(0xFF26C6DA),
    "G♯" to Color(0xFF26A69A),
    "A" to Color(0xFF66BB6A),
    "A♯" to Color(0xFFFFA726),
    "B" to Color(0xFFFF7043),
)

@Composable
fun RandomNoteScreen() {
    var currentNote by remember { mutableStateOf<String?>(null) }
    var isTrueRandom by remember { mutableStateOf(true) }
    val remaining = remember { mutableStateListOf<String>() }
    var notesShown by remember { mutableIntStateOf(0) }
    var totalCycles by remember { mutableIntStateOf(0) }

    fun resetDeck() {
        remaining.clear()
        remaining.addAll(ALL_NOTES.shuffled())
        totalCycles++
    }

    fun nextNote() {
        if (isTrueRandom) {
            currentNote = ALL_NOTES.random()
        } else {
            if (remaining.isEmpty()) {
                resetDeck()
            }
            currentNote = remaining.removeLastOrNull()
        }
        notesShown++
    }

    val noteColor by animateColorAsState(
        targetValue = currentNote?.let { NOTE_COLORS[it] } ?: Color(0xFF78909C),
        animationSpec = tween(300),
        label = "noteColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Random Note",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isTrueRandom) "True Random" else "No Repeat (cycle through all 12)",
                fontSize = 14.sp,
                color = Color(0xFFBDBDBD)
            )
        }

        // Note display
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(noteColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentNote ?: "—",
                    fontSize = if (currentNote?.length == 1) 96.sp else 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            if (!isTrueRandom) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "${ALL_NOTES.size - remaining.size} / ${ALL_NOTES.size} notes shown",
                    fontSize = 14.sp,
                    color = Color(0xFFBDBDBD)
                )
                if (totalCycles > 0) {
                    Text(
                        text = "Cycles completed: $totalCycles",
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E)
                    )
                }
            }
        }

        // Controls
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1E1E))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "No Repeat Mode",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    Text(
                        text = "Each note once, then reset",
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E)
                    )
                }
                Switch(
                    checked = !isTrueRandom,
                    onCheckedChange = {
                        isTrueRandom = !it
                        currentNote = null
                        remaining.clear()
                        notesShown = 0
                        totalCycles = 0
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF66BB6A),
                        uncheckedThumbColor = Color(0xFFBDBDBD),
                        uncheckedTrackColor = Color(0xFF424242)
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Next note button
            Button(
                onClick = { nextNote() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                )
            ) {
                Text(
                    text = if (currentNote == null) "Get First Note" else "Next Note",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
