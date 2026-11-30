package com.example.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.theme.KinetiqSpacing
import com.example.core.designsystem.theme.KinetiqTheme

/** Hardware-styled modal sheet with zero tonal elevation and 48dp Close target. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KinetiqModalSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(
            topStart = KinetiqSpacing.RadiusSheet,
            topEnd = KinetiqSpacing.RadiusSheet
        ),
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.borderHairline)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = KinetiqSpacing.ScreenHorizontal)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = title, style = type.headlineSection, color = colors.textPrimary)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(KinetiqSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = colors.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(KinetiqSpacing.Space12))
            content()
            Spacer(modifier = Modifier.height(KinetiqSpacing.Space16))
        }
    }
}

/**
 * Confirmation gate for irreversible or destructive actions.
 * Solid crimson fill (`destructive`) appears exclusively here inside explicit user confirmation.
 */
@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = KinetiqTheme.colors
    val type = KinetiqTheme.typography

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(KinetiqSpacing.RadiusCard),
        title = {
            Text(
                text = title,
                style = type.titleCard,
                color = if (isDestructive) colors.destructive else colors.textPrimary
            )
        },
        text = {
            Text(text = message, style = type.bodySecondary, color = colors.textSecondary)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.height(KinetiqSpacing.MinTouchTarget),
                shape = RoundedCornerShape(KinetiqSpacing.RadiusControl),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) colors.destructive else colors.accent,
                    contentColor = if (isDestructive) colors.onDestructive else colors.onAccent
                )
            ) {
                Text(
                    text = confirmLabel,
                    style = type.bodyPrimary.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(KinetiqSpacing.MinTouchTarget)
            ) {
                Text("Cancel", style = type.bodyPrimary, color = colors.textSecondary)
            }
        }
    )
}
