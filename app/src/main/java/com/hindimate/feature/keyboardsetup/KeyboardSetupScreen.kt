package com.hindimate.feature.keyboardsetup

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hindimate.core.designsystem.component.AppTextField
import com.hindimate.core.designsystem.component.CobaltNumberBadge
import com.hindimate.core.designsystem.component.CobaltSquareBadge
import com.hindimate.core.designsystem.component.EditorialSectionHeader
import com.hindimate.core.designsystem.component.NavyHeroHeader
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.component.SecondaryButton
import com.hindimate.core.designsystem.theme.HindiMateTheme
import com.hindimate.feature.home.readKeyboardActivationStatus

@Composable
fun KeyboardSetupScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val spacing = HindiMateTheme.spacing
    var status by remember { mutableStateOf(readKeyboardActivationStatus(context)) }
    var sandboxText by rememberSaveable { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = readKeyboardActivationStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isAllReady = status.isEnabled && status.isDefault

    Scaffold(
        topBar = {
            NavyHeroHeader(
                title = "Keyboard Setup",
                subtitle = when {
                    isAllReady -> "All set! Try typing Hinglish below."
                    status.isEnabled -> "Step 2 of 2: Select HindiMate as your default keyboard"
                    else -> "Step 1 of 2: Enable HindiMate in Android Settings"
                },
                onNavigateBack = onNavigateBack
            ) {
                SetupProgressStepper(
                    step1Done = status.isEnabled,
                    step2Done = status.isDefault
                )
            }
        },
        contentWindowInsets = WindowInsets(0),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(spacing.md)
        ) {
            if (isAllReady) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
                ) {
                    Row(
                        modifier = Modifier.padding(spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CobaltSquareBadge(
                            icon = Icons.Filled.CheckCircle,
                            size = 40.dp,
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                        Spacer(modifier = Modifier.width(spacing.sm))
                        Column {
                            Text(
                                text = "HindiMate Keyboard is Ready!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "Tap the test box below or open WhatsApp to type Hinglish.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(spacing.md))
            }

            // STEP 1: Enable in Android Settings
            SetupStepCard(
                stepNumber = 1,
                title = "Enable HindiMate Keyboard",
                description = "Android requires you to turn on third-party keyboards once. Tap below, turn on HindiMate, then press Back to return here.",
                completed = status.isEnabled,
                isCurrentStep = !status.isEnabled,
                isWaiting = false,
                actionLabel = if (status.isEnabled) "Enabled in Settings ✓" else "Open Keyboard Settings",
                onActionClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                },
                visualPreview = {
                    AndroidSettingsToggleMockup(isEnabled = status.isEnabled)
                }
            )

            Spacer(modifier = Modifier.height(spacing.md))

            // STEP 2: Choose Input Method
            SetupStepCard(
                stepNumber = 2,
                title = "Select HindiMate as Default",
                description = "Android pops up your keyboard list. Tap HindiMate Keyboard so it opens whenever you type in WhatsApp or SMS.",
                completed = status.isDefault,
                isCurrentStep = status.isEnabled && !status.isDefault,
                isWaiting = !status.isEnabled,
                actionLabel = if (status.isDefault) "Active Default ✓" else "Choose Input Method",
                onActionClick = {
                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    imm?.showInputMethodPicker()
                },
                visualPreview = {
                    AndroidInputPickerMockup(isDefault = status.isDefault)
                }
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            EditorialSectionHeader(title = "Step 3 • Test Your Keyboard Here")
            Spacer(modifier = Modifier.height(spacing.xs))
            AppTextField(
                value = sandboxText,
                onValueChange = { sandboxText = it },
                label = "Try typing Hinglish here",
                placeholder = "Tap here and type \"namaste\" or \"aap kaise ho\"",
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(spacing.md))

            if (isAllReady) {
                PrimaryButton(
                    text = "Done — Go to Dashboard",
                    onClick = onNavigateBack,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                SecondaryButton(
                    text = "Refresh Status",
                    onClick = { status = readKeyboardActivationStatus(context) },
                    leadingIcon = Icons.Filled.Keyboard,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = "Privacy note: When Android shows its standard \"This keyboard may collect text\" warning, that is shown for all custom keyboards. HindiMate runs transliteration offline and never logs keystrokes or passwords.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.md))
        }
    }
}

@Composable
private fun SetupStepCard(
    stepNumber: Int,
    title: String,
    description: String,
    completed: Boolean,
    isCurrentStep: Boolean,
    isWaiting: Boolean,
    actionLabel: String,
    onActionClick: () -> Unit,
    visualPreview: @Composable () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    val borderStroke = when {
        completed -> BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
        isCurrentStep -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else -> BorderStroke(1.dp, HindiMateTheme.brand.hairline)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = borderStroke
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (completed) {
                        CobaltSquareBadge(
                            icon = Icons.Filled.CheckCircle,
                            size = 40.dp,
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    } else {
                        CobaltNumberBadge(
                            numberText = "0$stepNumber",
                            captionText = "STEP",
                            size = 40.dp,
                            containerColor = if (isCurrentStep) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            contentColor = if (isCurrentStep) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(spacing.sm))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                val statusBadgeText = when {
                    completed -> "DONE"
                    isCurrentStep -> "DO THIS NOW"
                    isWaiting -> "NEXT"
                    else -> null
                }
                if (statusBadgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = when {
                            completed -> MaterialTheme.colorScheme.tertiaryContainer
                            isCurrentStep -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Text(
                            text = statusBadgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                completed -> MaterialTheme.colorScheme.tertiary
                                isCurrentStep -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.sm))

            visualPreview()

            Spacer(modifier = Modifier.height(spacing.md))

            if (isCurrentStep) {
                PrimaryButton(
                    text = actionLabel,
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                SecondaryButton(
                    text = actionLabel,
                    onClick = onActionClick,
                    enabled = !isWaiting || completed,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
