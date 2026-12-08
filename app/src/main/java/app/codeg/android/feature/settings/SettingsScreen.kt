package app.codeg.android.feature.settings

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Difference
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.codeg.android.R
import app.codeg.android.core.data.ServerVersion
import app.codeg.android.core.data.VersionStatus
import app.codeg.android.core.datastore.ThemeMode
import app.codeg.android.core.designsystem.component.ButtonKind
import app.codeg.android.core.designsystem.component.ButtonSize
import app.codeg.android.core.designsystem.component.CodegButton
import app.codeg.android.core.designsystem.component.CodegSwitch
import app.codeg.android.core.designsystem.component.EmptyNote
import app.codeg.android.core.designsystem.component.GroupCard
import app.codeg.android.core.designsystem.component.GroupLabel
import app.codeg.android.core.designsystem.component.ListRow
import app.codeg.android.core.designsystem.component.NoticeBanner
import app.codeg.android.core.designsystem.component.PlainListTheme
import app.codeg.android.core.designsystem.component.RowChevron
import app.codeg.android.core.designsystem.component.SegmentedControl
import app.codeg.android.core.designsystem.component.TileTone
import app.codeg.android.core.designsystem.component.TopBar
import app.codeg.android.core.designsystem.theme.AccentPalette
import app.codeg.android.core.designsystem.theme.CodegSpace
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType
import app.codeg.android.core.model.AgentType

private enum class SettingsLeaf(@StringRes val titleRes: Int, val icon: ImageVector, @StringRes val groupRes: Int, val implemented: Boolean) {
    APPEARANCE(R.string.settings_leaf_appearance, Icons.Rounded.Brush, R.string.settings_group_personalization, true),
    LANGUAGE(R.string.settings_leaf_language, Icons.Rounded.Language, R.string.settings_group_personalization, true),
    GENERAL(R.string.settings_leaf_general, Icons.Rounded.Tune, R.string.settings_group_personalization, true),
    QUICK_MESSAGES(R.string.settings_leaf_quick_messages, Icons.AutoMirrored.Rounded.Chat, R.string.settings_group_personalization, true),
    AGENTS(R.string.settings_leaf_agents, Icons.Rounded.Person, R.string.settings_group_ai_agents, true),
    MODEL_PROVIDERS(R.string.settings_leaf_model_providers, Icons.Rounded.Memory, R.string.settings_group_ai_agents, true),
    EXPERTS(R.string.settings_leaf_experts, Icons.Rounded.School, R.string.settings_group_ai_agents, true),
    SKILLS(R.string.settings_leaf_skills, Icons.Rounded.Extension, R.string.settings_group_ai_agents, true),
    MCP(R.string.settings_leaf_mcp, Icons.Rounded.Memory, R.string.settings_group_ai_agents, true),
    VERSION_CONTROL(R.string.settings_leaf_version_control, Icons.Rounded.Difference, R.string.settings_group_integrations, true),
    CHAT_CHANNELS(R.string.settings_leaf_chat_channels, Icons.AutoMirrored.Rounded.Chat, R.string.settings_group_integrations, true),
    SYSTEM(R.string.settings_leaf_system, Icons.Rounded.Settings, R.string.settings_group_system, true),
    OPEN_SOURCE_LICENSES(R.string.settings_leaf_open_source_licenses, Icons.Rounded.Policy, R.string.settings_group_system, true),
    ABOUT(R.string.settings_leaf_about, Icons.Rounded.Info, R.string.settings_group_system, true),
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    var leaf by remember { mutableStateOf<SettingsLeaf?>(null) }
    // A second level beneath the Agents leaf: the per-agent config editor.
    var agentDetail by remember { mutableStateOf<AgentType?>(null) }
    val inAgentDetail = leaf == SettingsLeaf.AGENTS && agentDetail != null
    BackHandler(enabled = leaf != null) { if (inAgentDetail) agentDetail = null else leaf = null }

    val title = when {
        inAgentDetail -> agentDetail!!.displayName
        leaf != null -> stringResource(leaf!!.titleRes)
        else -> stringResource(R.string.tab_settings)
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(
            title = title,
            left = if (leaf != null) Icons.AutoMirrored.Rounded.ArrowBack else null,
            onLeft = { if (inAgentDetail) agentDetail = null else leaf = null },
            leftLabel = stringResource(R.string.common_back),
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (leaf) {
                null -> SettingsRoot(onSelect = { leaf = it; agentDetail = null })
                SettingsLeaf.APPEARANCE -> AppearanceSettings(viewModel)
                SettingsLeaf.LANGUAGE -> LanguageContent()
                SettingsLeaf.ABOUT -> AboutScreen(viewModel)
                SettingsLeaf.QUICK_MESSAGES -> QuickMessagesContent()
                SettingsLeaf.GENERAL -> GeneralContent()
                SettingsLeaf.MODEL_PROVIDERS -> ModelProvidersContent()
                SettingsLeaf.SYSTEM -> SystemContent()
                SettingsLeaf.OPEN_SOURCE_LICENSES -> OpenSourceLicensesScreen()
                SettingsLeaf.MCP -> McpContent()
                SettingsLeaf.AGENTS ->
                    if (agentDetail == null) AgentsContent(onOpen = { agentDetail = it })
                    else AgentDetailContent(agentDetail!!, onClose = { agentDetail = null })
                SettingsLeaf.SKILLS -> SkillsContent()
                SettingsLeaf.EXPERTS -> ExpertsContent()
                SettingsLeaf.CHAT_CHANNELS -> ChatChannelsContent()
                SettingsLeaf.VERSION_CONTROL -> VersionControlContent()
                else -> ComingSoon(leaf!!.titleRes)
            }
        }
    }
}

/**
 * The settings index: grouped cards of rows on a minimal list. Icons sit in
 * neutral tiles and every row ends in a chevron, so the page reads as one calm
 * list instead of a wall of coloured badges.
 */
@Composable
private fun SettingsRoot(onSelect: (SettingsLeaf) -> Unit) {
    PlainListTheme {
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = CodegSpace.Page),
        ) {
            for (group in SettingsLeaf.entries.map { it.groupRes }.distinct()) {
                GroupLabel(stringResource(group))
                GroupCard {
                    val leaves = SettingsLeaf.entries.filter { it.groupRes == group }
                    leaves.forEachIndexed { index, l ->
                        ListRow(
                            icon = l.icon,
                            title = stringResource(l.titleRes),
                            first = index == 0,
                            onClick = { onSelect(l) },
                            trailing = { RowChevron() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceSettings(viewModel: SettingsViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    PlainListTheme {
        val c = CodegTheme.colors
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = CodegSpace.Page),
        ) {
            GroupLabel(stringResource(R.string.settings_theme))
            GroupCard {
                val modes = ThemeMode.entries
                Box(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                    SegmentedControl(
                        options = modes.map { it.name.lowercase().replaceFirstChar { ch -> ch.uppercase() } },
                        selected = modes.indexOf(settings.themeMode),
                        onSelect = { viewModel.setThemeMode(modes[it]) },
                    )
                }
            }

            GroupLabel(stringResource(R.string.settings_accent))
            GroupCard {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    for (palette in AccentPalette.all) {
                        val selected = settings.accentId == palette.id
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(palette.resolve(c.isDark))
                                .border(if (selected) 3.dp else 0.dp, c.ink, CircleShape)
                                .clickable { viewModel.setAccent(palette.id) },
                        )
                    }
                }
            }

            // "Render HTML in chat": per device, off by default (the web's workspace:chat-html-rendering).
            GroupCard(note = stringResource(R.string.settings_chat_html_caption)) {
                ListRow(
                    icon = null,
                    title = stringResource(R.string.settings_chat_html),
                    first = true,
                    onClick = { viewModel.setChatHtmlRendering(!settings.chatHtmlRendering) },
                    trailing = {
                        CodegSwitch(
                            checked = settings.chatHtmlRendering,
                            onCheckedChange = { viewModel.setChatHtmlRendering(it) },
                        )
                    },
                )
            }

            // Live preview.
            GroupLabel(stringResource(R.string.settings_preview))
            GroupCard {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(stringResource(R.string.settings_accent_preview_caption), style = CodegType.Body, color = c.ink)
                    CodegButton(
                        text = stringResource(R.string.settings_accent_button),
                        onClick = {},
                        kind = ButtonKind.Primary,
                        size = ButtonSize.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutScreen(viewModel: SettingsViewModel) {
    val c = CodegTheme.colors
    val about by viewModel.about.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val appVersion = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "—"
    }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(R.string.app_name), style = CodegType.LargeTitle, color = c.ink)
        Text(stringResource(R.string.settings_version, appVersion), style = CodegType.Caption, color = c.ink2)
        about.serverName?.let { Text(stringResource(R.string.settings_server, it), style = CodegType.Caption, color = c.ink2) }
        about.serverVersion?.let { Text(stringResource(R.string.settings_codeg_version, it), style = CodegType.Caption, color = c.ink3) }
        when (val status = about.versionStatus) {
            VersionStatus.Checking -> Text(
                stringResource(R.string.server_version_checking),
                style = CodegType.Caption,
                color = c.ink3,
            )
            is VersionStatus.Unknown -> {
                NoticeBanner(
                    text = stringResource(R.string.server_version_unknown_title) + " — " + status.reason,
                    tone = TileTone.Bad,
                    icon = Icons.Rounded.Info,
                )
                CodegButton(
                    text = stringResource(R.string.common_retry),
                    onClick = viewModel::retryServerVersion,
                    kind = ButtonKind.Tonal,
                    size = ButtonSize.Medium,
                )
            }
            is VersionStatus.Known -> if (about.belowMinimum) {
                NoticeBanner(
                    text = stringResource(
                        R.string.server_version_below_minimum,
                        status.version.toString(),
                        ServerVersion.MINIMUM.toString(),
                    ),
                    tone = TileTone.Bad,
                    icon = Icons.Rounded.Info,
                )
            }
            VersionStatus.NoServer -> Unit
        }
        Text(
            stringResource(R.string.settings_about_description),
            style = CodegType.Caption,
            color = c.ink3,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun ComingSoon(@StringRes title: Int) {
    val c = CodegTheme.colors
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = c.ink3, modifier = Modifier.size(36.dp))
        Text(stringResource(title), style = CodegType.BodyStrong, color = c.ink, modifier = Modifier.padding(top = 8.dp))
        EmptyNote(stringResource(R.string.settings_coming_soon))
    }
}
