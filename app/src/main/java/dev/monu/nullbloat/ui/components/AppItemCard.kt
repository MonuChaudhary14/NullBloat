package dev.monu.nullbloat.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.monu.nullbloat.model.AppInfo
import dev.monu.nullbloat.model.SafetyLevel
import dev.monu.nullbloat.ui.theme.LocalAppColors
import java.util.Locale

private val CardShape = RoundedCornerShape(20.dp)
private val RamBadgeShape = RoundedCornerShape(10.dp)
private val DrawerShape = RoundedCornerShape(12.dp)
private val DialogShape = RoundedCornerShape(24.dp)

@Composable
fun AppItemCard(
    app: AppInfo,
    onFreeze: (AppInfo) -> Unit,
    onUnfreeze: (AppInfo) -> Unit,
    onUninstall: (AppInfo) -> Unit,
    onRestore: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    var showUninstallDialog by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }

    val isInactive = !app.isEnabled || app.isUninstalledForUser

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(colors.surface)
            .border(1.dp, colors.border, CardShape)
            .clickable(
                enabled = app.description.isNotBlank(),
                onClickLabel = "Toggle package details"
            ) {
                isExpanded = !isExpanded
            }
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Row 1: App Icon + Name / Package + RAM Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIcon(
                    packageName = app.packageName,
                    size = 44.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = app.appName,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isInactive) colors.textSecondary else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        when {
                            app.isUninstalledForUser -> StatusTag(
                                label = "REMOVED",
                                bg = colors.signalRedSubtle,
                                fg = colors.signalRedText,
                                dotColor = colors.signalRed
                            )
                            !app.isEnabled -> StatusTag(
                                label = "FROZEN",
                                bg = colors.surfaceElevated,
                                fg = colors.textPrimary,
                                borderColor = colors.border
                            )
                            app.isForeground -> StatusTag(
                                label = "LIVE",
                                bg = colors.signalRedSubtle,
                                fg = colors.signalRedText,
                                dotColor = colors.signalRed
                            )
                            app.hasActiveActivities -> StatusTag(
                                label = "ACTIVE UI",
                                bg = colors.accentPrimary,
                                fg = colors.onAccentPrimary
                            )
                            app.isRunning -> StatusTag(
                                label = "BG",
                                bg = colors.surfaceElevated,
                                fg = colors.textSecondary,
                                borderColor = colors.border
                            )
                        }
                    }

                    Text(
                        text = app.packageName,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // RAM Capsule (Tabular Monospace)
                if (app.ramUsageMb > 0f) {
                    val ramText = if (app.ramUsageMb >= 1000f) {
                        String.format(Locale.US, "%.1f GB", app.ramUsageMb / 1024f)
                    } else {
                        String.format(Locale.US, "%.0f MB", app.ramUsageMb)
                    }
                    val isHeavyRam = app.ramUsageMb >= 1024f
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isHeavyRam) colors.signalRedSubtle else colors.surfaceElevated,
                                shape = RamBadgeShape
                            )
                            .border(
                                width = 1.dp,
                                color = if (isHeavyRam) colors.signalRed.copy(alpha = 0.4f) else colors.border,
                                shape = RamBadgeShape
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = ramText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (isHeavyRam) colors.signalRedText else colors.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Expandable Package Intelligence Drawer
            AnimatedVisibility(
                visible = isExpanded && app.description.isNotBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceElevated, DrawerShape)
                        .border(1.dp, colors.border, DrawerShape)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (app.isSystem) "PARTITION // SYSTEM" else "PARTITION // USER",
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = colors.textMuted
                    )
                    Text(
                        text = app.description,
                        fontSize = 12.sp,
                        color = colors.textSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            DottedDivider(color = colors.border)

            // Row 2: Safety Classification & Capsule Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val (safetyLabel, safetyColor) = when (app.safetyLevel) {
                    SafetyLevel.SAFE_DEBLOAT -> "SAFE TO REMOVE" to colors.safeText
                    SafetyLevel.CAUTION -> "OPTIONAL" to colors.cautionText
                    SafetyLevel.USER_APP -> "USER APP" to colors.infoText
                    SafetyLevel.SYSTEM_CORE -> "SYS CORE" to colors.textMuted
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    StatusDot(color = safetyColor, size = 5.dp)
                    Text(
                        text = safetyLabel,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = safetyColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (app.isUninstalledForUser) {
                        CapsuleActionButton(
                            label = "Restore",
                            icon = Icons.Outlined.Refresh,
                            tint = colors.onAccentPrimary,
                            bg = colors.accentPrimary,
                            borderColor = colors.accentPrimary,
                            onClick = { onRestore(app) }
                        )
                    } else if (app.safetyLevel != SafetyLevel.SYSTEM_CORE) {
                        if (app.isEnabled) {
                            CapsuleActionButton(
                                label = "Freeze",
                                icon = Icons.Outlined.AcUnit,
                                tint = colors.textPrimary,
                                bg = colors.surfaceElevated,
                                borderColor = colors.border,
                                onClick = { onFreeze(app) }
                            )
                        } else {
                            CapsuleActionButton(
                                label = "Unfreeze",
                                icon = Icons.Outlined.WbSunny,
                                tint = colors.onAccentPrimary,
                                bg = colors.accentPrimary,
                                borderColor = colors.accentPrimary,
                                onClick = { onUnfreeze(app) }
                            )
                        }

                        CapsuleActionButton(
                            label = "Remove",
                            icon = Icons.Outlined.DeleteOutline,
                            tint = colors.signalRedText,
                            bg = colors.signalRedSubtle,
                            borderColor = colors.signalRed.copy(alpha = 0.4f),
                            onClick = { showUninstallDialog = true }
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .background(colors.surfaceElevated, CircleShape)
                                .border(1.dp, colors.border, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .semantics(mergeDescendants = true) {}
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = colors.textMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "PROTECTED",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUninstallDialog) {
        AlertDialog(
            onDismissRequest = { showUninstallDialog = false },
            containerColor = colors.surface,
            shape = DialogShape,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "CONFIRM // USER_0",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = colors.signalRedText
                    )
                    Text(
                        text = "Remove ${app.appName}?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceElevated, RamBadgeShape)
                            .border(1.dp, colors.border, RamBadgeShape)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = app.packageName,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = colors.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Uninstalls the package for your user profile (pm uninstall -k --user 0) and halts its background services. You can restore it anytime from the Restorable tab.",
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUninstallDialog = false
                        onUninstall(app)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.signalRed,
                        contentColor = Color.White
                    ),
                    shape = CircleShape
                ) {
                    Text("Remove", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showUninstallDialog = false },
                    border = BorderStroke(1.dp, colors.border),
                    shape = CircleShape
                ) {
                    Text("Cancel", color = colors.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun StatusTag(
    label: String,
    bg: Color,
    fg: Color,
    dotColor: Color? = null,
    borderColor: Color? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, CircleShape)
                else Modifier
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        if (dotColor != null) {
            StatusDot(color = dotColor, size = 4.dp)
        }
        Text(
            text = label,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun CapsuleActionButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, borderColor, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1
        )
    }
}
