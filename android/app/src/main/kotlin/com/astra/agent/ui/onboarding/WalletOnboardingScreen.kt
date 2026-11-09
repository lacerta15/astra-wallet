package com.astra.agent.ui.onboarding

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.astra.agent.R
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechDivider
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.core.i18n.AppLanguage
import com.astra.agent.core.i18n.LanguageManager
import com.astra.agent.core.i18n.LocalAstraLanguage
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.device.wallet.AstraWalletManager
import com.astra.agent.ui.theme.AstraAccentLime
import com.astra.agent.ui.theme.AstraBackground
import com.astra.agent.ui.theme.AstraBorder
import com.astra.agent.ui.theme.AstraBorderSubtle
import com.astra.agent.ui.theme.AstraNegative
import com.astra.agent.ui.theme.AstraPositive
import com.astra.agent.ui.theme.AstraSurfaceElevated
import com.astra.agent.ui.theme.AstraSurfacePrimary
import com.astra.agent.ui.theme.AstraSurfaceSecondary
import com.astra.agent.ui.theme.AstraTextMuted
import com.astra.agent.ui.theme.AstraTextPrimary
import com.astra.agent.ui.theme.AstraTextSecondary
import com.astra.agent.ui.theme.AstraWarning

enum class OnboardingStep {
    WELCOME,
    CREATE_BACKUP,
    IMPORT_INPUT
}

@Composable
fun WalletOnboardingScreen(
    onWalletReady: (walletAddress: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val strings = LocalAstraStrings.current
    val currentLang = LocalAstraLanguage.current
    val clipboard = LocalClipboardManager.current

    var currentStep by remember { mutableStateOf(OnboardingStep.WELCOME) }
    var generatedWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var activeAddress by remember { mutableStateOf("") }
    var isPhraseCopied by remember { mutableStateOf(false) }
    var isBackedUpChecked by remember { mutableStateOf(false) }

    // Import states
    var importType by remember { mutableIntStateOf(0) } // 0: Mnemonic, 1: Private Key
    var importInputText by remember { mutableStateOf("") }
    var importErrorMessage by remember { mutableStateOf<String?>(null) }

    Crossfade(targetState = currentStep, label = "OnboardingTransition") { step ->
        when (step) {
            OnboardingStep.WELCOME -> {
                WelcomeView(
                    strings = strings,
                    currentLang = currentLang,
                    onSelectLanguage = { lang -> LanguageManager.setLanguage(context, lang) },
                    onCreateWallet = {
                        val (pubKey, words) = AstraWalletManager.createNewWallet(context)
                        activeAddress = pubKey
                        generatedWords = words
                        currentStep = OnboardingStep.CREATE_BACKUP
                    },
                    onImportWallet = {
                        importInputText = ""
                        importErrorMessage = null
                        currentStep = OnboardingStep.IMPORT_INPUT
                    },
                    onDemoMode = {
                        val pubKey = AstraWalletManager.initializeDemoWallet(context)
                        onWalletReady(pubKey)
                    }
                )
            }

            OnboardingStep.CREATE_BACKUP -> {
                BackupPhraseView(
                    words = generatedWords,
                    address = activeAddress,
                    strings = strings,
                    isCopied = isPhraseCopied,
                    isBackedUpChecked = isBackedUpChecked,
                    onBack = { currentStep = OnboardingStep.WELCOME },
                    onCopy = {
                        clipboard.setText(AnnotatedString(generatedWords.joinToString(" ")))
                        isPhraseCopied = true
                    },
                    onCheckedChange = { isBackedUpChecked = it },
                    onConfirm = {
                        if (isBackedUpChecked) {
                            onWalletReady(activeAddress)
                        }
                    }
                )
            }

            OnboardingStep.IMPORT_INPUT -> {
                ImportWalletView(
                    strings = strings,
                    importType = importType,
                    inputText = importInputText,
                    errorMessage = importErrorMessage,
                    onBack = { currentStep = OnboardingStep.WELCOME },
                    onTypeChange = {
                        importType = it
                        importErrorMessage = null
                    },
                    onTextChange = {
                        importInputText = it
                        importErrorMessage = null
                    },
                    onPaste = {
                        val clip = clipboard.getText()?.text ?: ""
                        importInputText = clip
                    },
                    onConfirmImport = {
                        if (importType == 0) {
                            // Mnemonic
                            val res = AstraWalletManager.importWalletFromMnemonic(context, importInputText)
                            res.fold(
                                onSuccess = { pubKey -> onWalletReady(pubKey) },
                                onFailure = { importErrorMessage = strings.invalidMnemonicError }
                            )
                        } else {
                            // Private Key
                            val res = AstraWalletManager.importWalletFromPrivateKey(context, importInputText)
                            res.fold(
                                onSuccess = { pubKey -> onWalletReady(pubKey) },
                                onFailure = { importErrorMessage = strings.invalidKeyError }
                            )
                        }
                    }
                )
            }
        }
    }
}

// ============================================================================
// 1. Welcome View (Create vs Import)
// ============================================================================

@Composable
private fun WelcomeView(
    strings: com.astra.agent.core.i18n.AstraStrings,
    currentLang: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCreateWallet: () -> Unit,
    onImportWallet: () -> Unit,
    onDemoMode: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Bar: Language pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.5.dp, AstraBorder, RoundedCornerShape(8.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppLanguage.values().forEach { lang ->
                    val isSel = currentLang == lang
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) AstraSurfaceElevated else Color.Transparent)
                            .clickable { onSelectLanguage(lang) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${lang.flag} ${lang.code.uppercase()}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) AstraAccentLime else AstraTextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Center: ASTRA Geometric Brand Emblem
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AstraSurfaceElevated,
                                AstraSurfacePrimary,
                                Color(0xFF090B0E)
                            )
                        )
                    )
                    .border(1.5.dp, AstraAccentLime, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.astra_logo_emblem),
                    contentDescription = "ASTRA Official Logo",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = strings.onboardingWelcomeTitle,
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = AstraTextPrimary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = strings.onboardingWelcomeSubtitle,
                fontSize = 12.sp,
                color = AstraTextMuted,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Security Badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecurityPill("StrongBox TEE")
                SecurityPill("Non-Custodial")
                SecurityPill("Solana Mainnet")
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Actions: 2 Big Cards
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Card 1: Create New Wallet
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraAccentLime,
                borderWidth = 1.2.dp,
                contentPadding = 16.dp,
                modifier = Modifier.clickable { onCreateWallet() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstraSurfaceElevated)
                            .border(1.dp, AstraAccentLime.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.AddCard, contentDescription = null, tint = AstraAccentLime, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.btnCreateWallet,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = strings.btnCreateWalletDesc,
                            fontSize = 11.sp,
                            color = AstraTextSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Card 2: Import Existing Wallet
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 16.dp,
                modifier = Modifier.clickable { onImportWallet() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AstraSurfaceSecondary)
                            .border(0.5.dp, AstraBorder, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = AstraTextSecondary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.btnImportWallet,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = strings.btnImportWalletDesc,
                            fontSize = 11.sp,
                            color = AstraTextSecondary,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Bottom link: Demo quickstart
        TextButton(onClick = onDemoMode) {
            Text(
                text = strings.demoQuickstart,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = AstraTextMuted
            )
        }
    }
}

// ============================================================================
// 2. Backup Phrase View (12 Words)
// ============================================================================

@Composable
private fun BackupPhraseView(
    words: List<String>,
    address: String,
    strings: com.astra.agent.core.i18n.AstraStrings,
    isCopied: Boolean,
    isBackedUpChecked: Boolean,
    onBack: () -> Unit,
    onCopy: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Header with Back
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = AstraTextPrimary)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.recoveryPhraseTitle,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Warning Notice
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraWarning.copy(alpha = 0.5f),
                contentPadding = 12.dp
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = AstraWarning, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.recoveryPhraseWarning,
                        fontSize = 11.sp,
                        color = AstraWarning,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 12-Word Grid
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 12.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val rows = words.chunked(3)
                    rows.forEachIndexed { rowIndex, rowWords ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowWords.forEachIndexed { colIndex, word ->
                                val index = rowIndex * 3 + colIndex + 1
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(AstraSurfaceElevated)
                                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 7.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "$index.",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraAccentLime
                                        )
                                        Text(
                                            text = word,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AstraTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Copy Button
            FintechSecondaryButton(
                text = if (isCopied) strings.phraseCopied else strings.btnCopyPhrase,
                onClick = onCopy,
                height = 38.dp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Derived Solana Public Key Preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(AstraSurfaceSecondary)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Solana Address:",
                    fontSize = 10.sp,
                    color = AstraTextMuted
                )
                Text(
                    text = "${address.take(6)}...${address.takeLast(6)}",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraAccentLime
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Checkbox & CTA
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onCheckedChange(!isBackedUpChecked) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isBackedUpChecked,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AstraAccentLime,
                        checkmarkColor = Color.Black,
                        uncheckedColor = AstraBorder
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.checkboxSavedPhrase,
                    fontSize = 11.sp,
                    color = AstraTextSecondary,
                    lineHeight = 15.sp
                )
            }

            FintechPrimaryButton(
                text = strings.btnCompleteSetup,
                onClick = onConfirm,
                enabled = isBackedUpChecked,
                height = 42.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ============================================================================
// 3. Import Wallet View
// ============================================================================

@Composable
private fun ImportWalletView(
    strings: com.astra.agent.core.i18n.AstraStrings,
    importType: Int,
    inputText: String,
    errorMessage: String?,
    onBack: () -> Unit,
    onTypeChange: (Int) -> Unit,
    onTextChange: (String) -> Unit,
    onPaste: () -> Unit,
    onConfirmImport: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = AstraTextPrimary)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.btnImportWallet,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tab Selector: Mnemonic vs Private Key
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AstraSurfacePrimary)
                    .border(0.5.dp, AstraBorder, RoundedCornerShape(8.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (importType == 0) AstraSurfaceElevated else Color.Transparent)
                        .clickable { onTypeChange(0) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.tabMnemonic,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (importType == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (importType == 0) AstraAccentLime else AstraTextMuted
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (importType == 1) AstraSurfaceElevated else Color.Transparent)
                        .clickable { onTypeChange(1) }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.tabPrivateKey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (importType == 1) FontWeight.Bold else FontWeight.Normal,
                        color = if (importType == 1) AstraAccentLime else AstraTextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input Card
            FintechCard(
                backgroundColor = AstraSurfacePrimary,
                borderColor = AstraBorder,
                contentPadding = 14.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (importType == 0) "SECRET PHRASE" else "PRIVATE KEY",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = AstraTextSecondary
                        )

                        TextButton(onClick = onPaste) {
                            Icon(imageVector = Icons.Default.ContentPaste, contentDescription = null, tint = AstraAccentLime, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PASTE", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AstraAccentLime)
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = onTextChange,
                        placeholder = {
                            Text(
                                text = if (importType == 0) strings.inputPhrasePlaceholder else strings.inputKeyPlaceholder,
                                fontSize = 11.sp,
                                color = AstraTextMuted
                            )
                        },
                        minLines = if (importType == 0) 4 else 3,
                        maxLines = 6,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AstraAccentLime,
                            unfocusedBorderColor = AstraBorder,
                            focusedTextColor = AstraTextPrimary,
                            unfocusedTextColor = AstraTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    errorMessage?.let { err ->
                        Text(
                            text = err,
                            fontSize = 11.sp,
                            color = AstraNegative,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // CTA
        FintechPrimaryButton(
            text = strings.btnRestoreWallet,
            onClick = onConfirmImport,
            enabled = inputText.trim().isNotEmpty(),
            height = 42.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SecurityPill(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(AstraSurfaceElevated)
            .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            color = AstraPositive
        )
    }
}

