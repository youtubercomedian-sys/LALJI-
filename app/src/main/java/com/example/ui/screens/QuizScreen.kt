package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppCatalog
import com.example.data.L
import com.example.data.TaskCatalogItem
import com.example.ui.components.CoinPill
import com.example.ui.components.GoldSurfaceCard
import com.example.ui.components.MagicTopBar

@Composable
fun QuizScreen(
    isHindi: Boolean,
    onBack: () -> Unit,
    onClaimQuizReward: (TaskCatalogItem) -> Unit,
) {
    BackHandler(onBack = onBack)
    val questions = remember { AppCatalog.quizQuestions.take(5) }
    val quizTask = remember { AppCatalog.tasks.first { it.key == "gk_quiz_daily" } }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var claimed by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        MagicTopBar(
            title = L(isHindi, "सामान्य ज्ञान क्विज़", "GK Quiz"),
            subtitle = L(isHindi, "3/5 सही उत्तर पर सत्यापित कॉइन", "Score 3/5+ to submit claim"),
            onBack = onBack,
            trailing = { CoinPill(coins = quizTask.rewardCoins) },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (currentIndex >= questions.size) {
                GoldSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = L(isHindi, "क्विज़ पूरा हुआ!", "Quiz Completed!"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = L(
                                isHindi,
                                "आपका स्कोर: $score / ${questions.size}",
                                "Your Score: $score / ${questions.size}",
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (score >= 3) {
                            Button(
                                onClick = {
                                    if (!claimed) {
                                        claimed = true
                                        onClaimQuizReward(quizTask)
                                    }
                                },
                                enabled = !claimed,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_claim_button"),
                            ) {
                                Text(
                                    if (claimed) L(isHindi, "सत्यापन हेतु दर्ज", "Submitted")
                                    else L(isHindi, "+${quizTask.rewardCoins} कॉइन दर्ज करें", "Submit +${quizTask.rewardCoins} Coin Claim"),
                                )
                            }
                        } else {
                            Text(
                                text = L(isHindi, "इनाम के लिए कम से कम 3 सही उत्तर दें।", "Score at least 3 correct to qualify."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                currentIndex = 0
                                selectedIndex = -1
                                score = 0
                                claimed = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(L(isHindi, "दोबारा खेलें", "Retry Quiz"))
                        }
                    }
                }
            } else {
                val q = questions[currentIndex]
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size },
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = L(isHindi, "प्रश्न ${currentIndex + 1}/${questions.size}", "Question ${currentIndex + 1}/${questions.size}"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = L(isHindi, "स्कोर: $score", "Score: $score"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
                    Text(
                        text = L(isHindi, q.questionHi, q.questionEn),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(20.dp),
                    )
                }

                val opts = if (isHindi) q.optionsHi else q.optionsEn
                opts.forEachIndexed { idx, optText ->
                    val isAnswered = selectedIndex != -1
                    val container = when {
                        !isAnswered -> MaterialTheme.colorScheme.surfaceContainerHigh
                        idx == q.correctIndex -> MaterialTheme.colorScheme.tertiaryContainer
                        idx == selectedIndex -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    }
                    Surface(
                        onClick = {
                            if (selectedIndex == -1) {
                                selectedIndex = idx
                                if (idx == q.correctIndex) score += 1
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = container,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isAnswered && idx == q.correctIndex) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("quiz_option_$idx"),
                    ) {
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }

                if (selectedIndex != -1) {
                    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)) {
                        Text(
                            text = L(isHindi, q.explanationHi, q.explanationEn),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            currentIndex += 1
                            selectedIndex = -1
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_next_button"),
                    ) {
                        Text(
                            if (currentIndex + 1 == questions.size) L(isHindi, "परिणाम देखें", "See Result")
                            else L(isHindi, "अगला प्रश्न", "Next Question"),
                        )
                    }
                }
            }
        }
    }
}
