package app.codeg.android.feature.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.codeg.android.R
import app.codeg.android.core.common.RelativeTime
import app.codeg.android.core.datastore.ServerProfile
import app.codeg.android.core.designsystem.theme.CodegShape
import app.codeg.android.core.designsystem.theme.CodegSize
import app.codeg.android.core.designsystem.theme.CodegTheme
import app.codeg.android.core.designsystem.theme.CodegType
import app.codeg.android.core.designsystem.theme.colorFromHex
import app.codeg.android.core.model.ConversationStatus
import app.codeg.android.core.model.ConversationSummary
import app.codeg.android.feature.sessions.SectionKind
import app.codeg.android.feature.sessions.SessionRowItem
import app.codeg.android.feature.sessions.SessionSection

/**
 * The sidebar: the app's only navigation surface, laid out like Mika's.
 *
 * Top to bottom: brand mark and name with a new-task button; the server
 * switcher; a search field; then the conversation list grouped into pinned,
 * one collapsible group per project (folder), and everything else. Settings
 * sits pinned to the foot. Rows are plain lines on the page colour — no cards,
 * no strokes — and the open conversation is marked by a soft fill rather than
 * an outline.
 *
 * This composable only lays content out; what a tap does is the caller's
 * business, and opening/closing the drawer is handled outside.
 */
@Composable
fun Sidebar(
    sections: List<SessionSection>,
    collapsed: Set<String>,
    onToggleSection: (String) -> Unit,
    serverName: String,
    servers: List<ServerProfile>,
    selectedServerId: String?,
    onSelectServer: (String) -> Unit,
    onManageServers: () -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    onNewTask: () -> Unit,
    onNewTaskInFolder: (Int) -> Unit,
    onOpenConversation: (ConversationSummary) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenTags: () -> Unit,
    currentConversationId: Int?,
    /** True while the drawer is a permanent pane, which widens it to the pane width. */
    permanent: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val c = CodegTheme.colors
    var serverMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    // The header that should be at the top changes with the data; jump back so a
    // collapse never leaves the list scrolled past the section the user just opened.
    val firstKey = remember(sections) { sections.firstOrNull()?.id ?: "end" }
    LaunchedEffect(firstKey) { listState.requestScrollToItem(0) }

    // The search field only filters what is already loaded, so a non-empty query
    // hides the section headers' counts and shows the flat hit list instead.
    val hits = remember(sections, query) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else sections.flatMap { it.rows }.filter { row ->
            row.conversation.trimmedTitle?.contains(q, ignoreCase = true) == true
        }
    }
    val searching = query.isNotBlank()

    Column(
        modifier
            .fillMaxHeight()
            .then(if (permanent) Modifier else Modifier.widthIn(max = SidebarWidth))
            .fillMaxWidth()
            .background(c.bg)
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars)),
    ) {
        // ---- Brand + new task ----
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BrandMark(32.dp)
            Text(
                stringResource(R.string.app_name),
                Modifier.weight(1f),
                style = CodegType.Title.copy(fontWeight = FontWeight.SemiBold),
                color = c.ink,
                maxLines = 1,
            )
            SidebarCircleButton(Icons.Rounded.Add, stringResource(R.string.session_new_task), onNewTask)
        }

        // ---- Server switcher ----
        Box {
            SidebarEntry(
                icon = Icons.Rounded.Dns,
                text = serverName.ifBlank { stringResource(R.string.home_manage_servers) },
                onClick = { serverMenu = true },
                trailing = { Icon(Icons.Rounded.ExpandMore, null, Modifier.size(18.dp), tint = c.ink3) },
            )
            ServerMenu(
                expanded = serverMenu,
                servers = servers,
                selectedId = selectedServerId,
                onSelect = { id ->
                    serverMenu = false
                    if (id != selectedServerId) onSelectServer(id)
                },
                onManage = {
                    serverMenu = false
                    onManageServers()
                },
                onDismiss = { serverMenu = false },
            )
        }

        // ---- Search ----
        SidebarSearchField(query, onQueryChange, Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp))

        // ---- Conversation list ----
        LazyColumn(Modifier.fillMaxWidth().weight(1f), state = listState) {
            if (searching) {
                item("h-search") { SidebarSectionLabel(stringResource(R.string.sidebar_search_results)) }
                if (hits.isEmpty()) {
                    item("search-empty") {
                        Text(
                            stringResource(R.string.sidebar_search_empty, query.trim()),
                            Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                            style = CodegType.Hint,
                            color = c.ink3,
                        )
                    }
                }
                items(hits, key = { "s-${it.conversation.id}" }) { row ->
                    SidebarConversationRow(
                        row = row,
                        current = row.conversation.id == currentConversationId,
                        showFolderName = true,
                        onClick = { onOpenConversation(row.conversation) },
                    )
                }
            } else {
                sections.forEach { section ->
                    val collapsedSection = section.id in collapsed
                    when (val kind = section.kind) {
                        // Projects collapse; the two cross-folder groups never do,
                        // because they are not places the user filed anything into.
                        is SectionKind.Folder -> {
                            item("h-${section.id}") {
                                SidebarProjectHeader(
                                    name = kind.name,
                                    colorHex = kind.colorHex,
                                    count = section.count,
                                    collapsed = collapsedSection,
                                    onToggle = { onToggleSection(section.id) },
                                    onNewChat = { onNewTaskInFolder(section.rows.firstOrNull()?.conversation?.folderId ?: -1) },
                                )
                            }
                            if (!collapsedSection) {
                                if (section.rows.isEmpty()) {
                                    item("empty-${section.id}") {
                                        Text(
                                            stringResource(R.string.sidebar_project_empty),
                                            Modifier.padding(start = 40.dp, end = 20.dp, top = 2.dp, bottom = 6.dp),
                                            style = CodegType.Hint,
                                            color = c.ink3,
                                        )
                                    }
                                } else {
                                    items(section.rows, key = { "${section.id}-${it.conversation.id}" }) { row ->
                                        SidebarConversationRow(
                                            row = row,
                                            current = row.conversation.id == currentConversationId,
                                            showFolderName = false,
                                            onClick = { onOpenConversation(row.conversation) },
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            item("h-${section.id}") {
                                SidebarSectionLabel(
                                    when (kind) {
                                        SectionKind.Pinned -> stringResource(R.string.sidebar_pinned)
                                        else -> stringResource(R.string.sidebar_other)
                                    },
                                )
                            }
                            items(section.rows, key = { "${section.id}-${it.conversation.id}" }) { row ->
                                SidebarConversationRow(
                                    row = row,
                                    current = row.conversation.id == currentConversationId,
                                    showFolderName = true,
                                    onClick = { onOpenConversation(row.conversation) },
                                )
                            }
                        }
                    }
                }
            }
            item("end") { Box(Modifier.height(12.dp)) }
        }

        // ---- Foot: the rest of the app ----
        SidebarEntry(Icons.Rounded.Search, stringResource(R.string.tab_search), onOpenSearch)
        SidebarEntry(Icons.Rounded.Bolt, stringResource(R.string.tab_activity), onOpenActivity)
        SidebarEntry(Icons.Rounded.Settings, stringResource(R.string.tab_settings), onOpenSettings)
        SidebarEntry(Icons.Rounded.PushPin, stringResource(R.string.tags_title), onOpenTags)
    }
}

/** The widest the drawer grows on a phone; a permanent pane fills its own width. */
val SidebarWidth = 340.dp

/** The Codeg mark: the launcher foreground on the page colour, rounded like an app icon. */
@Composable
private fun BrandMark(size: androidx.compose.ui.unit.Dp) {
    val c = CodegTheme.colors
    Box(
        Modifier
            .size(size)
            .clip(CodegShape.Chip)
            .background(if (c.isDark) Color(0xFF1A1A1D) else Color(0xFF1C1C1E)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(size * 0.86f),
        )
    }
}

/** A neutral circular icon button, the shape Mika uses for its header actions. */
@Composable
private fun SidebarCircleButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    val c = CodegTheme.colors
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(c.fill)
            .clickable(onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, Modifier.size(18.dp), tint = c.ink)
    }
}

/** A navigation line: icon, label, optional trailing slot. */
@Composable
private fun SidebarEntry(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = CodegTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(46.dp)
            .clip(CodegShape.Chip)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, null, Modifier.size(CodegSize.Icon), tint = c.ink2)
        Text(text, Modifier.weight(1f), style = CodegType.Body, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        trailing?.invoke()
    }
}

/** A quiet section caption. */
@Composable
private fun SidebarSectionLabel(text: String) {
    Text(
        text,
        Modifier.padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 6.dp),
        style = CodegType.Hint.copy(fontWeight = FontWeight.Medium),
        color = CodegTheme.colors.ink3,
    )
}

/** A project header: chevron, folder in the project's own colour, name, count, new-chat. */
@Composable
private fun SidebarProjectHeader(
    name: String,
    colorHex: String,
    count: Int,
    collapsed: Boolean,
    onToggle: () -> Unit,
    onNewChat: () -> Unit,
) {
    val c = CodegTheme.colors
    // Folders carry a server-side colour; the many that do not get the neutral ink.
    val tint = remember(colorHex) { colorFromHex(colorHex) } ?: c.ink2
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(CodegShape.Chip)
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Rounded.ChevronRight,
            null,
            Modifier.size(12.dp).rotate(if (collapsed) 0f else 90f),
            tint = c.ink3,
        )
        Icon(Icons.Rounded.Folder, null, Modifier.size(15.dp), tint = tint)
        Text(name, Modifier.weight(1f), style = SidebarRowTitle, color = c.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (count > 0) Text("$count", style = CodegType.Hint, color = c.ink3, maxLines = 1)
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .clickable(onClick = onNewChat),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Add, stringResource(R.string.session_new_task), Modifier.size(14.dp), tint = c.ink2)
        }
    }
}

/**
 * One conversation. The open one gets a soft fill and a medium-weight title;
 * everything else is a plain line, so a long list stays calm.
 */
@Composable
private fun SidebarConversationRow(
    row: SessionRowItem,
    current: Boolean,
    showFolderName: Boolean,
    onClick: () -> Unit,
) {
    val c = CodegTheme.colors
    val conv = row.conversation
    val running = conv.status == ConversationStatus.IN_PROGRESS
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(CodegShape.Chip)
            .then(if (current) Modifier.background(c.fill) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            // A live session is the one thing worth a saturated dot in this list.
            if (running) Box(Modifier.size(7.dp).background(c.accent, CircleShape))
            if (conv.isPinned) Icon(Icons.Rounded.PushPin, null, Modifier.size(14.dp), tint = c.ink3)
            Text(
                conv.trimmedTitle ?: stringResource(R.string.session_untitled),
                Modifier.weight(1f),
                style = if (current) SidebarRowTitleCurrent else SidebarRowTitle,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                RelativeTime.compact(conv.updatedAt),
                Modifier.padding(start = 5.dp),
                style = SidebarRowMeta,
                color = c.ink3,
                maxLines = 1,
            )
        }
        val sub = row.branchChip ?: conv.model
        if (showFolderName && !row.folderName.isNullOrBlank() || !sub.isNullOrBlank()) {
            Row(
                Modifier.padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (showFolderName && !row.folderName.isNullOrBlank()) {
                    Icon(Icons.Rounded.Folder, null, Modifier.size(12.dp), tint = c.ink2)
                    Text(row.folderName!!, style = SidebarRowMeta, color = c.ink2, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!sub.isNullOrBlank()) Text("·", style = SidebarRowMeta, color = c.ink3)
                }
                if (!sub.isNullOrBlank()) {
                    Text(sub!!, Modifier.weight(1f), style = SidebarRowMeta, color = c.ink3, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** The search field: a light fill, no stroke, with a clear button once it has text. */
@Composable
private fun SidebarSearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = CodegTheme.colors
    Row(
        modifier
            .height(40.dp)
            .clip(CodegShape.Chip)
            .background(c.fill)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Rounded.Search, null, Modifier.size(17.dp), tint = c.ink3)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(stringResource(R.string.sidebar_search_hint), style = CodegType.Body, color = c.ink3, maxLines = 1)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = CodegType.Body.copy(color = c.ink),
                cursorBrush = SolidColor(c.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                Icons.Rounded.Close,
                stringResource(R.string.common_dismiss),
                Modifier.size(16.dp).clickable { onQueryChange("") },
                tint = c.ink3,
            )
        }
    }
}

/** The server list, opened from the switcher line. */
@Composable
private fun ServerMenu(
    expanded: Boolean,
    servers: List<ServerProfile>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onManage: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = CodegTheme.colors
    androidx.compose.material3.DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = c.surface,
    ) {
        servers.forEach { server ->
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(server.name, style = CodegType.Body, color = c.ink) },
                onClick = { onSelect(server.id) },
                trailingIcon = {
                    if (server.id == selectedId) {
                        Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = c.accent)
                    }
                },
            )
        }
        androidx.compose.material3.HorizontalDivider(color = c.hair)
        androidx.compose.material3.DropdownMenuItem(
            text = { Text(stringResource(R.string.home_manage_servers), style = CodegType.Body, color = c.ink) },
            leadingIcon = { Icon(Icons.Rounded.Dns, null, Modifier.size(18.dp), tint = c.ink2) },
            onClick = onManage,
        )
    }
}

// Regular weight for the whole column so it does not read as a wall of bold;
// only the open conversation is medium.
private val SidebarRowTitle = CodegType.Body.copy(fontSize = 15.sp, letterSpacing = 0.1.sp)
private val SidebarRowTitleCurrent = SidebarRowTitle.copy(fontWeight = FontWeight.Medium)
private val SidebarRowMeta = CodegType.Hint.copy(fontSize = 11.5.sp)
