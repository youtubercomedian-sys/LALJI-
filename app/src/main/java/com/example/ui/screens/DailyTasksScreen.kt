package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppCatalog
import com.example.data.L
import com.example.data.TaskCatalogItem
import com.example.data.TaskCompletion
import com.example.ui.components.CoinPill
import com.example.ui.components.MagicTopBar
import com.example.ui.components.StatusBadge

@Composable
fun DailyTasksScreen(
    isHindi: Boolean,
    completions: List<TaskCompletion>,
    todayKey: String,
    onBack: () -> Unit,
    onClaimCheckIn: (TaskCatalogItem) -> Unit,
    onOpenGame: (MiniGameType) -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenReferral: () -> Unit,
) {
    BackHandler(onBack = onBack)

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "दैनिक टास्क", "Daily Tasks"),
            subtitle = L(isHindi, "नियम, इनाम और स्थिति स्पष्ट रूप से देखें", "Clear rules, rewards & status"),
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(AppCatalog.tasks) { task ->
                val doneToday = completions.any { it.taskKey == task.key && it.dateKey == todayKey }
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = L(isHindi, task.titleHi, task.titleEn),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            CoinPill(coins = task.rewardCoins)
                        }
                        Text(
                            text = L(isHindi, task.descHi, task.descEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = L(isHindi, "नियम: ${task.rulesHi}", "Rules: ${task.rulesEn}"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusBadge(
                                text = if (doneToday) L(isHindi, "सत्यापन लंबित", "Pending Review")
                                else L(isHindi, "उपलब्ध", "Available"),
                                containerColor = if (doneToday) MaterialTheme.colorScheme.tertiaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (doneToday) MaterialTheme.colorScheme.onTertiaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Button(
                                onClick = {
                                    when (task.key) {
                                        "daily_checkin" -> onClaimCheckIn(task)
                                        "gk_quiz_daily" -> onOpenQuiz()
                                        "number_guess_win" -> onOpenGame(MiniGameType.NUMBER_GUESS)
                                        "memory_match_win" -> onOpenGame(MiniGameType.MEMORY_MATCH)
                                        "sliding_puzzle_win" -> onOpenGame(MiniGameType.SLIDING_PUZZLE)
                                        "word_challenge_win" -> onOpenGame(MiniGameType.WORD_CHALLENGE)
                                        "daily_challenge_win" -> onOpenGame(MiniGameType.DAILY_CHALLENGE)
                                        "referral_invite" -> onOpenReferral()
                                    }
                                },
                                enabled = !(task.key == "daily_checkin" && doneToday),
                                modifier = Modifier.testTag("task_action_${task.key}"),
                            ) {
                                Text(
                                    when {
                                        task.key == "daily_checkin" && doneToday -> L(isHindi, "दर्ज", "Done")
                                        task.key == "daily_checkin" -> L(isHindi, "चेक-इन", "Check In")
                                        else -> L(isHindi, "शुरू करें", "Start")
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
