package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppCatalog
import com.example.data.L
import com.example.data.TaskCatalogItem
import com.example.ui.components.CoinPill
import com.example.ui.components.GoldSurfaceCard
import com.example.ui.components.MagicTopBar
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun PlayableMiniGameScreen(
    gameType: MiniGameType,
    isHindi: Boolean,
    onBack: () -> Unit,
    onClaimWin: (TaskCatalogItem) -> Unit,
) {
    BackHandler(onBack = onBack)
    val task = AppCatalog.tasks.firstOrNull { it.key == gameType.taskKey } ?: AppCatalog.tasks.first()

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, task.titleHi, task.titleEn),
            subtitle = L(isHindi, "कौशल आधारित गेम — कोई शुल्क नहीं", "Skill-based game • Free to play"),
            onBack = onBack,
            trailing = { CoinPill(coins = task.rewardCoins) },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (gameType) {
                MiniGameType.NUMBER_GUESS -> NumberGuessGame(isHindi) { onClaimWin(task) }
                MiniGameType.MEMORY_MATCH -> MemoryMatchGame(isHindi) { onClaimWin(task) }
                MiniGameType.SLIDING_PUZZLE -> SlidingPuzzleGame(isHindi) { onClaimWin(task) }
                MiniGameType.WORD_CHALLENGE -> WordChallengeGame(isHindi) { onClaimWin(task) }
                MiniGameType.DAILY_CHALLENGE -> DailyMathGame(isHindi) { onClaimWin(task) }
            }
        }
    }
}

@Composable
private fun WinBanner(isHindi: Boolean, onClaim: () -> Unit, onReplay: () -> Unit) {
    GoldSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Winner",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = L(isHindi, "शानदार! आपने जीत हासिल की", "Well played! Challenge solved"),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onClaim,
                    modifier = Modifier.testTag("game_claim_reward_button"),
                ) {
                    Text(L(isHindi, "इनाम दर्ज करें", "Submit Claim"))
                }
                OutlinedButton(onClick = onReplay) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(L(isHindi, "फिर खेलें", "Replay"))
                }
            }
        }
    }
}

@Composable
private fun NumberGuessGame(isHindi: Boolean, onClaim: () -> Unit) {
    var secret by remember { mutableIntStateOf(Random.nextInt(1, 51)) }
    var input by remember { mutableStateOf("") }
    var triesLeft by remember { mutableIntStateOf(6) }
    var hint by remember { mutableStateOf(L(isHindi, "1 से 50 के बीच कोई संख्या चुनें", "Guess a number between 1 and 50")) }
    var status by remember { mutableStateOf("playing") }
    var claimed by remember { mutableStateOf(false) }

    fun reset() {
        secret = Random.nextInt(1, 51)
        input = ""
        triesLeft = 6
        status = "playing"
        claimed = false
        hint = L(isHindi, "1 से 50 के बीच कोई संख्या चुनें", "Guess a number between 1 and 50")
    }

    if (status == "won") {
        WinBanner(
            isHindi = isHindi,
            onClaim = {
                if (!claimed) {
                    claimed = true
                    onClaim()
                }
            },
            onReplay = ::reset,
        )
    }

    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = L(isHindi, "शेष प्रयास: $triesLeft", "Attempts left: $triesLeft"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) input = it },
                label = { Text(L(isHindi, "आपकी संख्या (1–50)", "Your guess (1–50)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("number_guess_input"),
            )
            if (status == "playing") {
                Button(
                    onClick = {
                        val g = input.toIntOrNull()
                        if (g == null || g !in 1..50) {
                            hint = L(isHindi, "कृपया 1 से 50 के बीच की संख्या लिखें", "Enter a valid number 1–50")
                            return@Button
                        }
                        triesLeft -= 1
                        when {
                            g == secret -> {
                                status = "won"
                                hint = L(isHindi, "बिल्कुल सही! संख्या $secret थी।", "Spot on! The number was $secret.")
                            }
                            triesLeft <= 0 -> {
                                status = "lost"
                                hint = L(isHindi, "सही संख्या $secret थी। फिर कोशिश करें!", "Out of tries! Number was $secret.")
                            }
                            g < secret -> hint = L(isHindi, "$g से बड़ी संख्या चुनें ↑", "Try higher than $g ↑")
                            else -> hint = L(isHindi, "$g से छोटी संख्या चुनें ↓", "Try lower than $g ↓")
                        }
                        input = ""
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("number_guess_submit"),
                ) {
                    Text(L(isHindi, "अनुमान लगाएं", "Submit Guess"))
                }
            } else if (status == "lost") {
                OutlinedButton(onClick = ::reset, modifier = Modifier.fillMaxWidth()) {
                    Text(L(isHindi, "नया गेम शुरू करें", "Play Again"))
                }
            }
        }
    }
}

@Composable
private fun MemoryMatchGame(isHindi: Boolean, onClaim: () -> Unit) {
    val icons = remember {
        listOf(
            Icons.Filled.Star,
            Icons.Filled.AutoAwesome,
            Icons.Filled.Bolt,
            Icons.Filled.Favorite,
            Icons.Filled.Lightbulb,
            Icons.Filled.Verified,
        )
    }
    var deck by remember { mutableStateOf((0 until 6).flatMap { listOf(it, it) }.shuffled()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var flipped by remember { mutableStateOf(listOf<Int>()) }
    var claimed by remember { mutableStateOf(false) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            val (a, b) = flipped
            if (deck[a] == deck[b]) {
                matched = matched + a + b
                flipped = emptyList()
            } else {
                delay(650)
                flipped = emptyList()
            }
        }
    }

    val won = matched.size == deck.size
    if (won) {
        WinBanner(
            isHindi = isHindi,
            onClaim = {
                if (!claimed) {
                    claimed = true
                    onClaim()
                }
            },
            onReplay = {
                deck = (0 until 6).flatMap { listOf(it, it) }.shuffled()
                matched = emptySet()
                flipped = emptyList()
                claimed = false
            },
        )
    }

    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = L(isHindi, "मिले जोड़े: ${matched.size / 2} / 6", "Pairs matched: ${matched.size / 2} / 6"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            (0 until 4).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    (0 until 3).forEach { col ->
                        val idx = row * 3 + col
                        val isOpen = idx in flipped || idx in matched
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(MaterialTheme.shapes.medium)
                                .background(
                                    when {
                                        idx in matched -> MaterialTheme.colorScheme.tertiaryContainer
                                        idx in flipped -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                )
                                .border(
                                    1.dp,
                                    if (isOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    MaterialTheme.shapes.medium,
                                )
                                .clickable(enabled = !isOpen && flipped.size < 2) {
                                    flipped = flipped + idx
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isOpen) {
                                Icon(
                                    imageVector = icons[deck[idx]],
                                    contentDescription = "Card",
                                    tint = if (idx in matched) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp),
                                )
                            } else {
                                Text(
                                    text = "?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun solvableShuffle(): List<Int> {
    // Perform random legal blank moves from solved state -> mathematically 100% solvable.
    val board = mutableListOf(1, 2, 3, 4, 5, 6, 7, 8, 0)
    var blank = 8
    var last = -1
    repeat(24) {
        val r = blank / 3
        val c = blank % 3
        val neighbors = buildList {
            if (r > 0) add(blank - 3)
            if (r < 2) add(blank + 3)
            if (c > 0) add(blank - 1)
            if (c < 2) add(blank + 1)
        }.filter { it != last }
        val next = neighbors.random()
        board[blank] = board[next]
        board[next] = 0
        last = blank
        blank = next
    }
    return board
}

@Composable
private fun SlidingPuzzleGame(isHindi: Boolean, onClaim: () -> Unit) {
    var tiles by remember { mutableStateOf(solvableShuffle()) }
    var moves by remember { mutableIntStateOf(0) }
    var claimed by remember { mutableStateOf(false) }
    val solved = tiles == listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)

    if (solved) {
        WinBanner(
            isHindi = isHindi,
            onClaim = {
                if (!claimed) {
                    claimed = true
                    onClaim()
                }
            },
            onReplay = {
                tiles = solvableShuffle()
                moves = 0
                claimed = false
            },
        )
    }

    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = L(isHindi, "चालें: $moves", "Moves: $moves"),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                OutlinedButton(onClick = { tiles = solvableShuffle(); moves = 0; claimed = false }) {
                    Text(L(isHindi, "शफ़ल", "Shuffle"))
                }
            }
            (0 until 3).forEach { r ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (0 until 3).forEach { c ->
                        val idx = r * 3 + c
                        val value = tiles[idx]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(MaterialTheme.shapes.medium)
                                .background(
                                    if (value == 0) MaterialTheme.colorScheme.background
                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                )
                                .border(
                                    1.dp,
                                    if (value == idx + 1) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                                    MaterialTheme.shapes.medium,
                                )
                                .clickable(enabled = value != 0 && !solved) {
                                    val blankIdx = tiles.indexOf(0)
                                    val dist = kotlin.math.abs(idx / 3 - blankIdx / 3) + kotlin.math.abs(idx % 3 - blankIdx % 3)
                                    if (dist == 1) {
                                        val next = tiles.toMutableList()
                                        next[blankIdx] = value
                                        next[idx] = 0
                                        tiles = next
                                        moves += 1
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (value != 0) {
                                Text(
                                    text = "$value",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (value == idx + 1) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordChallengeGame(isHindi: Boolean, onClaim: () -> Unit) {
    val words = AppCatalog.wordPuzzles.take(3)
    var index by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var claimed by remember { mutableStateOf(false) }
    val won = index >= words.size

    if (won) {
        WinBanner(
            isHindi = isHindi,
            onClaim = {
                if (!claimed) {
                    claimed = true
                    onClaim()
                }
            },
            onReplay = { index = 0; input = ""; feedback = ""; claimed = false },
        )
    } else {
        val current = words[index]
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = L(isHindi, "शब्द ${index + 1} / ${words.size}", "Word ${index + 1} / ${words.size}"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = current.scrambled.toCharArray().joinToString(" "),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = L(isHindi, "संकेत: ${current.hintHi}", "Hint: ${current.hintEn}"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.uppercase() },
                    label = { Text(L(isHindi, "सही शब्द लिखें", "Type the unscrambled word")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("word_challenge_input"),
                )
                if (feedback.isNotBlank()) {
                    Text(feedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        if (input.trim().equals(current.answer, ignoreCase = true)) {
                            index += 1
                            input = ""
                            feedback = ""
                        } else {
                            feedback = L(isHindi, "सही नहीं है, फिर से प्रयास करें।", "Not quite, try again!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Text(L(isHindi, "जांचें", "Check Word"))
                }
            }
        }
    }
}

@Composable
private fun DailyMathGame(isHindi: Boolean, onClaim: () -> Unit) {
    val problems = remember {
        listOf(
            Triple("14 + 19 = ?", 33, "14 + 19"),
            Triple("8 × 7 = ?", 56, "8 × 7"),
            Triple("75 − 28 = ?", 47, "75 − 28"),
        )
    }
    var step by remember { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    var claimed by remember { mutableStateOf(false) }

    if (step >= problems.size) {
        WinBanner(
            isHindi = isHindi,
            onClaim = {
                if (!claimed) {
                    claimed = true
                    onClaim()
                }
            },
            onReplay = { step = 0; answer = ""; err = ""; claimed = false },
        )
    } else {
        val (prompt, expected, _) = problems[step]
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = L(isHindi, "प्रश्न ${step + 1} / ${problems.size}", "Question ${step + 1} / ${problems.size}"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                OutlinedTextField(
                    value = answer,
                    onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) answer = it },
                    label = { Text(L(isHindi, "उत्तर लिखें", "Your answer")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("daily_math_input"),
                )
                if (err.isNotBlank()) {
                    Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        if (answer.toIntOrNull() == expected) {
                            step += 1
                            answer = ""
                            err = ""
                        } else {
                            err = L(isHindi, "गलत उत्तर, कृपया फिर से हल करें।", "Try again!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Text(L(isHindi, "जमा करें", "Submit Answer"))
                }
            }
        }
    }
}
