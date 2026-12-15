package com.hindimate.feature.keyboardsetup

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.hindimate.core.designsystem.component.AppTopBar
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

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Keyboard Setup",
            onNavigateBack = onNavigateBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.md)
        ) {
            Text(
                text = "Activate HindiMate in 2 quick steps",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = "Once enabled and selected, open WhatsApp, Telegram, or any chat app and type Hinglish (e.g. \"namaste\") to see instant Hindi suggestions.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            SetupStepCard(
                stepNumber = 1,
                title = "Enable HindiMate Keyboard",
                description = "Turn on HindiMate Keyboard in Android's On-screen keyboard settings.",
                completed = status.isEnabled,
                actionLabel = if (status.isEnabled) "Enabled ✓" else "Open Keyboard Settings",
                onActionClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                }
            )

            Spacer(modifier = Modifier.height(spacing.md))

            SetupStepCard(
                stepNumber = 2,
                title = "Select HindiMate as Default",
                description = "Choose HindiMate Keyboard from Android's input method picker.",
                completed = status.isDefault,
                actionLabel = if (status.isDefault) "Active Default ✓" else "Choose Input Method",
                onActionClick = {
                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    imm?.showInputMethodPicker()
                }
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            Text(
                text = "Test Your Keyboard",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            AppTextField(
                value = sandboxText,
                onValueChange = { sandboxText = it },
                label = "Try typing here",
                placeholder = "Tap here and type \"namaste\" or \"aap kaise ho\"",
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(spacing.md))

            SecondaryButton(
                text = "Refresh Status",
                onClick = { status = readKeyboardActivationStatus(context) },
                leadingIcon = Icons.Filled.Keyboard,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SetupStepCard(
    stepNumber: Int,
    title: String,
    description: String,
    completed: Boolean,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    val spacing = HindiMateTheme.spacing
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(spacing.xs))
                Text(
                    text = "Step $stepNumber: $title",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            PrimaryButton(
                text = actionLabel,
                onClick = onActionClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
