package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.L
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.CoinPill
import com.example.ui.components.StatusBadge

enum class MiniGameType(val taskKey: String) {
    NUMBER_GUESS("number_guess_win"),
    MEMORY_MATCH("memory_match_win"),
    SLIDING_PUZZLE("sliding_puzzle_win"),
    WORD_CHALLENGE("word_challenge_win"),
    DAILY_CHALLENGE("daily_challenge_win"),
}

private data class GameCardMeta(
    val titleHi: String,
    val titleEn: String,
    val descHi: String,
    val descEn: String,
    val reward: Long,
    val icon: ImageVector,
    val onOpen: () -> Unit,
    val testTag: String,
)

@Composable
fun GamesHubScreen(
    isHindi: Boolean,
    onOpenMiniGame: (MiniGameType) -> Unit,
    onOpenQuiz: () -> Unit,
) {
    val games = listOf(
        GameCardMeta(
            titleHi = "संख्या अनुमान",
            titleEn = "Number Guessing",
            descHi = "1 से 50 के बीच छुपी संख्या खोजें",
            descEn = "Guess the secret number (1–50)",
            reward = 20L,
            icon = Icons.Filled.Pin,
            onOpen = { onOpenMiniGame(MiniGameType.NUMBER_GUESS) },
            testTag = "game_card_number_guess",
        ),
        GameCardMeta(
            titleHi = "मेमोरी मैच",
            titleEn = "Memory Game",
            descHi = "6 समान कार्ड जोड़े खोजें",
            descEn = "Match all 6 hidden pairs",
            reward = 20L,
            icon = Icons.Filled.GridView,
            onOpen = { onOpenMiniGame(MiniGameType.MEMORY_MATCH) },
            testTag = "game_card_memory",
        ),
        GameCardMeta(
            titleHi = "3×3 पहेली",
            titleEn = "Puzzle Game",
            descHi = "टाइल 1–8 सही क्रम में लगाएं",
            descEn = "Order tiles 1 to 8",
            reward = 30L,
            icon = Icons.Filled.Extension,
            onOpen = { onOpenMiniGame(MiniGameType.SLIDING_PUZZLE) },
            testTag = "game_card_puzzle",
        ),
        GameCardMeta(
            titleHi = "सामान्य ज्ञान क्विज़",
            titleEn = "GK Quiz",
            descHi = "ज्ञान पर आधारित प्रश्नोत्तरी",
            descEn = "Test general knowledge skills",
            reward = 25L,
            icon = Icons.Filled.Quiz,
            onOpen = onOpenQuiz,
            testTag = "game_card_quiz",
        ),
        GameCardMeta(
            titleHi = "शब्द चुनौती",
            titleEn = "Word Challenge",
            descHi = "उलझे शब्दों को सही करें",
            descEn = "Unscramble bonus words",
            reward = 20L,
            icon = Icons.Filled.Spellcheck,
            onOpen = { onOpenMiniGame(MiniGameType.WORD_CHALLENGE) },
            testTag = "game_card_word",
        ),
        GameCardMeta(
            titleHi = "दैनिक चुनौती",
            titleEn = "Daily Challenge",
            descHi = "तेज़ मानसिक गणित चुनौती",
            descEn = "Quick mental math challenge",
            reward = 35L,
            icon = Icons.Filled.Calculate,
            onOpen = { onOpenMiniGame(MiniGameType.DAILY_CHALLENGE) },
            testTag = "game_card_daily_challenge",
        ),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge),
            ) {
                AsyncDrawableBanner(
                    drawableRes = R.drawable.img_games_banner,
                    contentDescription = "Skill games hub banner",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    StatusBadge(
                        text = L(isHindi, "100% कौशल आधारित", "100% SKILL BASED"),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = L(isHindi, "मिनी गेम्स अरीना", "Mini Games Arena"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = L(isHindi, "कोई सट्टा, डिपॉज़िट या जुआ नहीं", "No deposits, betting, or paid chances"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        items(games.size) { i ->
            val game = games[i]
            Surface(
                onClick = game.onOpen,
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(game.testTag),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = game.icon,
                            contentDescription = L(isHindi, game.titleHi, game.titleEn),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = L(isHindi, game.titleHi, game.titleEn),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = L(isHindi, game.descHi, game.descEn),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        CoinPill(coins = game.reward)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = L(isHindi, "खेलें", "Play"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }
        }
    }
}
