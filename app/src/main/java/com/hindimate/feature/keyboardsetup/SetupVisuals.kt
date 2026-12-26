package com.hindimate.feature.keyboardsetup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hindimate.core.designsystem.theme.HindiMateTheme

/**
 * Visual mini-illustration showing Hinglish input -> Hindi suggestion -> chat bubble.
 */
@Composable
fun HinglishDemoIllustration(modifier: Modifier = Modifier) {
    val brand = HindiMateTheme.brand
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = brand.onHero.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, brand.onHero.copy(alpha = 0.18f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "HOW IT WORKS IN WHATSAPP",
                style = MaterialTheme.typography.labelSmall,
                color = brand.onHeroMuted
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 1. Typing preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "You type",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF667085)
                            )
                            Text(
                                text = "aap kaise ho",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF0E1328)
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Keyboard,
                            contentDescription = null,
                            tint = Color(0xFF2B4EFF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Filled.ArrowDownward,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp)
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF2B4EFF),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "Tap Hindi pill",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD6DFFF)
                        )
                        Text(
                            text = "आप कैसे हो",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Top 2-step progress indicator for Keyboard Setup.
 */
@Composable
fun SetupProgressStepper(
    step1Done: Boolean,
    step2Done: Boolean,
    modifier: Modifier = Modifier
) {
    val brand = HindiMateTheme.brand
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepNode(
            number = "1",
            label = "Enable",
            done = step1Done,
            active = !step1Done,
            modifier = Modifier.weight(1f)
        )
        HorizontalDivider(
            color = if (step1Done) MaterialTheme.colorScheme.tertiary else brand.onHero.copy(alpha = 0.30f),
            thickness = 2.dp,
            modifier = Modifier
                .weight(0.35f)
                .padding(horizontal = 4.dp)
        )
        StepNode(
            number = "2",
            label = "Set Default",
            done = step2Done,
            active = step1Done && !step2Done,
            modifier = Modifier.weight(1f)
        )
        HorizontalDivider(
            color = if (step2Done) MaterialTheme.colorScheme.tertiary else brand.onHero.copy(alpha = 0.30f),
            thickness = 2.dp,
            modifier = Modifier
                .weight(0.35f)
                .padding(horizontal = 4.dp)
        )
        StepNode(
            number = "3",
            label = "Ready",
            done = step1Done && step2Done,
            active = false,
            modifier = Modifier.weight(0.9f)
        )
    }
}

@Composable
private fun StepNode(
    number: String,
    label: String,
    done: Boolean,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val circleColor = when {
        done -> MaterialTheme.colorScheme.tertiary
        active -> Color.White
        else -> Color.White.copy(alpha = 0.18f)
    }
    val textColor = when {
        done -> Color.White
        active -> Color(0xFF0F163E)
        else -> Color.White.copy(alpha = 0.85f)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (done || active) Color.White else Color.White.copy(alpha = 0.65f)
        )
    }
}

/**
 * Mini Android System Settings illustration showing the HindiMate toggle to turn ON.
 */
@Composable
fun AndroidSettingsToggleMockup(
    isEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val brand = HindiMateTheme.brand
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, brand.hairline)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = if (isEnabled) {
                    "ANDROID SETTINGS • TURNED ON"
                } else {
                    "WHAT TO TAP IN ANDROID SETTINGS"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Dimmed other keyboard row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Other System Keyboard",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
                MiniSwitchVisual(checked = true, dimmed = true)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Highlighted HindiMate row
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isEnabled) Icons.Filled.CheckCircle else Icons.Filled.TouchApp,
                            contentDescription = null,
                            tint = if (isEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "HindiMate Keyboard",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isEnabled) "Switch is ON ✓" else "Turn this switch ON, then press Back",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isEnabled) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                    MiniSwitchVisual(
                        checked = true,
                        activeColor = if (isEnabled) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
            }
        }
    }
}

/**
 * Mini Android Input Method Picker dialog illustration showing selecting HindiMate.
 */
@Composable
fun AndroidInputPickerMockup(
    isDefault: Boolean,
    modifier: Modifier = Modifier
) {
    val brand = HindiMateTheme.brand
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, brand.hairline)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = if (isDefault) {
                    "INPUT METHOD PICKER • SELECTED"
                } else {
                    "WHAT TO PICK IN THE POPUP DIALOG"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isDefault) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Default Phone Keyboard",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isDefault) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.RadioButtonChecked,
                        contentDescription = null,
                        tint = if (isDefault) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "HindiMate Keyboard",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isDefault) "Active default keyboard ✓" else "Tap HindiMate in the list",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDefault) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSwitchVisual(
    checked: Boolean,
    dimmed: Boolean = false,
    activeColor: Color = MaterialTheme.colorScheme.primary
) {
    val trackColor = when {
        dimmed -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
        checked -> activeColor
        else -> MaterialTheme.colorScheme.outline
    }
    Box(
        modifier = Modifier
            .width(34.dp)
            .height(20.dp)
            .clip(CircleShape)
            .background(trackColor)
            .padding(2.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
