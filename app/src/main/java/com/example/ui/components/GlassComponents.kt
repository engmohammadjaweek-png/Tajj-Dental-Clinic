package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.converter.CurrencyMath
import com.example.converter.RateField
import com.example.converter.ThousandsSeparatorVisualTransformation
import com.example.ui.theme.AmberCustom
import com.example.ui.theme.BgNavyDeep
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassBorderIdle
import com.example.ui.theme.GlassFillBottom
import com.example.ui.theme.GlassFillFocusedBottom
import com.example.ui.theme.GlassFillFocusedTop
import com.example.ui.theme.GlassFillTop
import com.example.ui.theme.GlassSpecularTop
import com.example.ui.theme.NumericDisplayStyle
import com.example.ui.theme.NumericRateStyle
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoisePrimary

/**
 * Translucent Dark Glassmorphism surface with vertical gradient sheen,
 * delicate top specular rim light, and animated luminous border on active state.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    isFocused: Boolean = false,
    accentColor: Color = CyanAccent,
    cornerRadius: Dp = 24.dp,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 1.5.dp else 1.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_border_width",
    )
    val topFill by animateColorAsState(
        targetValue = if (isFocused) GlassFillFocusedTop else GlassFillTop,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_top_fill",
    )
    val bottomFill by animateColorAsState(
        targetValue = if (isFocused) GlassFillFocusedBottom else GlassFillBottom,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_bottom_fill",
    )
    val borderTop by animateColorAsState(
        targetValue = if (isFocused) accentColor.copy(alpha = 0.85f) else GlassBorderHighlight,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_border_top",
    )
    val borderBottom by animateColorAsState(
        targetValue = if (isFocused) accentColor.copy(alpha = 0.30f) else GlassBorderIdle,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_border_bottom",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(topFill, bottomFill),
                ),
            )
            .drawBehind {
                // Soft outer-inner luminous cyan halo when focused
                if (isFocused) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.2f, 0f),
                            radius = size.width * 0.85f,
                        ),
                        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                    )
                }
                // Subtle glass top specular highlight line
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            GlassSpecularTop.copy(alpha = if (isFocused) 0.45f else 0.22f),
                            Color.Transparent,
                        ),
                    ),
                    start = Offset(cornerRadius.toPx() * 0.8f, 1.5f),
                    end = Offset(size.width - cornerRadius.toPx() * 0.8f, 1.5f),
                    strokeWidth = 2f,
                )
            }
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(borderTop, borderBottom, accentColor.copy(alpha = if (isFocused) 0.55f else 0.12f)),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                ),
                shape = shape,
            ),
    ) {
        content()
    }
}

@Composable
fun CurrencyInputCard(
    title: String,
    subtitle: String,
    badgeText: String,
    symbol: String,
    accentColor: Color,
    rawValue: String,
    isActive: Boolean,
    fieldTestTag: String,
    copyTestTag: String,
    clearTestTag: String,
    onValueChange: (String) -> Unit,
    onFocused: () -> Unit,
    onClearField: () -> Unit,
    onCopyValue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualTransformation = remember { ThousandsSeparatorVisualTransformation() }

    GlassCard(
        modifier = modifier,
        isFocused = isActive,
        accentColor = accentColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header row: Badge icon + Title + Active pill / action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    // Glowing currency monogram emblem
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.28f),
                                        accentColor.copy(alpha = 0.08f),
                                    ),
                                ),
                            )
                            .border(
                                width = 1.dp,
                                color = accentColor.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = symbol,
                            color = accentColor,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (symbol.length > 2) 12.sp else 18.sp,
                            ),
                            maxLines = 1,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Trailing badge + copy icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Surface(
                        color = accentColor.copy(alpha = if (isActive) 0.20f else 0.10f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            width = 1.dp,
                            color = accentColor.copy(alpha = if (isActive) 0.65f else 0.25f),
                        ),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isActive) TextPrimary else accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 1,
                        )
                    }

                    AnimatedVisibility(
                        visible = rawValue.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        IconButton(
                            onClick = onCopyValue,
                            modifier = Modifier.testTag(copyTestTag),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.action_copy_amount),
                                tint = TextSecondary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }

            // Input well (LTR inside RTL card for natural decimal & cursor editing)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BgNavyDeep.copy(alpha = if (isActive) 0.72f else 0.50f))
                    .border(
                        width = 1.dp,
                        color = if (isActive) accentColor.copy(alpha = 0.65f) else GlassBorderIdle.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp),
                    )
                    .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (rawValue.isEmpty()) {
                            Text(
                                text = stringResource(R.string.amount_placeholder),
                                style = NumericDisplayStyle,
                                color = TextDim.copy(alpha = 0.75f),
                                textAlign = TextAlign.Start,
                            )
                        }
                        BasicTextField(
                            value = rawValue,
                            onValueChange = onValueChange,
                            singleLine = true,
                            textStyle = NumericDisplayStyle.copy(
                                color = if (isActive) TextPrimary else TextPrimary.copy(alpha = 0.94f),
                                textAlign = TextAlign.Start,
                            ),
                            cursorBrush = SolidColor(accentColor),
                            visualTransformation = visualTransformation,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(fieldTestTag)
                                .onFocusChanged { state ->
                                    if (state.isFocused) onFocused()
                                },
                        )
                    }
                }

                if (rawValue.isNotEmpty()) {
                    IconButton(
                        onClick = onClearField,
                        modifier = Modifier.testTag(clearTestTag),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.action_clear_field),
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CurrencyConnectorDivider(
    accentColor: Color = CyanAccent,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.35f)),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .size(30.dp)
                .clip(CircleShape)
                .background(BgNavyDeep.copy(alpha = 0.85f))
                .border(
                    width = 1.dp,
                    color = accentColor.copy(alpha = 0.45f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapVert,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp),
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.35f), Color.Transparent),
                    ),
                ),
        )
    }
}

@Composable
fun ExchangeRateCard(
    oldRateText: String,
    newRateText: String,
    activeRateField: RateField?,
    isRateValid: Boolean,
    isDefaultRate: Boolean,
    summaryNewRate: String,
    summaryOldRate: String,
    onOldRateChange: (String) -> Unit,
    onNewRateChange: (String) -> Unit,
    onRateFieldFocused: (RateField) -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualTransformation = remember { ThousandsSeparatorVisualTransformation() }
    val statusAccent = when {
        !isRateValid -> CoralError
        isDefaultRate -> TurquoisePrimary
        else -> AmberCustom
    }

    GlassCard(
        modifier = modifier,
        isFocused = activeRateField != null || !isRateValid,
        accentColor = statusAccent,
        cornerRadius = 22.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Title + Status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TurquoisePrimary.copy(alpha = 0.16f))
                            .border(
                                width = 1.dp,
                                color = TurquoisePrimary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = TurquoisePrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.rate_card_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = stringResource(R.string.rate_auto_saved),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    }
                }

                Surface(
                    color = statusAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = when {
                                !isRateValid -> Icons.Rounded.ErrorOutline
                                isDefaultRate -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.AutoAwesome
                            },
                            contentDescription = null,
                            tint = statusAccent,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = when {
                                !isRateValid -> stringResource(R.string.rate_custom_badge)
                                isDefaultRate -> stringResource(R.string.rate_default_badge)
                                else -> stringResource(R.string.rate_custom_badge)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = statusAccent,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Dual editable exchange rate inputs (Old SYP & New SYP per 1 USD)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RateInputField(
                    label = stringResource(R.string.rate_old_label),
                    rawValue = oldRateText,
                    isFocused = activeRateField == RateField.OLD_SYP_PER_USD,
                    isError = !isRateValid,
                    accentColor = SkyCyan,
                    visualTransformation = visualTransformation,
                    testTag = "rate_old_input",
                    onValueChange = onOldRateChange,
                    onFocused = { onRateFieldFocused(RateField.OLD_SYP_PER_USD) },
                    modifier = Modifier.weight(1f),
                )
                RateInputField(
                    label = stringResource(R.string.rate_new_label),
                    rawValue = newRateText,
                    isFocused = activeRateField == RateField.NEW_SYP_PER_USD,
                    isError = !isRateValid,
                    accentColor = CyanAccent,
                    visualTransformation = visualTransformation,
                    testTag = "rate_new_input",
                    onValueChange = onNewRateChange,
                    onFocused = { onRateFieldFocused(RateField.NEW_SYP_PER_USD) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Validation error or Live Formula Banner
            if (!isRateValid) {
                Surface(
                    color = CoralError.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = CoralError,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.rate_invalid_error),
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralError,
                        )
                    }
                }
            } else {
                Surface(
                    color = BgNavyDeep.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GlassBorderCyan.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.rate_summary_format,
                                summaryNewRate,
                                summaryOldRate,
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = TurquoisePrimary,
                                fontSize = 13.sp,
                            ),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(R.string.rate_formula_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RateInputField(
    label: String,
    rawValue: String,
    isFocused: Boolean,
    isError: Boolean,
    accentColor: Color,
    visualTransformation: ThousandsSeparatorVisualTransformation,
    testTag: String,
    onValueChange: (String) -> Unit,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strokeColor = when {
        isError -> CoralError.copy(alpha = 0.7f)
        isFocused -> accentColor.copy(alpha = 0.75f)
        else -> GlassBorderIdle.copy(alpha = 0.6f)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(BgNavyDeep.copy(alpha = if (isFocused) 0.85f else 0.60f))
                .border(width = 1.dp, color = strokeColor, shape = RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (rawValue.isEmpty()) {
                        Text(
                            text = "0",
                            style = NumericRateStyle,
                            color = TextDim.copy(alpha = 0.6f),
                        )
                    }
                    BasicTextField(
                        value = rawValue,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = NumericRateStyle.copy(
                            color = TextPrimary,
                            textAlign = TextAlign.Start,
                        ),
                        cursorBrush = SolidColor(accentColor),
                        visualTransformation = visualTransformation,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(testTag)
                            .onFocusChanged { state ->
                                if (state.isFocused) onFocused()
                            },
                    )
                }
            }
        }
    }
}

@Composable
fun QuickAmountStrip(
    activeUsdRaw: String,
    onQuickAmountSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val presets = remember { listOf("1", "5", "10", "50", "100", "500", "1000") }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.quick_amounts_label),
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            items(presets) { amount ->
                val isSelected = activeUsdRaw == amount
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(
                                    listOf(
                                        TurquoisePrimary.copy(alpha = 0.28f),
                                        CyanAccent.copy(alpha = 0.18f),
                                    ),
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(GlassFillTop, GlassFillBottom),
                                )
                            },
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) CyanAccent.copy(alpha = 0.75f) else GlassBorderIdle.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = CyanAccent),
                            onClick = { onQuickAmountSelected(amount) },
                        )
                        .testTag("quick_usd_$amount")
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "$${CurrencyMath.formatWithThousands(amount)}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isSelected) TextPrimary else TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderBrandingBar(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                TurquoisePrimary.copy(alpha = 0.30f),
                                SkyCyan.copy(alpha = 0.16f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.2.dp,
                        color = CyanAccent.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CurrencyExchange,
                    contentDescription = stringResource(R.string.app_name),
                    tint = TurquoisePrimary,
                    modifier = Modifier.size(25.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            color = TurquoisePrimary.copy(alpha = 0.12f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, TurquoisePrimary.copy(alpha = 0.38f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(TurquoisePrimary),
                )
                Text(
                    text = stringResource(R.string.offline_badge),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = TurquoisePrimary,
                    maxLines = 1,
                )
            }
        }
    }
}
