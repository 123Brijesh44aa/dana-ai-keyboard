package com.bm.dana.feature.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.bm.dana.core.domain.model.SuggestionMode
import com.bm.dana.feature.keyboard.layout.KeyType
import com.bm.dana.feature.keyboard.layout.KeyboardLayout
import com.bm.dana.feature.keyboard.state.KeyboardUiState
import com.bm.dana.feature.keyboard.state.ShiftState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        val clean = hex.removePrefix("#").trim()
        if (clean.length == 6) {
            Color(android.graphics.Color.parseColor("#$clean"))
        } else if (clean.length == 8) {
            Color(android.graphics.Color.parseColor("#$clean"))
        } else {
            fallback
        }
    } catch (e: Exception) {
        fallback
    }
}

private data class ThemeColors(
    val kbdBackground: Any,
    val keyBackground: Color,
    val keyTextColor: Color,
    val specialKeyBg: Color,
    val specialKeyFg: Color
)

@Composable
fun UndoIcon(tint: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(18.dp)) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.75f, size.height * 0.35f)
            cubicTo(
                size.width * 0.55f, size.height * 0.35f,
                size.width * 0.35f, size.height * 0.5f,
                size.width * 0.35f, size.height * 0.75f
            )
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        val arrowHead = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.2f)
            lineTo(size.width * 0.35f, size.height * 0.35f)
            lineTo(size.width * 0.5f, size.height * 0.5f)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RedoIcon(tint: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(18.dp)) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.35f)
            cubicTo(
                size.width * 0.45f, size.height * 0.35f,
                size.width * 0.65f, size.height * 0.5f,
                size.width * 0.65f, size.height * 0.75f
            )
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        val arrowHead = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.2f)
            lineTo(size.width * 0.65f, size.height * 0.35f)
            lineTo(size.width * 0.5f, size.height * 0.5f)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun SparkleIcon(tint: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.5f, 0f)
            quadraticTo(size.width * 0.5f, size.height * 0.5f, size.width, size.height * 0.5f)
            quadraticTo(size.width * 0.5f, size.height * 0.5f, size.width * 0.5f, size.height)
            quadraticTo(size.width * 0.5f, size.height * 0.5f, 0f, size.height * 0.5f)
            quadraticTo(size.width * 0.5f, size.height * 0.5f, size.width * 0.5f, 0f)
        }
        drawPath(path = path, color = tint)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DanaKeyboardView(
    uiState: KeyboardUiState,
    onKeyAction: (KeyType) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardHeight = when (uiState.keyboardHeight) {
        "compact" -> 210.dp
        "large" -> 290.dp
        else -> 250.dp // normal
    }

    val customAccent = remember(uiState.accentColor) {
        parseHexColor(uiState.accentColor, Color(0xFF6750A4))
    }
    val customCorner = uiState.keyCornerRadiusDp.dp
    val customElevation = uiState.keyElevationDp.dp
    val customFontSize = uiState.keyFontSizeSp.sp

    val defaultSurfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val defaultSurface = MaterialTheme.colorScheme.surface
    val defaultOnSurface = MaterialTheme.colorScheme.onSurface
    val defaultSecondary = MaterialTheme.colorScheme.secondary

    // Keyboard Theme variables
    val theme = remember(uiState.keyboardTheme, customAccent, defaultSurfaceVariant, defaultSurface, defaultOnSurface, defaultSecondary) {
        when (uiState.keyboardTheme) {
            "material_dark" -> ThemeColors(
                kbdBackground = Color(0xFF121212),
                keyBackground = Color(0xFF2C2C2C),
                keyTextColor = Color.White,
                specialKeyBg = Color(0xFF3E3E3E),
                specialKeyFg = Color.White
            )
            "material_light" -> ThemeColors(
                kbdBackground = Color(0xFFE5E5E5),
                keyBackground = Color.White,
                keyTextColor = Color.Black,
                specialKeyBg = Color(0xFFD4D4D4),
                specialKeyFg = Color.Black
            )
            "gradient" -> ThemeColors(
                kbdBackground = Brush.linearGradient(listOf(customAccent.copy(alpha = 0.85f), Color(0xFF1E1E2C))),
                keyBackground = Color.White.copy(alpha = 0.15f),
                keyTextColor = Color.White,
                specialKeyBg = Color.White.copy(alpha = 0.25f),
                specialKeyFg = Color.White
            )
            "forest" -> ThemeColors(
                kbdBackground = Color(0xFF0F201B),
                keyBackground = Color(0xFF1E3A31),
                keyTextColor = Color(0xFFE6DFD3),
                specialKeyBg = Color(0xFF2D5A4C),
                specialKeyFg = Color(0xFFD4AF37) // Gold accents
            )
            "sunset" -> ThemeColors(
                kbdBackground = Brush.linearGradient(listOf(Color(0xFFF95B5B), Color(0xFFF99D5B))),
                keyBackground = Color.White.copy(alpha = 0.2f),
                keyTextColor = Color.White,
                specialKeyBg = Color.White.copy(alpha = 0.35f),
                specialKeyFg = Color.White
            )
            "cyberpunk" -> ThemeColors(
                kbdBackground = Color(0xFF03001E),
                keyBackground = Color(0xFF7303C0).copy(alpha = 0.4f),
                keyTextColor = Color(0xFFFDEB71), // Neon Yellow text
                specialKeyBg = Color(0xFFEC38BC).copy(alpha = 0.4f),
                specialKeyFg = Color(0xFF00F2FE) // Neon Cyan icons
            )
            else -> ThemeColors(
                kbdBackground = defaultSurfaceVariant.copy(alpha = 0.5f),
                keyBackground = defaultSurface,
                keyTextColor = defaultOnSurface,
                specialKeyBg = defaultSecondary.copy(alpha = 0.2f),
                specialKeyFg = customAccent
            )
        }
    }

    val finalOpacity = uiState.keyboardOpacity / 100f
    val bgModifier = if (theme.kbdBackground is Brush) {
        Modifier.background(theme.kbdBackground)
    } else {
        Modifier.background(theme.kbdBackground as Color)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(keyboardHeight)
            .alpha(finalOpacity)
    ) {
        if (uiState.showAiPanel && uiState.aiResponseText.isNotEmpty() && uiState.aiSuggestions.isNotEmpty()) {
            // Suggestions comparison dashboard layout (occupies entire keyboard height for easy viewing)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Suggestion (${uiState.activeSuggestionIndex + 1}/${uiState.aiSuggestions.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = customAccent
                        )
                        
                        Text(
                            text = "${uiState.aiModelName} • ${uiState.aiLatencyMs}ms",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    // Original and Suggestion Comparison Cards
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = customAccent.copy(alpha = 0.12f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = "Original: \"${uiState.aiInputText}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiState.aiSuggestions.getOrNull(uiState.activeSuggestionIndex) ?: uiState.aiResponseText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    // Option Selection Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        uiState.aiSuggestions.forEachIndexed { idx, _ ->
                            val isSelected = idx == uiState.activeSuggestionIndex
                            val btnColor = if (isSelected) customAccent else MaterialTheme.colorScheme.secondaryContainer
                            val txtColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                            Button(
                                onClick = { onKeyAction(KeyType.SelectSuggestionIndex(idx)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(28.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = btnColor, contentColor = txtColor),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(customCorner)
                            ) {
                                Text("Option ${idx + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Card Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val currentTextOption = uiState.aiSuggestions.getOrNull(uiState.activeSuggestionIndex) ?: uiState.aiResponseText
                        Button(
                            onClick = {
                                onKeyAction(
                                    KeyType.ApplySuggestion(
                                        original = uiState.aiInputText,
                                        improved = currentTextOption,
                                        mode = uiState.aiMode ?: SuggestionMode.GRAMMAR
                                    )
                                )
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(32.dp),
                            shape = RoundedCornerShape(customCorner),
                            colors = ButtonDefaults.buttonColors(containerColor = customAccent),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Replace", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        val clipboardManager = LocalClipboardManager.current
                        FilledTonalButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(currentTextOption))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            shape = RoundedCornerShape(customCorner),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Copy", fontSize = 10.sp)
                        }
                        
                        FilledTonalButton(
                            onClick = {
                                onKeyAction(KeyType.RegenerateSuggestion(uiState.aiMode ?: SuggestionMode.GRAMMAR))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            shape = RoundedCornerShape(customCorner),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("Try Again", fontSize = 10.sp)
                        }
                        
                        IconButton(
                            onClick = { onKeyAction(KeyType.DismissSuggestion) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close suggestions", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        } else if (uiState.showTonesPanel) {
            // Tones and Formats selector dashboard panel grid (replaces keys for premium selections layout)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✨ AI Writing Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = customAccent
                        )
                        IconButton(onClick = { onKeyAction(KeyType.ToggleTonesPanel) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close selector", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Text(
                        text = "Select a format or tone to rewrite your text:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val tones = listOf(
                        SuggestionMode.GRAMMAR to ("Fix Grammar" to "✨"),
                        SuggestionMode.IMPROVE_ENGLISH to ("Improve English" to "✍️"),
                        SuggestionMode.REWRITE to ("Rewrite" to "🔄"),
                        SuggestionMode.FORMAL to ("Formal" to "👔"),
                        SuggestionMode.FRIENDLY to ("Friendly" to "😊"),
                        SuggestionMode.CASUAL to ("Casual" to "👖"),
                        SuggestionMode.PROFESSIONAL to ("Professional" to "💼"),
                        SuggestionMode.SHORTER to ("Shorter" to "📉"),
                        SuggestionMode.LONGER to ("Longer" to "📈"),
                        SuggestionMode.EXPLAIN to ("Explain" to "💡"),
                        SuggestionMode.SIMPLIFY to ("Simplify" to "🎯"),
                        SuggestionMode.CONTINUE_WRITING to ("Continue" to "🚀")
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val chunked = tones.chunked(3)
                        chunked.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                rowItems.forEach { item ->
                                    val (mode, labelAndIcon) = item
                                    val (label, icon) = labelAndIcon
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .clickable {
                                                onKeyAction(KeyType.TriggerSuggestion(mode))
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = customAccent.copy(alpha = 0.12f)
                                        ),
                                        shape = RoundedCornerShape(customCorner)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Start
                                        ) {
                                            Text(icon, fontSize = 14.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (uiState.showEmojiPanel) {
            var selectedCategory by remember { mutableStateOf(0) }
            val categories = listOf(
                "😀" to listOf(
                    "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣", "😊", "😇", "🙂", "🙃", "😉", "😌", "😍", "🥰", "😘", "😗", "😙", "😚", "😋", "😛", "😝", "😜", "🤪", "🤨", "🧐", "🤓", "😎", "🤩", "🥳", "😏", "😒", "😞", "😔", "😟", "😕", "🙁", "☹️", "😣", "😖", "😫", "😩", "🥺", "😢", "😭", "😤", "😠", "😡", "🤬", "🤯", "😳", "🥵", "🥶", "😱", "😨", "😰", "😥", "😓", "🤗", "🤔", "🤭", "🤫", "🤥", "😶", "😐", "😑", "😬", "🙄", "😯", "😦", "😧", "😮", "😲", "🥱", "😴", "🤤", "😪", "😵", "🤐", "🥴", "🤢", "🤮", "🤧", "😷", "🤒", "🤕"
                ),
                "👋" to listOf(
                    "👍", "👎", "👊", "✊", "🤛", "🤜", "🤝", "🙌", "👏", "🙏", "✍️", "🤳", "💪", "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔", "❤️‍🔥", "❤️‍🩹", "❣️", "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟"
                ),
                "🐶" to listOf(
                    "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯", "🦁", "🐮", "🐷", "🐽", "🐸", "🐵", "🙈", "🙉", "🙊", "🐒", "🐔", "🐧", "🐦", "🐤", "🐣", "🐥", "🦆", "🦅", "🦉", "🦇", "🐺", "🐗", "🐴", "🦄", "🐝", "🐛", "🦋", "🐌", "🐞", "🐜", "🐾", "🌲", "🌳", "🌴", "🌱", "🌿", "☘️", "🍀", "🍁", "🍂", "🍃"
                ),
                "🍔" to listOf(
                    "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🫐", "🍒", "🍑", "🥭", "🍍", "🥥", "🥝", "🍅", "🍆", "🥑", "🥦", "🥬", "🥒", "🌶️", "🫑", "🌽", "🥕", "🫒", "🥔", "🍠", "🥐", "面包", "🥖", "🥨", "🥯", "🥞", "🧇", "🧀", "🍖", "🍗", "🥩", "🥓", "🍔", "🍟", "🍕", "🌭", "🥪", "🌮", "🌯", "🍳", "🥘", "🍲", "🍿", "🧈", "🧂", "🥫"
                ),
                "✈️" to listOf(
                    "🚗", "🚕", "🚙", "🚌", "🚎", "🏎️", "🚑", "🚒", "🚐", "🛻", "🚚", "🚛", "🚜", "🛴", "🚲", "🛵", "🏍️", "🛺", "🚨", "🚂", "🚋", "🚄", "🚈", "✈️", "🛫", "🛬", "🪂", "🚁", "🚀", "🛸", "⛵", "🛶", "🚤", "🚢"
                )
            )

            val activeEmojis = categories[selectedCategory].second

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (theme.kbdBackground is Brush) Modifier.background(theme.kbdBackground) else Modifier.background(theme.kbdBackground as Color))
                    .padding(4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(theme.specialKeyBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    categories.forEachIndexed { idx, pair ->
                        val isSelected = selectedCategory == idx
                        val bg = if (isSelected) customAccent else Color.Transparent
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(bg)
                                .clickable { selectedCategory = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(pair.first, fontSize = 16.sp)
                        }
                    }
                    IconButton(
                        onClick = { onKeyAction(KeyType.ModeSwitch) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("ABC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = theme.specialKeyFg)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 4.dp)
                ) {
                    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(8),
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(activeEmojis.size) { idx ->
                            val emoji = activeEmojis[idx]
                            val view = androidx.compose.ui.platform.LocalView.current
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .shadow(elevation = customElevation, shape = RoundedCornerShape(customCorner))
                                    .clip(RoundedCornerShape(customCorner))
                                    .background(theme.keyBackground)
                                    .clickable {
                                        if (uiState.soundFeedbackEnabled) {
                                            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                        }
                                        if (uiState.vibrationFeedbackEnabled) {
                                            view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                                        }
                                        onKeyAction(KeyType.Character(emoji))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    KeyButton(
                        keyType = KeyType.Space,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = theme.keyBackground,
                        modifier = Modifier.weight(3.5f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.keyTextColor,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("Space", fontSize = 12.sp, color = theme.keyTextColor)
                    }

                    KeyButton(
                        keyType = KeyType.Backspace,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = theme.specialKeyBg,
                        modifier = Modifier.weight(1.2f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.specialKeyFg,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("⌫", fontSize = 14.sp, color = theme.specialKeyFg)
                    }

                    KeyButton(
                        keyType = KeyType.Enter,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = customAccent.copy(alpha = 0.2f),
                        modifier = Modifier.weight(1.5f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = customAccent,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("↵", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = customAccent)
                    }
                }
            }
        } else if (uiState.showClipboardPanel) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (theme.kbdBackground is Brush) Modifier.background(theme.kbdBackground) else Modifier.background(theme.kbdBackground as Color))
                    .padding(4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .background(theme.specialKeyBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📋 Clipboard Pins (Tap to paste)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = theme.specialKeyFg
                    )
                    IconButton(
                        onClick = { onKeyAction(KeyType.ModeSwitch) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text("ABC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = theme.specialKeyFg)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 4.dp)
                ) {
                    if (uiState.clipboardItems.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No pinned clips. Configure in Dana app.",
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.specialKeyFg.copy(alpha = 0.7f)
                            )
                        }
                    } else {
                        androidx.compose.foundation.lazy.LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(uiState.clipboardItems.size) { idx ->
                                val item = uiState.clipboardItems[idx]
                                val view = androidx.compose.ui.platform.LocalView.current
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (uiState.soundFeedbackEnabled) {
                                                view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                            }
                                            if (uiState.vibrationFeedbackEnabled) {
                                                view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                                            }
                                            onKeyAction(KeyType.Character(item))
                                        },
                                    colors = CardDefaults.cardColors(containerColor = theme.keyBackground),
                                    shape = RoundedCornerShape(customCorner),
                                    elevation = CardDefaults.cardElevation(defaultElevation = customElevation)
                                ) {
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = theme.keyTextColor,
                                        modifier = Modifier.padding(10.dp),
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    KeyButton(
                        keyType = KeyType.Space,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = theme.keyBackground,
                        modifier = Modifier.weight(3.5f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.keyTextColor,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("Space", fontSize = 12.sp, color = theme.keyTextColor)
                    }

                    KeyButton(
                        keyType = KeyType.Backspace,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = theme.specialKeyBg,
                        modifier = Modifier.weight(1.2f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.specialKeyFg,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("⌫", fontSize = 14.sp, color = theme.specialKeyFg)
                    }

                    KeyButton(
                        keyType = KeyType.Enter,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = customAccent.copy(alpha = 0.2f),
                        modifier = Modifier.weight(1.5f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = customAccent,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("↵", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = customAccent)
                    }
                }
            }
        } else {
            // Standard QWERTY / Symbol Keys with Dynamic Toolbar
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(bgModifier)
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Dynamic Toolbar row (Loading -> Error -> Selection -> Quick Chips)
                if (uiState.showAiPanel && uiState.aiIsLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = customAccent, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Generating suggestions...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = customAccent,
                            maxLines = 1
                        )
                    }
                } else if (uiState.showAiPanel && uiState.aiError != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = uiState.aiError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 1
                        )
                        IconButton(onClick = { onKeyAction(KeyType.DismissSuggestion) }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close panel", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                } else if (uiState.selectionActive) {
                    // Quick Actions Selection Toolbar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(customAccent.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "✨ Text Selection Mode",
                            style = MaterialTheme.typography.labelSmall,
                            color = customAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp)
                        )

                        Button(
                            onClick = { onKeyAction(KeyType.ToggleTonesPanel) },
                            modifier = Modifier.height(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = customAccent,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(customCorner)
                        ) {
                            Text("✨ Choose Tone...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (uiState.localSuggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        uiState.localSuggestions.forEach { suggestion ->
                            val view = androidx.compose.ui.platform.LocalView.current
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        if (uiState.soundFeedbackEnabled) {
                                            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
                                        }
                                        if (uiState.vibrationFeedbackEnabled) {
                                            view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                                        }
                                        onKeyAction(KeyType.LocalSuggestion(suggestion))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = suggestion,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = theme.keyTextColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    // Default Toolbar (NO Emojis, grouped side-by-side)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { onKeyAction(KeyType.Undo) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            UndoIcon(tint = theme.specialKeyFg)
                        }
                        IconButton(
                            onClick = { onKeyAction(KeyType.Redo) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            RedoIcon(tint = theme.specialKeyFg)
                        }
                        IconButton(
                            onClick = { onKeyAction(KeyType.ClipboardPlaceholder) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = "Clipboard",
                                tint = theme.specialKeyFg,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Premium styled ✨ AI Assistant button (side-by-side with minimal space)
                        Button(
                            onClick = { onKeyAction(KeyType.ToggleTonesPanel) },
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = customAccent,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(customCorner)
                        ) {
                            SparkleIcon(tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Assistant", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Keyboard rows keys
                val activeRows = if (uiState.isSymbolMode) KeyboardLayout.symbolRows else KeyboardLayout.qwertyRows
                activeRows.forEachIndexed { rowIndex, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Shift / Symbol modifier at start of row 3
                        if (!uiState.isSymbolMode && rowIndex == 2) {
                            val shiftLabel = when (uiState.shiftState) {
                                ShiftState.CAPS_LOCK -> "⬆️"
                                ShiftState.SHIFTED -> "⬆️"
                                else -> "↑"
                            }
                            KeyButton(
                                keyType = KeyType.Shift,
                                onKeyAction = onKeyAction,
                                keyPreviewEnabled = false,
                                containerColor = theme.specialKeyBg,
                                modifier = Modifier.weight(1.3f),
                                cornerRadius = customCorner,
                                elevation = customElevation,
                                fontSize = customFontSize,
                                textColor = theme.specialKeyFg,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                vibrationEnabled = uiState.vibrationFeedbackEnabled
                            ) {
                                Text(shiftLabel, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = theme.specialKeyFg)
                            }
                        }

                        row.forEach { char ->
                            val uppercase = uiState.shiftState != ShiftState.LOWERCASE
                            val outputChar = if (uppercase && !uiState.isSymbolMode) char.uppercase() else char
                            KeyButton(
                                keyType = KeyType.Character(outputChar),
                                onKeyAction = onKeyAction,
                                keyPreviewEnabled = uiState.keyPreviewEnabled,
                                containerColor = theme.keyBackground,
                                modifier = Modifier.weight(1f),
                                cornerRadius = customCorner,
                                elevation = customElevation,
                                fontSize = customFontSize,
                                textColor = theme.keyTextColor,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                vibrationEnabled = uiState.vibrationFeedbackEnabled
                            )
                        }

                        // Backspace at end of row 3
                        if (!uiState.isSymbolMode && rowIndex == 2) {
                            KeyButton(
                                keyType = KeyType.Backspace,
                                onKeyAction = onKeyAction,
                                keyPreviewEnabled = false,
                                containerColor = theme.specialKeyBg,
                                modifier = Modifier.weight(1.3f),
                                cornerRadius = customCorner,
                                elevation = customElevation,
                                fontSize = customFontSize,
                                textColor = theme.specialKeyFg,
                                soundEnabled = uiState.soundFeedbackEnabled,
                                vibrationEnabled = uiState.vibrationFeedbackEnabled
                            ) {
                                Text("⌫", fontSize = 16.sp, color = theme.specialKeyFg)
                            }
                        }
                    }
                }

                // Spacebar & Bottom Options Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Mode Switch button (?123)
                    val modeLabel = if (uiState.isSymbolMode) "ABC" else "?123"
                    KeyButton(
                        keyType = KeyType.ModeSwitch,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = theme.specialKeyBg,
                        modifier = Modifier.weight(1.3f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.specialKeyFg,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text(modeLabel, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = theme.specialKeyFg)
                    }

                    // Emoji panel button
                    KeyButton(
                        keyType = KeyType.EmojiPlaceholder,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = theme.specialKeyBg,
                        modifier = Modifier.weight(1f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.specialKeyFg,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("😀", fontSize = 16.sp, color = theme.specialKeyFg)
                    }

                    // Comma key
                    KeyButton(
                        keyType = KeyType.Character(","),
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = uiState.keyPreviewEnabled,
                        containerColor = theme.keyBackground,
                        modifier = Modifier.weight(1f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.keyTextColor,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    )

                    // Spacebar
                    KeyButton(
                        keyType = KeyType.Space,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = theme.keyBackground,
                        modifier = Modifier.weight(4f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.keyTextColor,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("Space", fontSize = 14.sp, color = theme.keyTextColor)
                    }

                    // Period
                    KeyButton(
                        keyType = KeyType.Character("."),
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = uiState.keyPreviewEnabled,
                        containerColor = theme.keyBackground,
                        modifier = Modifier.weight(1f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = theme.keyTextColor,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    )

                    // Enter Key
                    KeyButton(
                        keyType = KeyType.Enter,
                        onKeyAction = onKeyAction,
                        keyPreviewEnabled = false,
                        containerColor = customAccent.copy(alpha = 0.2f),
                        modifier = Modifier.weight(1.3f),
                        cornerRadius = customCorner,
                        elevation = customElevation,
                        fontSize = customFontSize,
                        textColor = customAccent,
                        soundEnabled = uiState.soundFeedbackEnabled,
                        vibrationEnabled = uiState.vibrationFeedbackEnabled
                    ) {
                        Text("↵", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = customAccent)
                    }
                }
            }
        }
    }
}

@Composable
fun KeyButton(
    keyType: KeyType,
    onKeyAction: (KeyType) -> Unit,
    keyPreviewEnabled: Boolean,
    containerColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 6.dp,
    elevation: Dp = 1.dp,
    fontSize: TextUnit = 18.sp,
    textColor: Color = Color.Black,
    soundEnabled: Boolean = false,
    vibrationEnabled: Boolean = false,
    content: @Composable (() -> Unit)? = null
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var repeatJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val view = androidx.compose.ui.platform.LocalView.current

    val handleKeyAction = {
        if (soundEnabled) {
            view.playSoundEffect(android.view.SoundEffectConstants.CLICK)
        }
        if (vibrationEnabled) {
            view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
        }
        onKeyAction(keyType)
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .shadow(elevation = elevation, shape = RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                if (isPressed) containerColor.copy(alpha = 0.7f) else containerColor
            )
            .semantics {
                this.contentDescription = when (keyType) {
                    is KeyType.Character -> "Character key ${keyType.char}"
                    KeyType.Shift -> "Shift key"
                    KeyType.Backspace -> "Backspace delete key"
                    KeyType.Space -> "Spacebar key"
                    KeyType.Enter -> "Enter return key"
                    KeyType.ModeSwitch -> "Symbols keyboard mode switch key"
                    KeyType.Settings -> "Keyboard settings button"
                    KeyType.EmojiPlaceholder -> "Emojis selection popup button"
                    KeyType.ClipboardPlaceholder -> "Clipboard items manager button"
                    KeyType.ToggleTonesPanel -> "Toggle AI writing tones grid panel"
                    else -> "Keyboard key button"
                }
            }
            .pointerInput(keyType) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        handleKeyAction()
                        
                        // Handle backspace repeat loop on long press
                        if (keyType is KeyType.Backspace) {
                            val job = scope.launch {
                                delay(400) // Initial delay before repeat starts
                                while (isPressed) {
                                    handleKeyAction()
                                    delay(60) // Repeat interval
                                }
                            }
                            repeatJob = job
                        }
                        
                        try {
                            awaitRelease()
                        } finally {
                            isPressed = false
                            repeatJob?.cancel()
                            repeatJob = null
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (content != null) {
            content()
        } else if (keyType is KeyType.Character) {
            Text(
                text = keyType.char,
                fontSize = fontSize,
                fontWeight = FontWeight.Medium,
                color = textColor,
                textAlign = TextAlign.Center
            )
        }

        // Preview Popup above the pressed key (Fixed white on white text color bug)
        if (isPressed && keyPreviewEnabled && keyType is KeyType.Character) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -90),
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                )
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 50.dp, height = 60.dp)
                        .shadow(elevation = 6.dp, shape = RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = keyType.char,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary, // Fixed color bug
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
