package com.universaltracker.feature.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.universaltracker.core.ui.components.BottomNavTab
import com.universaltracker.core.ui.components.SecondaryButton
import com.universaltracker.core.ui.components.TrackerBottomBar
import com.universaltracker.core.ui.components.TrackerCard
import com.universaltracker.core.ui.components.TrackerFilterChip
import com.universaltracker.core.ui.components.TrackerTextField
import com.universaltracker.core.ui.components.TrackerTopBar
import com.universaltracker.core.ui.data.MockNote
import com.universaltracker.core.ui.data.NoteCardTone
import com.universaltracker.core.ui.theme.UniversalTrackerTheme
import com.universaltracker.core.ui.theme.UniversalTrackerTokens

/** Screen 29: Notes — live Room grid with search/pin/archive */
@Composable
fun NotesScreen(
    notes: List<MockNote> = emptyList(),
    onTogglePin: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onTabSelected: (BottomNavTab) -> Unit,
    onQuickAddClick: () -> Unit,
    onNoteClick: (String) -> Unit,
    onNewNoteClick: () -> Unit,
) {
    val c = UniversalTrackerTokens.colors
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }

    val filtered = notes.filter { n ->
        val matchesTab = when (filter) {
            "Pinned" -> n.isPinned && !n.isArchived
            "Archived" -> n.isArchived
            else -> !n.isArchived
        }
        val matchesQuery = query.isBlank() ||
            n.title.contains(query, ignoreCase = true) ||
            n.preview.contains(query, ignoreCase = true)
        matchesTab && matchesQuery
    }

    Scaffold(
        containerColor = c.background,
        bottomBar = { TrackerBottomBar(BottomNavTab.TRACKERS, onTabSelected, onQuickAddClick) },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TrackerTopBar(title = "Notes", onBackClick = onBackClick, trailingIcon = Icons.Rounded.Add, onTrailingClick = onNewNoteClick)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                TrackerTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "Search notes",
                    trailingIcon = { Icon(Icons.Rounded.Search, null, tint = c.textSecondary) },
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Pinned", "Archived").forEach { f ->
                        TrackerFilterChip(f, filter == f, { filter = f })
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                if (filtered.isEmpty()) {
                    TrackerCard {
                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No notes yet", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
                            Text("Tap New note to capture an idea.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    }
                } else {
                    filtered.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ColoredNoteCard(pair[0], { onNoteClick(pair[0].id) }, { onTogglePin(pair[0].id) }, Modifier.weight(1f))
                            if (pair.size > 1) {
                                ColoredNoteCard(pair[1], { onNoteClick(pair[1].id) }, { onTogglePin(pair[1].id) }, Modifier.weight(1f))
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                SecondaryButton(text = "New note", leadingIcon = Icons.Rounded.Add, onClick = onNewNoteClick)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ColoredNoteCard(note: MockNote, onClick: () -> Unit, onTogglePin: () -> Unit, modifier: Modifier = Modifier) {
    val c = UniversalTrackerTokens.colors
    val bg = when (note.tone) {
        NoteCardTone.YELLOW -> c.noteCardYellow
        NoteCardTone.LAVENDER -> c.noteCardLavender
        NoteCardTone.MINT -> c.noteCardMint
        NoteCardTone.BLUSH -> c.noteCardBlush
    }
    Column(
        modifier = modifier
            .height(160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                note.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary,
                maxLines = 2,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Rounded.PushPin,
                contentDescription = if (note.isPinned) "Unpin note" else "Pin note",
                tint = if (note.isPinned) c.accent else c.textTertiary,
                modifier = Modifier.size(18.dp).clickable(onClick = onTogglePin),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(note.preview, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 4, modifier = Modifier.weight(1f))
        Text(note.date, style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
    }
}

/** Screen 30: Note Editor — real title/body/pin/archive/delete saved to Room */
@Composable
fun NoteEditorScreen(
    note: MockNote?,
    onBackClick: () -> Unit,
    onSave: (id: String?, title: String, body: String, tone: String, isPinned: Boolean) -> Unit = { _, _, _, _, _ -> },
    onToggleArchive: (String) -> Unit = {},
    onDelete: (String) -> Unit = {},
) {
    val c = UniversalTrackerTokens.colors
    var title by remember(note?.id) { mutableStateOf(note?.title.orEmpty()) }
    var body by remember(note?.id) { mutableStateOf(note?.preview.orEmpty()) }
    var isPinned by remember(note?.id) { mutableStateOf(note?.isPinned ?: false) }
    var tone by remember(note?.id) { mutableStateOf(note?.tone ?: NoteCardTone.YELLOW) }

    Column(modifier = Modifier.fillMaxSize().background(c.background).navigationBarsPadding()) {
        val menu = buildList {
            add((if (isPinned) "Unpin note" else "Pin note") to { isPinned = !isPinned })
            if (note != null) {
                add("Archive note" to { onToggleArchive(note.id); onBackClick() })
                add("Delete note" to { onDelete(note.id); onBackClick() })
            }
        }
        TrackerTopBar(title = "Note editor", onBackClick = onBackClick, menuActions = menu)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (note == null) "New note" else note.date, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                Text(
                    "Save & Done",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.accent,
                    modifier = Modifier.clickable {
                        onSave(note?.id, title, body, tone.name, isPinned)
                        onBackClick()
                    },
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            TrackerTextField(value = title, onValueChange = { title = it }, label = "Title", placeholder = "Note title")
            Spacer(modifier = Modifier.height(14.dp))
            TrackerTextField(
                value = body,
                onValueChange = { body = it },
                label = "Content",
                placeholder = "Write your note or checklist...",
                singleLine = false,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text("Card color", style = MaterialTheme.typography.titleSmall, color = c.textPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NoteCardTone.entries.forEach { t ->
                    TrackerFilterChip(t.name.lowercase().replaceFirstChar(Char::uppercase), tone == t, { tone = t })
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            shape = RoundedCornerShape(20.dp),
            color = c.surface,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, c.border),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { isPinned = !isPinned }) {
                    Icon(Icons.Rounded.PushPin, "Pin", tint = if (isPinned) c.accent else c.textPrimary)
                }
                if (note != null) {
                    IconButton(onClick = { onToggleArchive(note.id); onBackClick() }) {
                        Icon(Icons.Rounded.Archive, "Archive", tint = c.textPrimary)
                    }
                    IconButton(onClick = { onDelete(note.id); onBackClick() }) {
                        Icon(Icons.Rounded.Delete, "Delete", tint = c.dangerFg)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotesPreview() {
    UniversalTrackerTheme { NotesScreen(emptyList(), {}, {}, {}, {}, {}, {}) }
}
