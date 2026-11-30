package com.example.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.component.KinetiqSurfaceCard
import com.example.core.designsystem.component.kinetiqPressClickable
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/** Step 3 of Onboarding: Launch Program Preview with recommended split highlighted. */
@Composable
internal fun OnboardingPlanStep(
    uiState: OnboardingUiState,
    onSelectTemplate: (String) -> Unit
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = KinetiqSpacing.ScreenHorizontal, vertical = KinetiqSpacing.Space12),
        verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space12)
    ) {
        item(key = "plan_header") {
            Column(verticalArrangement = Arrangement.spacedBy(KinetiqSpacing.Space4)) {
                Text("Your Launch Split", style = type.headlineSection, color = colors.textPrimary)
                Text(
                    "Pre-loaded offline routines matching your ${uiState.daysPerWeek}-day preference.",
                    style = type.bodySecondary,
                    color = colors.textSecondary
                )
            }
        }

        items(
            items = uiState.templates,
            key = { it.id }
        ) { template ->
            val selected = uiState.selectedTemplateId == template.id
            val recommended = uiState.recommendedTemplateId == template.id
            KinetiqSurfaceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = KinetiqSpacing.MinTouchTarget)
                    .clip(RoundedCornerShape(KinetiqSpacing.RadiusCard))
                    .kinetiqPressClickable { onSelectTemplate(template.id) }
                    .testTag("onboarding_template_${template.id}"),
                elevated = selected,
                borderColor = if (selected) colors.accent else colors.borderHairline
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = template.name,
                        style = type.titleCard,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (recommended) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.accentContainer,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            border = BorderStroke(KinetiqSpacing.HairlineWidth, colors.accent)
                        ) {
                            Text(
                                text = "BEST MATCH",
                                style = type.labelMicro,
                                color = colors.onAccentContainer,
                                modifier = Modifier.padding(horizontal = KinetiqSpacing.Space8, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
                Text(
                    text = "${template.daysPerWeek} days/wk • ${template.equipmentAccess.label}",
                    style = type.metricMicro,
                    color = if (selected) colors.onAccentContainer else colors.textSecondary
                )
                Spacer(modifier = Modifier.height(KinetiqSpacing.Space4))
                Text(
                    text = template.description,
                    style = type.bodySecondary,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (selected && template.routines.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(KinetiqSpacing.Space8))
                    template.routines.forEach { r ->
                        Text(
                            text = "• ${r.name} — ${r.focusTag} (${r.exercises.size} lifts)",
                            style = type.bodySecondary.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
