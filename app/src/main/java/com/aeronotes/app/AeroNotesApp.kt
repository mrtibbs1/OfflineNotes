package com.aeronotes.app

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private sealed interface DialogState {
    data object NewTab : DialogState
    data class EditTab(val tab: NoteTab) : DialogState
    data class ConfirmDeleteTab(val tab: NoteTab) : DialogState
    data class EditItem(val tabId: Long, val item: NoteItem) : DialogState
    data object TextSizePicker : DialogState
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AeroNotesApp(store: NoteStore) {
    var tabs by remember { mutableStateOf(store.load()) }
    var selectedId by rememberSaveable { mutableStateOf(tabs.first().id) }
    var dialog by remember { mutableStateOf<DialogState?>(null) }
    var input by rememberSaveable { mutableStateOf("") }
    var scrollRequest by remember { mutableIntStateOf(0) }
    var textSize by remember { mutableStateOf(store.loadTextSize()) }
    val scale = textSize.scale

    fun commit(newTabs: List<NoteTab>) {
        tabs = newTabs
        store.save(newTabs)
    }

    fun updateTab(id: Long, change: (NoteTab) -> NoteTab) =
        commit(tabs.map { if (it.id == id) change(it) else it })

    val current = tabs.firstOrNull { it.id == selectedId } ?: tabs.first()

    fun addItem() {
        val text = input.trim()
        if (text.isNotEmpty()) {
            updateTab(current.id) { it.copy(items = it.items + NoteItem(newId(), text)) }
            input = ""
            scrollRequest++
        }
    }

    AeroBackground {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp)
        ) {
            // ---- Title bar ----
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Aero Notes",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Light,
                        style = GlowText
                    )
                    val doneCount = current.items.count { it.done }
                    Text(
                        if (current.items.isEmpty()) "Empty list"
                        else "$doneCount of ${current.items.size} done",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
                if (current.items.any { it.done }) {
                    AeroButton("Clear done", small = true) {
                        updateTab(current.id) { t -> t.copy(items = t.items.filterNot { it.done }) }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                AeroButton("Aa", small = true) { dialog = DialogState.TextSizePicker }
            }

            // ---- Tabs ----
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                tabs.forEach { tab ->
                    val selected = tab.id == current.id
                    Box(
                        Modifier
                            .aeroGlass(TabShape, strong = selected)
                            .combinedClickable(
                                onClick = { selectedId = tab.id },
                                onLongClick = { dialog = DialogState.EditTab(tab) }
                            )
                            .padding(horizontal = 16.dp, vertical = if (selected) 12.dp else 9.dp)
                    ) {
                        Text(
                            tab.name,
                            color = if (selected) Navy else Color.White,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = (15 * scale).sp,
                            maxLines = 1
                        )
                    }
                }
                Box(
                    Modifier
                        .aeroGlass(TabShape)
                        .clickable { dialog = DialogState.NewTab }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text("+", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            // ---- List panel ----
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .aeroGlass(
                        RoundedCornerShape(topStart = 0.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 14.dp),
                        strong = true
                    )
                    .padding(10.dp)
            ) {
                key(current.id) {
                    val listState = rememberLazyListState()
                    LaunchedEffect(scrollRequest) {
                        if (scrollRequest > 0 && current.items.isNotEmpty()) {
                            listState.animateScrollToItem(current.items.lastIndex)
                        }
                    }
                    if (current.items.isEmpty()) {
                        Text(
                            "Nothing here yet.\nType below to add your first note.",
                            Modifier.align(Alignment.Center),
                            color = Navy.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            fontSize = (16 * scale).sp
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(current.items, key = { it.id }) { item ->
                                NoteRow(
                                    item = item,
                                    scale = scale,
                                    onToggle = {
                                        updateTab(current.id) { t ->
                                            t.copy(items = t.items.map {
                                                if (it.id == item.id) it.copy(done = !it.done) else it
                                            })
                                        }
                                    },
                                    onEdit = { dialog = DialogState.EditItem(current.id, item) },
                                    onDelete = {
                                        updateTab(current.id) { t ->
                                            t.copy(items = t.items.filterNot { it.id == item.id })
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // ---- Input bar ----
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .aeroGlass(RoundedCornerShape(12.dp), strong = true)
                        .padding(horizontal = 14.dp, vertical = 13.dp)
                ) {
                    if (input.isEmpty()) {
                        Text("Add a note…", color = Navy.copy(alpha = 0.45f), fontSize = (17 * scale).sp)
                    }
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Navy, fontSize = (17 * scale).sp),
                        cursorBrush = SolidColor(Navy),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        // "Next" on the keyboard adds the note and keeps the keyboard open
                        keyboardActions = KeyboardActions(onNext = { addItem() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.width(8.dp))
                AeroButton("Add") { addItem() }
            }
        }

        // ---- Dialogs ----
        when (val d = dialog) {
            null -> Unit

            DialogState.TextSizePicker -> AlertDialog(
                onDismissRequest = { dialog = null },
                containerColor = DialogGlass,
                title = { Text("Text size", color = Navy) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextSize.entries.forEach { size ->
                            val chosen = size == textSize
                            val shape = RoundedCornerShape(10.dp)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(
                                        if (chosen) Brush.verticalGradient(listOf(Color(0xFFCDEBFF), Color(0xFF9FD4F7)))
                                        else Brush.verticalGradient(listOf(Color.White, Color(0xFFEEF6FC)))
                                    )
                                    .border(1.dp, if (chosen) AeroBlue else Color(0xFFBFD9EE), shape)
                                    .clickable {
                                        textSize = size
                                        store.saveTextSize(size)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AeroCheck(chosen)
                                Spacer(Modifier.width(12.dp))
                                Text(size.label, color = Navy, fontSize = (17 * size.scale).sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { dialog = null }) { Text("Done") }
                }
            )

            DialogState.NewTab -> TextDialog(
                title = "New tab",
                initial = "",
                confirmLabel = "Create",
                onDismiss = { dialog = null },
                onConfirm = { name ->
                    val tab = NoteTab(newId(), name)
                    commit(tabs + tab)
                    selectedId = tab.id
                    dialog = null
                }
            )

            is DialogState.EditTab -> TextDialog(
                title = "Rename tab",
                initial = d.tab.name,
                confirmLabel = "Save",
                extraLabel = "Delete tab",
                onExtra = { dialog = DialogState.ConfirmDeleteTab(d.tab) },
                onDismiss = { dialog = null },
                onConfirm = { name ->
                    updateTab(d.tab.id) { it.copy(name = name) }
                    dialog = null
                }
            )

            is DialogState.ConfirmDeleteTab -> AlertDialog(
                onDismissRequest = { dialog = null },
                title = { Text("Delete “${d.tab.name}”?", color = Navy) },
                text = {
                    val count = tabs.firstOrNull { it.id == d.tab.id }?.items?.size ?: 0
                    Text("This removes the tab and its $count note(s). It can't be undone.")
                },
                confirmButton = {
                    TextButton(onClick = {
                        val remaining = tabs.filterNot { it.id == d.tab.id }
                            .ifEmpty { listOf(NoteTab(newId(), "My List")) }
                        commit(remaining)
                        if (selectedId == d.tab.id) selectedId = remaining.first().id
                        dialog = null
                    }) { Text("Delete", color = Danger) }
                },
                dismissButton = {
                    TextButton(onClick = { dialog = null }) { Text("Cancel") }
                }
            )

            is DialogState.EditItem -> TextDialog(
                title = "Edit note",
                initial = d.item.text,
                confirmLabel = "Save",
                extraLabel = "Delete",
                onExtra = {
                    updateTab(d.tabId) { t -> t.copy(items = t.items.filterNot { it.id == d.item.id }) }
                    dialog = null
                },
                onDismiss = { dialog = null },
                onConfirm = { text ->
                    updateTab(d.tabId) { t ->
                        t.copy(items = t.items.map { if (it.id == d.item.id) it.copy(text = text) else it })
                    }
                    dialog = null
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteRow(
    item: NoteItem,
    scale: Float,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.80f), Color.White.copy(alpha = 0.50f)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.95f), shape)
            .combinedClickable(onClick = onToggle, onLongClick = onEdit)
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AeroCheck(item.done)
        Spacer(Modifier.width(12.dp))
        Text(
            item.text,
            Modifier.weight(1f),
            color = if (item.done) Navy.copy(alpha = 0.45f) else Navy,
            fontSize = (17 * scale).sp,
            textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
        )
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Text("✕", color = Danger, fontSize = 16.sp)
        }
    }
}

@Composable
private fun TextDialog(
    title: String,
    initial: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    extraLabel: String? = null,
    onExtra: () -> Unit = {}
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DialogGlass,
        title = { Text(title, color = Navy) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val t = text.trim()
                if (t.isNotEmpty()) onConfirm(t)
            }) { Text(confirmLabel) }
        },
        dismissButton = {
            Row {
                if (extraLabel != null) {
                    TextButton(onClick = onExtra) { Text(extraLabel, color = Danger) }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
