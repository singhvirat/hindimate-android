package com.hindimate.feature.translation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hindimate.core.designsystem.component.AppTextField
import com.hindimate.core.designsystem.component.AppTopBar
import com.hindimate.core.designsystem.component.EmptyState
import com.hindimate.core.designsystem.component.LanguageSelector
import com.hindimate.core.designsystem.component.PrimaryButton
import com.hindimate.core.designsystem.theme.HindiMateTheme

@Composable
fun TranslationScreen() {
    val spacing = HindiMateTheme.spacing
    var englishToHindi by rememberSaveable { mutableStateOf(true) }
    var sourceText by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(title = "Translate")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(spacing.md)
        ) {
            LanguageSelector(
                sourceLabel = if (englishToHindi) "English" else "Hindi",
                targetLabel = if (englishToHindi) "Hindi" else "English",
                onSwapClick = { englishToHindi = !englishToHindi }
            )

            Spacer(modifier = Modifier.height(spacing.md))

            AppTextField(
                value = sourceText,
                onValueChange = { sourceText = it },
                label = if (englishToHindi) "Enter English text" else "Enter Hindi text",
                placeholder = if (englishToHindi) {
                    "Example: I will reach home by 7 PM."
                } else {
                    "उदाहरण: मैं शाम 7 बजे घर पहुँच जाऊँगा।"
                },
                minLines = 4,
                maxLines = 8
            )

            Spacer(modifier = Modifier.height(spacing.md))

            PrimaryButton(
                text = "Translate",
                onClick = { },
                enabled = sourceText.isNotBlank(),
                leadingIcon = Icons.Filled.Translate,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.lg))

            EmptyState(
                icon = Icons.Filled.Translate,
                title = "Translation Provider (Milestone 4)",
                description = "On-device English ↔ Hindi translation and language detection will be integrated in Milestone 4."
            )
        }
    }
}
