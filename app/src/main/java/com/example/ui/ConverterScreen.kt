package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.converter.CurrencyField
import com.example.converter.CurrencyMath
import com.example.ui.components.CurrencyConnectorDivider
import com.example.ui.components.CurrencyInputCard
import com.example.ui.components.ExchangeRateCard
import com.example.ui.components.HeaderBrandingBar
import com.example.ui.components.QuickAmountStrip
import com.example.ui.theme.BgNavyDeep
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldUsd
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.GlassBorderIdle
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoisePrimary
import kotlinx.coroutines.launch

@Composable
fun ConverterScreen(
    viewModel: ConverterViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val clearedMsg = stringResource(R.string.cleared_feedback)
    val resetMsg = stringResource(R.string.reset_rate_feedback)

    fun copyAmountToClipboard(label: String, rawValue: String) {
        if (rawValue.isEmpty()) return
        val formatted = CurrencyMath.formatWithThousands(rawValue)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, formatted))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = context.getString(R.string.copied_feedback, "$formatted $label"),
                duration = SnackbarDuration.Short,
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian),
    ) {
        // Luxury dark navy/turquoise aurora background image
        Image(
            painter = painterResource(id = R.drawable.img_ambient_bg_1797916447510),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.85f,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle atmospheric veil so frosted glass cards maintain sharp white/silver contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BgObsidian.copy(alpha = 0.25f),
                            BgObsidian.copy(alpha = 0.45f),
                            BgObsidian.copy(alpha = 0.65f),
                        ),
                    ),
                ),
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) { data ->
                    Snackbar(
                        containerColor = BgNavyDeep.copy(alpha = 0.96f),
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(bottom = 4.dp),
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TurquoisePrimary,
                        )
                    }
                }
            },
        ) { _ ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .imePadding(),
                contentAlignment = Alignment.TopCenter,
            ) {
                val isWideLayout = maxWidth >= 700.dp
                val scrollState = rememberScrollState()

                if (isWideLayout) {
                    // Canonical two-pane supporting layout for tablets & unfolded foldables
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1040.dp)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        HeaderBrandingBar()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1.15f),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CurrencyCardsStack(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onCopy = ::copyAmountToClipboard,
                                )
                            }

                            Column(
                                modifier = Modifier.weight(0.85f),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                QuickAmountStrip(
                                    activeUsdRaw = uiState.usdText,
                                    onQuickAmountSelected = viewModel::onQuickUsdSelected,
                                )
                                ExchangeRateCard(
                                    oldRateText = uiState.oldRateText,
                                    newRateText = uiState.newRateText,
                                    activeRateField = uiState.activeRateField,
                                    isRateValid = uiState.isRateValid,
                                    isDefaultRate = uiState.isDefaultRate,
                                    summaryNewRate = uiState.formattedNewRateSummary,
                                    summaryOldRate = uiState.formattedOldRateSummary,
                                    onOldRateChange = viewModel::onOldRateChanged,
                                    onNewRateChange = viewModel::onNewRateChanged,
                                    onRateFieldFocused = viewModel::onRateFieldFocused,
                                )
                                ActionButtonsRow(
                                    hasAnyAmount = uiState.hasAnyAmount,
                                    isDefaultRate = uiState.isDefaultRate,
                                    onClearAll = {
                                        focusManager.clearFocus()
                                        viewModel.onClearAllAmounts()
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(clearedMsg, duration = SnackbarDuration.Short)
                                        }
                                    },
                                    onResetRate = {
                                        focusManager.clearFocus()
                                        viewModel.onResetRateToDefault()
                                        scope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            snackbarHostState.showSnackbar(resetMsg, duration = SnackbarDuration.Short)
                                        }
                                    },
                                )
                            }
                        }
                    }
                } else {
                    // Sleek handheld layout
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 580.dp)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        HeaderBrandingBar()

                        ExchangeRateCard(
                            oldRateText = uiState.oldRateText,
                            newRateText = uiState.newRateText,
                            activeRateField = uiState.activeRateField,
                            isRateValid = uiState.isRateValid,
                            isDefaultRate = uiState.isDefaultRate,
                            summaryNewRate = uiState.formattedNewRateSummary,
                            summaryOldRate = uiState.formattedOldRateSummary,
                            onOldRateChange = viewModel::onOldRateChanged,
                            onNewRateChange = viewModel::onNewRateChanged,
                            onRateFieldFocused = viewModel::onRateFieldFocused,
                        )

                        QuickAmountStrip(
                            activeUsdRaw = uiState.usdText,
                            onQuickAmountSelected = viewModel::onQuickUsdSelected,
                        )

                        CurrencyCardsStack(
                            uiState = uiState,
                            viewModel = viewModel,
                            onCopy = ::copyAmountToClipboard,
                        )

                        ActionButtonsRow(
                            hasAnyAmount = uiState.hasAnyAmount,
                            isDefaultRate = uiState.isDefaultRate,
                            onClearAll = {
                                focusManager.clearFocus()
                                viewModel.onClearAllAmounts()
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(clearedMsg, duration = SnackbarDuration.Short)
                                }
                            },
                            onResetRate = {
                                focusManager.clearFocus()
                                viewModel.onResetRateToDefault()
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(resetMsg, duration = SnackbarDuration.Short)
                                }
                            },
                        )

                        Text(
                            text = stringResource(R.string.action_swap_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 10.dp),
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CurrencyCardsStack(
    uiState: ConverterUiState,
    viewModel: ConverterViewModel,
    onCopy: (String, String) -> Unit,
) {
    val usdLabel = stringResource(R.string.currency_usd_code)
    val newSypLabel = "${stringResource(R.string.currency_new_syp_badge)} SYP"
    val oldSypLabel = "${stringResource(R.string.currency_old_syp_badge)} SYP"

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CurrencyInputCard(
            title = stringResource(R.string.currency_usd_title),
            subtitle = stringResource(R.string.currency_usd_subtitle),
            badgeText = stringResource(R.string.currency_usd_code),
            symbol = stringResource(R.string.currency_usd_symbol),
            accentColor = EmeraldUsd,
            rawValue = uiState.usdText,
            isActive = uiState.activeField == CurrencyField.USD,
            fieldTestTag = "input_usd",
            copyTestTag = "copy_usd_button",
            clearTestTag = "clear_usd_button",
            onValueChange = { viewModel.onAmountChanged(CurrencyField.USD, it) },
            onFocused = { viewModel.onFieldFocused(CurrencyField.USD) },
            onClearField = { viewModel.onClearSingleField(CurrencyField.USD) },
            onCopyValue = { onCopy(usdLabel, uiState.usdText) },
        )

        CurrencyConnectorDivider(accentColor = TurquoisePrimary)

        CurrencyInputCard(
            title = stringResource(R.string.currency_new_syp_title),
            subtitle = stringResource(R.string.currency_new_syp_subtitle),
            badgeText = stringResource(R.string.currency_new_syp_badge),
            symbol = "ل.س",
            accentColor = CyanAccent,
            rawValue = uiState.newSypText,
            isActive = uiState.activeField == CurrencyField.NEW_SYP,
            fieldTestTag = "input_new_syp",
            copyTestTag = "copy_new_syp_button",
            clearTestTag = "clear_new_syp_button",
            onValueChange = { viewModel.onAmountChanged(CurrencyField.NEW_SYP, it) },
            onFocused = { viewModel.onFieldFocused(CurrencyField.NEW_SYP) },
            onClearField = { viewModel.onClearSingleField(CurrencyField.NEW_SYP) },
            onCopyValue = { onCopy(newSypLabel, uiState.newSypText) },
        )

        CurrencyConnectorDivider(accentColor = SkyCyan)

        CurrencyInputCard(
            title = stringResource(R.string.currency_old_syp_title),
            subtitle = stringResource(R.string.currency_old_syp_subtitle),
            badgeText = stringResource(R.string.currency_old_syp_badge),
            symbol = "ل.س",
            accentColor = SkyCyan,
            rawValue = uiState.oldSypText,
            isActive = uiState.activeField == CurrencyField.OLD_SYP,
            fieldTestTag = "input_old_syp",
            copyTestTag = "copy_old_syp_button",
            clearTestTag = "clear_old_syp_button",
            onValueChange = { viewModel.onAmountChanged(CurrencyField.OLD_SYP, it) },
            onFocused = { viewModel.onFieldFocused(CurrencyField.OLD_SYP) },
            onClearField = { viewModel.onClearSingleField(CurrencyField.OLD_SYP) },
            onCopyValue = { onCopy(oldSypLabel, uiState.oldSypText) },
        )
    }
}

@Composable
private fun ActionButtonsRow(
    hasAnyAmount: Boolean,
    isDefaultRate: Boolean,
    onClearAll: () -> Unit,
    onResetRate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onClearAll,
            enabled = hasAnyAmount,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (hasAnyAmount) CoralError.copy(alpha = 0.55f) else GlassBorderIdle.copy(alpha = 0.35f),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (hasAnyAmount) CoralError.copy(alpha = 0.12f) else BgNavyDeep.copy(alpha = 0.45f),
                contentColor = CoralError,
                disabledContainerColor = BgNavyDeep.copy(alpha = 0.30f),
                disabledContentColor = TextMuted.copy(alpha = 0.5f),
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 52.dp)
                .testTag("clear_all_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.action_clear_amounts),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                maxLines = 1,
            )
        }

        OutlinedButton(
            onClick = onResetRate,
            enabled = !isDefaultRate,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (!isDefaultRate) GlassBorderCyan.copy(alpha = 0.65f) else GlassBorderIdle.copy(alpha = 0.35f),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (!isDefaultRate) TurquoisePrimary.copy(alpha = 0.14f) else BgNavyDeep.copy(alpha = 0.45f),
                contentColor = TurquoisePrimary,
                disabledContainerColor = BgNavyDeep.copy(alpha = 0.30f),
                disabledContentColor = TextSecondary.copy(alpha = 0.45f),
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 52.dp)
                .testTag("reset_rate_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.action_reset_rate),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                maxLines = 1,
            )
        }
    }
}
