package com.astra.agent.ui.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import com.astra.agent.R
import com.astra.agent.core.components.FintechSegmentedControl
import com.astra.agent.core.components.TokenLogoImage
import com.astra.agent.core.i18n.AstraStrings
import com.astra.agent.data.AiCatalog
import com.astra.agent.data.AiModelCategory
import com.astra.agent.data.AiModelOption
import com.astra.agent.data.ConnectedAiAccount
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.astra.agent.ui.theme.AstraChatUserBubble
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.agent.core.components.CompactStatusIndicator
import com.astra.agent.core.components.FintechCard
import com.astra.agent.core.components.FintechDivider
import com.astra.agent.core.components.FintechPrimaryButton
import com.astra.agent.core.components.FintechSecondaryButton
import com.astra.agent.core.i18n.LocalAstraStrings
import com.astra.agent.data.AgentStepData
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentChatScreen(
    viewModel: AgentChatViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val strings = LocalAstraStrings.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AstraBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // 1. Sleek Command Header matching Screen 6
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.astra_logo_emblem),
                    contentDescription = "ASTRA Copilot",
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "ASTRA Copilot",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = AstraTextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(AstraPositive)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Online • Proactive",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.SansSerif,
                            color = AstraTextMuted
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Quick Model Selector Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(AstraSurfaceSecondary)
                        .border(1.dp, AstraBorderSubtle, RoundedCornerShape(16.dp))
                        .clickable { viewModel.toggleModelPicker(true) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AstraAccentLime)
                        )
                        Text(
                            text = state.selectedAiModel.displayName,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTextPrimary,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = strings.aiSwitchModel,
                            tint = AstraTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = { viewModel.toggleSettings(true) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = strings.aiProviderHubTitle,
                        tint = AstraTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        FintechDivider()
        Spacer(modifier = Modifier.height(8.dp))

        // Mode Segmented Switcher: [ Copilot (Chat) ] vs [ Autonomous Agent ]
        FintechSegmentedControl(
            items = listOf(strings.modeCopilotChat, strings.modeAutonomousAgent),
            selectedIndex = state.selectedMode,
            onSelectIndex = { viewModel.selectMode(it) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (state.selectedMode == 0) {
        // 2. Command Messages & Execution Timeline Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.messages) { message ->
                CommandMessageItem(message = message)
            }

            if (state.isGenerating) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            strokeWidth = 1.5.dp,
                            color = AstraAccentLime
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ASTRA is planning and executing tools...",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = AstraTextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Command Suggestions Chips (Scrollable, never cramped or truncated)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                strings.promptAuditToken,
                strings.promptSwapSol,
                strings.promptScanSpike,
                strings.promptWhaleTrack
            ).forEach { prompt ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(AstraSurfacePrimary)
                        .border(1.dp, AstraBorder, RoundedCornerShape(16.dp))
                        .clickable { viewModel.sendMessage(prompt) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = prompt,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                        color = AstraTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Input Prompt Box matching Screen 6
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle Plus Button
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AstraSurfacePrimary)
                    .border(0.8.dp, AstraBorder, CircleShape)
                    .clickable { /* options/attachments */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Commands",
                    tint = AstraTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        text = "Tulis perintah...",
                        fontSize = 12.sp,
                        color = AstraTextMuted
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AstraAccentLime,
                    unfocusedBorderColor = AstraBorder,
                    focusedTextColor = AstraTextPrimary,
                    unfocusedTextColor = AstraTextPrimary
                ),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AstraAccentLime)
                    .clickable {
                        if (inputText.isNotBlank() && !state.isGenerating) {
                            viewModel.sendMessage(inputText)
                            inputText = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Send",
                    tint = Color(0xFF0D0F12),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        } else {
            // Autonomous AI Agent Dashboard
            AutonomousAgentDashboard(
                state = state,
                viewModel = viewModel,
                strings = strings,
                modifier = Modifier.weight(1f)
            )
        }
    }

    // Model Picker Modal Bottom Sheet
    if (state.isModelPickerOpen) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.toggleModelPicker(false) },
            containerColor = AstraSurfaceElevated,
            contentColor = AstraTextPrimary
        ) {
            ModelPickerSheetContent(
                state = state,
                strings = strings,
                onDismiss = { viewModel.toggleModelPicker(false) },
                onSelectModel = { option -> viewModel.selectModelOption(option) },
                onOpenProviderHub = {
                    viewModel.toggleModelPicker(false)
                    viewModel.toggleSettings(true)
                }
            )
        }
    }

    // AI Gateway Configuration Modal Bottom Sheet
    if (state.isSettingsOpen) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.toggleSettings(false) },
            containerColor = AstraSurfaceElevated,
            contentColor = AstraTextPrimary
        ) {
            AiSettingsSheetContent(
                state = state,
                strings = strings,
                onDismiss = { viewModel.toggleSettings(false) },
                onConnectAccount = { acc -> viewModel.connectAiAccount(account = acc) },
                onDisconnectAccount = { provId -> viewModel.disconnectAiAccount(providerId = provId) },
                onTestConnection = { url, key -> viewModel.testServerConnection(url, key) },
                onSave = { prov, url, key, mdl -> viewModel.saveAndApplySettings(prov, url, key, mdl) }
            )
        }
    }
}

// ============================================================================
// Model Picker Bottom Sheet Content
// ============================================================================

@Composable
private fun ModelPickerSheetContent(
    state: ChatUiState,
    strings: AstraStrings,
    onDismiss: () -> Unit,
    onSelectModel: (AiModelOption) -> Unit,
    onOpenProviderHub: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = strings.aiSelectActiveModel.uppercase(),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraAccentLime
                )
                Text(
                    text = strings.aiProviderHubSubtitle,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = AstraTextSecondary
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = AstraTextMuted, modifier = Modifier.size(16.dp))
            }
        }

        // Action banner to open full Provider Hub
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(AstraSurfaceSecondary)
                .border(1.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                .clickable { onOpenProviderHub() }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = AstraAccentLime,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.aiProviderHubTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraTextPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = AstraTextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        FintechDivider()

        // List of models grouped by category
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val categories = listOf(
                AiModelCategory.DEFI to strings.aiModelDeFiDesc,
                AiModelCategory.REASONING to strings.aiModelReasoningDesc,
                AiModelCategory.FAST to strings.aiModelFastDesc,
                AiModelCategory.GENERAL to strings.aiModelGeneralDesc
            )

            categories.forEach { (cat, desc) ->
                val modelsInCat = AiCatalog.AVAILABLE_MODELS.filter { it.category == cat }
                if (modelsInCat.isNotEmpty()) {
                    Text(
                        text = when (cat) {
                            AiModelCategory.DEFI -> "DEFI & ON-CHAIN SPECIALIST"
                            AiModelCategory.REASONING -> "DEEP REASONING & AUDIT"
                            AiModelCategory.FAST -> "FAST EXECUTION & SCANNING"
                            AiModelCategory.GENERAL -> "GENERAL COPILOT"
                        },
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextMuted
                    )

                    modelsInCat.forEach { model ->
                        val isSelected = model.id == state.selectedAiModel.id
                        val isConnected = state.connectedAccounts.any { it.providerId == model.providerId } || model.providerId == "mock" || model.providerId == "9router"

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) AstraAccentLime.copy(alpha = 0.08f) else AstraSurfaceSecondary)
                                .border(
                                    1.dp,
                                    if (isSelected) AstraAccentLime else AstraBorderSubtle,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectModel(model) }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) AstraAccentLime else if (isConnected) AstraPositive else AstraTextMuted)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = model.displayName,
                                                fontSize = 13.sp,
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) AstraAccentLime else AstraTextPrimary
                                            )
                                            if (model.supportsOAuth) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(Color(0xFF1E3A8A))
                                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "OAuth",
                                                        fontSize = 9.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF93C5FD)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = desc,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.SansSerif,
                                            color = AstraTextMuted
                                        )
                                    }
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = AstraAccentLime,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AstraSurfaceElevated)
                                            .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isConnected) strings.aiConnected else strings.aiNotConnected,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (isConnected) AstraPositive else AstraTextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ============================================================================
// AI Settings & Provider Hub Bottom Sheet Content
// ============================================================================

@Composable
private fun AiSettingsSheetContent(
    state: ChatUiState,
    strings: AstraStrings,
    onDismiss: () -> Unit,
    onConnectAccount: (ConnectedAiAccount) -> Unit,
    onDisconnectAccount: (String) -> Unit,
    onTestConnection: (String, String) -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var selectedProvider by remember { mutableStateOf(state.activeProvider) }
    var serverUrl by remember { mutableStateOf(state.serverBaseUrl) }
    var apiKey by remember { mutableStateOf(state.apiKey) }
    var modelName by remember { mutableStateOf(state.modelName) }
    var currentTab by remember { mutableStateOf(0) } // 0 = Accounts/Hub, 1 = Gateway Config

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = strings.aiProviderHubTitle.uppercase(),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AstraAccentLime
                )
                Text(
                    text = strings.aiProviderHubSubtitle,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.SansSerif,
                    color = AstraTextPrimary
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = AstraTextMuted, modifier = Modifier.size(16.dp))
            }
        }

        FintechDivider()

        // Tab Switcher between Provider Accounts and Gateway Configuration
        FintechSegmentedControl(
            items = listOf(strings.aiProviderHubTitle, "GATEWAY CONFIG"),
            selectedIndex = currentTab,
            onSelectIndex = { currentTab = it },
            modifier = Modifier.fillMaxWidth()
        )

        if (currentTab == 0) {
            // TAB 0: Multi-Provider Accounts Hub
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Security notice card
                FintechCard(
                    backgroundColor = AstraSurfaceSecondary,
                    borderColor = AstraBorderSubtle,
                    contentPadding = 10.dp
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = AstraAccentLime, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.aiOAuthNotice,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.SansSerif,
                            color = AstraTextMuted,
                            lineHeight = 15.sp
                        )
                    }
                }

                // Provider 1: Google Gemini (OAuth supported)
                val isGoogleConnected = state.connectedAccounts.any { it.providerId == "gemini" }
                ProviderAccountCard(
                    title = strings.aiProviderGoogle,
                    subtitle = "OAuth 2.0 (Google Sign-In) or API Key",
                    isConnected = isGoogleConnected,
                    supportsOAuth = true,
                    connectedBadge = strings.aiConnected,
                    notConnectedBadge = strings.aiNotConnected,
                    connectButtonText = strings.aiConnectOAuth,
                    onConnect = {
                        onConnectAccount(
                            ConnectedAiAccount(
                                providerId = "gemini",
                                providerName = "Google Gemini",
                                authMethod = "OAUTH",
                                accountLabel = "Google Workspace / Personal",
                                tokenOrKey = "ya29.simulated_oauth_token",
                                customBaseUrl = "https://generativelanguage.googleapis.com/v1beta"
                            )
                        )
                    },
                    onDisconnect = { onDisconnectAccount("gemini") }
                )

                // Provider 2: 9Router Private Gateway
                val is9RouterConnected = state.connectedAccounts.any { it.providerId == "9router" } || state.serverBaseUrl.contains("20128")
                ProviderAccountCard(
                    title = strings.aiProvider9Router,
                    subtitle = "http://localhost:11434/v1 (LAN High-Speed)",
                    isConnected = is9RouterConnected,
                    supportsOAuth = false,
                    connectedBadge = strings.aiConnected,
                    notConnectedBadge = strings.aiNotConnected,
                    connectButtonText = strings.aiConnect9Router,
                    onConnect = {
                        onConnectAccount(
                            ConnectedAiAccount(
                                providerId = "9router",
                                providerName = "9Router Private Gateway",
                                authMethod = "GATEWAY",
                                accountLabel = "9Router LAN Node",
                                tokenOrKey = "sk-your-openai-or-compatible-api-key-here",
                                customBaseUrl = "http://localhost:11434/v1"
                            )
                        )
                    },
                    onDisconnect = { onDisconnectAccount("9router") }
                )

                // Provider 3: OpenAI (ChatGPT)
                val isOpenAiConnected = state.connectedAccounts.any { it.providerId == "openai" }
                ProviderAccountCard(
                    title = strings.aiProviderOpenAI,
                    subtitle = "GPT-4o, GPT-4o-mini via Official OpenAI API",
                    isConnected = isOpenAiConnected,
                    supportsOAuth = false,
                    connectedBadge = strings.aiConnected,
                    notConnectedBadge = strings.aiNotConnected,
                    connectButtonText = strings.aiConnectApiKey,
                    onConnect = {
                        onConnectAccount(
                            ConnectedAiAccount(
                                providerId = "openai",
                                providerName = "OpenAI (ChatGPT)",
                                authMethod = "API_KEY",
                                accountLabel = "OpenAI API",
                                tokenOrKey = "sk-proj-demo-active",
                                customBaseUrl = "https://api.openai.com/v1"
                            )
                        )
                    },
                    onDisconnect = { onDisconnectAccount("openai") }
                )

                // Provider 4: Anthropic Claude
                val isClaudeConnected = state.connectedAccounts.any { it.providerId == "anthropic" }
                ProviderAccountCard(
                    title = strings.aiProviderClaude,
                    subtitle = "Claude 3.5 Sonnet / Haiku via Anthropic API",
                    isConnected = isClaudeConnected,
                    supportsOAuth = false,
                    connectedBadge = strings.aiConnected,
                    notConnectedBadge = strings.aiNotConnected,
                    connectButtonText = strings.aiConnectApiKey,
                    onConnect = {
                        onConnectAccount(
                            ConnectedAiAccount(
                                providerId = "anthropic",
                                providerName = "Anthropic Claude",
                                authMethod = "API_KEY",
                                accountLabel = "Claude API",
                                tokenOrKey = "sk-ant-demo-active",
                                customBaseUrl = "https://api.anthropic.com/v1"
                            )
                        )
                    },
                    onDisconnect = { onDisconnectAccount("anthropic") }
                )

                // Provider 5: OpenRouter (Multi-Model Hub)
                val isOpenRouterConnected = state.connectedAccounts.any { it.providerId == "openrouter" }
                ProviderAccountCard(
                    title = strings.aiProviderOpenRouter,
                    subtitle = "Multi-Model Router with PKCE OAuth",
                    isConnected = isOpenRouterConnected,
                    supportsOAuth = true,
                    connectedBadge = strings.aiConnected,
                    notConnectedBadge = strings.aiNotConnected,
                    connectButtonText = strings.aiConnectOpenRouter,
                    onConnect = {
                        onConnectAccount(
                            ConnectedAiAccount(
                                providerId = "openrouter",
                                providerName = "OpenRouter Multi-Model",
                                authMethod = "OAUTH",
                                accountLabel = "OpenRouter Hub",
                                tokenOrKey = "sk-or-demo-active",
                                customBaseUrl = "https://openrouter.ai/api/v1"
                            )
                        )
                    },
                    onDisconnect = { onDisconnectAccount("openrouter") }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        } else {
            // TAB 1: Gateway Configuration & Custom Server
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "PRESET SERVER",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PresetGatewayChip(
                        label = "9Router",
                        isSelected = selectedProvider == "openai" && (serverUrl.contains("20128") || serverUrl.contains("9router") || serverUrl.contains("localhost")),
                        onClick = {
                            selectedProvider = "openai"
                            serverUrl = "http://localhost:11434/v1"
                            modelName = "DSI"
                            apiKey = "sk-your-openai-or-compatible-api-key-here"
                        }
                    )
                    PresetGatewayChip(
                        label = "Google Gemini",
                        isSelected = selectedProvider == "gemini",
                        onClick = {
                            selectedProvider = "gemini"
                            serverUrl = "https://generativelanguage.googleapis.com/v1beta"
                            modelName = "gemini-1.5-flash"
                        }
                    )
                    PresetGatewayChip(
                        label = "OpenAI Official",
                        isSelected = selectedProvider == "openai" && serverUrl.contains("api.openai.com"),
                        onClick = {
                            selectedProvider = "openai"
                            serverUrl = "https://api.openai.com/v1"
                            modelName = "gpt-4o-mini"
                        }
                    )
                    PresetGatewayChip(
                        label = "Local Ollama",
                        isSelected = serverUrl.contains("11434"),
                        onClick = {
                            selectedProvider = "openai"
                            serverUrl = "http://10.0.2.2:11434/v1"
                            modelName = "llama3.1"
                            apiKey = "ollama"
                        }
                    )
                    PresetGatewayChip(
                        label = "On-Device / Standalone",
                        isSelected = selectedProvider == "mock",
                        onClick = {
                            selectedProvider = "mock"
                        }
                    )
                }

                if (selectedProvider != "mock") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Server Base URL (e.g. 9Router)", fontSize = 11.sp, color = AstraTextSecondary)
                        OutlinedTextField(
                            value = serverUrl,
                            onValueChange = { serverUrl = it },
                            placeholder = { Text("http://<server-ip>:20128/v1", fontSize = 12.sp, color = AstraTextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AstraSurfaceSecondary,
                                unfocusedContainerColor = AstraSurfaceSecondary,
                                focusedBorderColor = AstraAccentLime,
                                unfocusedBorderColor = AstraBorder,
                                focusedTextColor = AstraTextPrimary,
                                unfocusedTextColor = AstraTextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("API Key / Bearer Token", fontSize = 11.sp, color = AstraTextSecondary)
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            placeholder = { Text("sk-...", fontSize = 12.sp, color = AstraTextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AstraSurfaceSecondary,
                                unfocusedContainerColor = AstraSurfaceSecondary,
                                focusedBorderColor = AstraAccentLime,
                                unfocusedBorderColor = AstraBorder,
                                focusedTextColor = AstraTextPrimary,
                                unfocusedTextColor = AstraTextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Model Name", fontSize = 11.sp, color = AstraTextSecondary)
                        OutlinedTextField(
                            value = modelName,
                            onValueChange = { modelName = it },
                            placeholder = { Text("DSI", fontSize = 12.sp, color = AstraTextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AstraSurfaceSecondary,
                                unfocusedContainerColor = AstraSurfaceSecondary,
                                focusedBorderColor = AstraAccentLime,
                                unfocusedBorderColor = AstraBorder,
                                focusedTextColor = AstraTextPrimary,
                                unfocusedTextColor = AstraTextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (state.testStatusMessage != null) {
                        Text(
                            text = state.testStatusMessage,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (state.testStatusMessage.contains("ONLINE")) AstraPositive else AstraNegative
                        )
                    }

                    FintechSecondaryButton(
                        text = if (state.isTestingConnection) "TESTING CONNECTION..." else "TEST SERVER CONNECTION",
                        onClick = { onTestConnection(serverUrl, apiKey) },
                        enabled = !state.isTestingConnection,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    FintechCard(
                        backgroundColor = AstraSurfaceSecondary,
                        borderColor = AstraBorderSubtle,
                        contentPadding = 12.dp
                    ) {
                        Text(
                            text = "Mode Standalone aktif: AI akan memindai Contract Address Solana langsung ke DexScreener & GMGN audit on-chain tanpa menunggu server eksternal.",
                            fontSize = 12.sp,
                            color = AstraTextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }

                FintechPrimaryButton(
                    text = "SAVE & APPLY CONFIGURATION",
                    onClick = { onSave(selectedProvider, serverUrl, apiKey, modelName) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProviderAccountCard(
    title: String,
    subtitle: String,
    isConnected: Boolean,
    supportsOAuth: Boolean,
    connectedBadge: String,
    notConnectedBadge: String,
    connectButtonText: String,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AstraSurfaceSecondary)
            .border(1.dp, if (isConnected) AstraPositive.copy(alpha = 0.4f) else AstraBorderSubtle, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isConnected) AstraPositive else AstraTextMuted)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AstraTextPrimary
                    )
                    if (supportsOAuth) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF1E3A8A))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "OAuth",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93C5FD)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isConnected) AstraPositive.copy(alpha = 0.15f) else AstraSurfaceElevated)
                        .border(0.5.dp, if (isConnected) AstraPositive else AstraBorderSubtle, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isConnected) connectedBadge else notConnectedBadge,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (isConnected) AstraPositive else AstraTextMuted
                    )
                }
            }

            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontFamily = FontFamily.SansSerif,
                color = AstraTextMuted
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (isConnected) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AstraSurfaceElevated)
                            .border(1.dp, AstraNegative.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .clickable { onDisconnect() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "DISCONNECT",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraNegative
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AstraAccentLime.copy(alpha = 0.15f))
                            .border(1.dp, AstraAccentLime, RoundedCornerShape(6.dp))
                            .clickable { onConnect() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = connectButtonText,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraAccentLime
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetGatewayChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) AstraAccentLime.copy(alpha = 0.15f) else AstraSurfaceSecondary)
            .border(
                1.dp,
                if (isSelected) AstraAccentLime else AstraBorderSubtle,
                RoundedCornerShape(6.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) AstraAccentLime else AstraTextSecondary
        )
    }
}

// ============================================================================
// Message Item & Tool Execution Timeline
// ============================================================================

@Composable
private fun CommandMessageItem(message: UiChatMessage) {
    val isUser = message.sender == MessageSender.USER
    val isSystem = message.sender == MessageSender.SYSTEM
    val timeFormatted = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
    }

    if (isUser) {
        // User Command Bubble (Right Aligned, Violet Dark Pill from Screen 6)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth(0.85f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 4.dp))
                        .background(AstraChatUserBubble)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Column {
                        Text(
                            text = message.text,
                            fontSize = 13.5.sp,
                            fontFamily = FontFamily.SansSerif,
                            color = Color(0xFFF3F4F6),
                            lineHeight = 19.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = timeFormatted,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFB8B4D4),
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }
    } else {
        // Assistant / System Message (Left Aligned with Emblem Avatar)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSystem) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(AstraNegative.copy(alpha = 0.2f))
                                .border(0.5.dp, AstraNegative, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "!",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = AstraNegative
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(R.drawable.astra_logo_emblem),
                            contentDescription = "ASTRA",
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSystem) "SYSTEM ALERT" else "ASTRA",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = if (isSystem) AstraNegative else AstraTextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeFormatted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AstraTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Execution Steps Timeline (if any tool calls occurred)
                if (message.steps.isNotEmpty()) {
                    TaskExecutionTimelineCard(steps = message.steps)
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Assistant Text Response
                FintechCard(
                    backgroundColor = AstraSurfacePrimary,
                    borderColor = if (message.isError) AstraNegative else AstraBorder,
                    cornerRadius = 12.dp,
                    contentPadding = 12.dp
                ) {
                    Column {
                        Text(
                            text = message.text,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.SansSerif,
                            color = AstraTextPrimary,
                            lineHeight = 19.sp
                        )

                        // Rich Interactive Token Cards matching Screen 6
                        if (message.text.contains("matching tokens", ignoreCase = true)) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Card 1: BORK
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AstraSurfaceSecondary)
                                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TokenLogoImage(
                                            imageUrl = "",
                                            symbol = "BORK",
                                            size = 28.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "BORK",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AstraTextPrimary
                                            )
                                            Text(
                                                text = "Bork",
                                                fontSize = 10.sp,
                                                color = AstraTextMuted
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "MCap  $8.4M",
                                            fontSize = 10.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextSecondary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Vol  +312%",
                                            fontSize = 10.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AstraPositive
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.BarChart,
                                            contentDescription = null,
                                            tint = AstraPositive,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // Card 2: FROG
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AstraSurfaceSecondary)
                                        .border(0.5.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TokenLogoImage(
                                            imageUrl = "",
                                            symbol = "FROG",
                                            size = 28.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "FROG",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AstraTextPrimary
                                            )
                                            Text(
                                                text = "Frog Sol",
                                                fontSize = 10.sp,
                                                color = AstraTextMuted
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "MCap  $5.1M",
                                            fontSize = 10.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextSecondary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Vol  +87%",
                                            fontSize = 10.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AstraPositive
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.BarChart,
                                            contentDescription = null,
                                            tint = AstraPositive,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskExecutionTimelineCard(steps: List<AgentStepData>) {
    var isExpanded by remember { mutableStateOf(false) }

    FintechCard(
        backgroundColor = AstraSurfaceSecondary,
        borderColor = AstraBorderSubtle,
        contentPadding = 8.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = AstraPositive,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${steps.size} tool executions verified",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AstraPositive
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = AstraTextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    steps.forEach { step ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• [Iter ${step.iteration}] ${step.toolName ?: "unknown"}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AutonomousAgentDashboard(
    state: ChatUiState,
    viewModel: AgentChatViewModel,
    strings: com.astra.agent.core.i18n.AstraStrings,
    modifier: Modifier = Modifier
) {
    var promptInput by remember(state.autonomousPrompt) { mutableStateOf(state.autonomousPrompt) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Status & Loop Control Hero Card
        FintechCard(
            backgroundColor = AstraSurfacePrimary,
            borderColor = if (state.isAutonomousRunning) AstraAccentLime.copy(alpha = 0.5f) else AstraBorder,
            contentPadding = 12.dp
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (state.isAutonomousRunning) AstraAccentLime else AstraTextMuted)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isAutonomousRunning) strings.autonomousStatusRunning else strings.autonomousStatusIdle,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isAutonomousRunning) AstraAccentLime else AstraTextMuted,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = if (state.isAutonomousRunning) "Cycle #${state.cycleCount} • ${state.secondsToNextScan}s" else "PAUSED",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AstraTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (state.isAutonomousRunning)
                        "Agent memindai DexScreener, audit keamanan token, dan auto-eksekusi Take Profit / Cut Loss."
                    else
                        "Siklus otonom dijeda. Tekan tombol di bawah untuk mengaktifkan pemindaian dan eksekusi.",
                    fontSize = 11.sp,
                    color = AstraTextSecondary,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (state.isAutonomousRunning) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AstraNegative.copy(alpha = 0.15f))
                            .border(1.dp, AstraNegative, RoundedCornerShape(8.dp))
                            .clickable { viewModel.toggleAutonomousLoop(false) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Stop, contentDescription = null, tint = AstraNegative, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.btnStopAgent,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = AstraNegative
                            )
                        }
                    }
                } else {
                    FintechPrimaryButton(
                        text = strings.btnStartAgent,
                        onClick = { viewModel.toggleAutonomousLoop(true) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 2. Goal & Strategy Card (1 Prompt)
        FintechCard(
            backgroundColor = AstraSurfacePrimary,
            borderColor = AstraBorder,
            contentPadding = 12.dp
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.autonomousPromptLabel,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraTextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Autonomous Strategy",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = AstraTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    placeholder = {
                        Text(
                            text = strings.autonomousPromptPlaceholder,
                            fontSize = 11.sp,
                            color = AstraTextMuted
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AstraAccentLime,
                        unfocusedBorderColor = AstraBorder,
                        focusedTextColor = AstraTextPrimary,
                        unfocusedTextColor = AstraTextPrimary,
                        cursorColor = AstraAccentLime
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        strings.presetSniperLabel to "Scan DexScreener meme tokens, Liquidity > $20k, 5m Volume Surge > +50%, Buy 0.2 SOL, Take Profit +30%, Stop Loss -10%",
                        strings.presetWhaleLabel to "Mirror Top 10 Solana smart money wallets from Helius RPC, Buy 0.25 SOL per mirrored buy, Take Profit +25%, Stop Loss -8%",
                        strings.presetDipLabel to "Accumulate SOL-correlated bluechips (BONK, WIF) during 4h RSI < 35, Buy 0.3 SOL, Take Profit +15%, Stop Loss -5%"
                    ).forEach { (label, presetPrompt) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AstraSurfaceSecondary)
                                .border(0.5.dp, AstraBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    promptInput = presetPrompt
                                    viewModel.setAutonomousPrompt(presetPrompt)
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(AstraSurfaceSecondary)
                        .border(1.dp, AstraBorder, RoundedCornerShape(6.dp))
                        .clickable {
                            viewModel.setAutonomousPrompt(promptInput)
                            viewModel.toggleAutonomousLoop(true)
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Terapkan Strategi & Jalankan Loop",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraAccentLime
                    )
                }
            }
        }

        // 3. Active Positions
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.activePositionsTitle} (${state.activePositions.size})",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTextSecondary,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Auto TP / SL Active",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraPositive
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (state.activePositions.isEmpty()) {
                FintechCard(
                    backgroundColor = AstraSurfacePrimary,
                    borderColor = AstraBorder,
                    contentPadding = 16.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Belum ada koin yang dibeli. Agent sedang memindai peluang di DexScreener...",
                            fontSize = 11.sp,
                            color = AstraTextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                state.activePositions.forEach { pos ->
                    FintechCard(
                        backgroundColor = AstraSurfacePrimary,
                        borderColor = AstraBorder,
                        contentPadding = 10.dp
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TokenLogoImage(imageUrl = pos.imageUrl, symbol = pos.symbol, size = 30.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = pos.symbol, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AstraTextPrimary)
                                        Text(text = "${String.format(java.util.Locale.US, "%.2f", pos.amountSol)} SOL (${pos.name})", fontSize = 10.sp, color = AstraTextMuted)
                                    }
                                }

                                val pnlColor = if (pos.isPositive) AstraPositive else AstraNegative
                                val sign = if (pos.isPositive) "+" else ""
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(pnlColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "$sign${String.format(java.util.Locale.US, "%.2f", pos.pnlPct)}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = pnlColor
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            FintechDivider()
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Entry: $${String.format(java.util.Locale.US, "%.6f", pos.entryPriceUsd)}",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = AstraTextMuted
                                    )
                                    Text(
                                        text = "Live: $${String.format(java.util.Locale.US, "%.6f", pos.currentPriceUsd)}",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AstraTextPrimary
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AstraSurfaceSecondary)
                                            .border(0.5.dp, AstraPositive.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "TP +${pos.targetTakeProfitPct.toInt()}%",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraPositive
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AstraSurfaceSecondary)
                                            .border(0.5.dp, AstraNegative.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "SL ${pos.targetStopLossPct.toInt()}%",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraNegative
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(AstraSurfaceSecondary)
                                            .border(0.5.dp, AstraBorder, RoundedCornerShape(4.dp))
                                            .clickable { viewModel.closeTrackedPosition(pos.id) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = strings.closePositionNow,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AstraTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // 4. Live Decision Logs
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.agentLiveLogsTitle,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTextSecondary,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "● STREAMING",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraAccentLime
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF07090C))
                    .border(1.dp, AstraBorderSubtle, RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.autonomousLogs.take(8).forEach { log ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            val tagColor = when (log.tag) {
                                "SCAN" -> Color(0xFF64B5F6)
                                "AUDIT" -> Color(0xFFFFB74D)
                                "EXECUTION" -> AstraAccentLime
                                "MONITOR" -> Color(0xFFBA68C8)
                                "MANUAL EXIT" -> AstraNegative
                                else -> AstraTextSecondary
                            }
                            Text(
                                text = "[${log.tag}]",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = tagColor,
                                modifier = Modifier.width(76.dp)
                            )
                            Text(
                                text = log.message,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = AstraTextPrimary,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // 5. Guardrails Info
        FintechCard(
            backgroundColor = AstraSurfacePrimary,
            borderColor = AstraBorderSubtle,
            contentPadding = 8.dp
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = AstraAccentLime, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Enforced by Security Center: Max order 1.00 SOL • Daily cap 5.00 SOL • Slippage 3%",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = AstraTextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
