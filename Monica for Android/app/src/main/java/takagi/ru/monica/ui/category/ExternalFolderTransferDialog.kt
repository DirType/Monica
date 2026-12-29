package takagi.ru.monica.ui.category

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import takagi.ru.monica.R
import takagi.ru.monica.credentialexchange.ImportDestinationKind
import takagi.ru.monica.repository.ExternalFolderOption
import takagi.ru.monica.ui.components.StoragePickerRow
import takagi.ru.monica.ui.components.StoragePickerSearchField
import takagi.ru.monica.repository.DatabaseManagerLocation
import takagi.ru.monica.repository.DatabaseManagerStore
import takagi.ru.monica.ui.screens.rememberScreenStrings

/** One centered dialog, bounded and scrollable at large font and display sizes. */
@Composable
internal fun ExternalFolderTransferDialog(
    name: String, copy: Boolean, onDismiss: () -> Unit,
    loadStores: suspend () -> List<DatabaseManagerStore>,
    loadFolders: suspend (DatabaseManagerStore) -> List<ExternalFolderOption>,
    usePicker: Boolean,
    accountHint: String? = null,
    onConfirm: suspend (DatabaseManagerLocation) -> Unit,
) {
    var store by remember { mutableStateOf<DatabaseManagerStore?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var databaseQuery by remember { mutableStateOf("") }
    var folderQuery by remember(store) { mutableStateOf("") }
    val current = store
    // Each load owns its state, including its finally block. A late result cannot
    // enable the root row or restore the previous selection after a store change.
    var stores by remember(current, reload) { mutableStateOf<List<DatabaseManagerStore>>(emptyList()) }
    var folders by remember(current, reload) { mutableStateOf<List<ExternalFolderOption>>(emptyList()) }
    var selection by remember(current, reload) { mutableStateOf<ExternalFolderOption?>(null) }
    var loading by remember(current, reload) { mutableStateOf(true) }
    var error by remember(current, reload) { mutableStateOf<String?>(null) }
    val screenStrings = rememberScreenStrings()
    val scope = rememberCoroutineScope()
    LaunchedEffect(current, reload) {
        try {
            if (current == null) stores = loadStores() else folders = loadFolders(current)
        } catch (cancel: CancellationException) { throw cancel }
        catch (failure: Exception) { error = failure.message.orEmpty() }
        finally { loading = false }
    }
    val query = if (current == null) databaseQuery else folderQuery
    val shownStores = stores.filter { it.title.contains(databaseQuery.trim(), ignoreCase = true) }
    val locations = if (current != null && !loading && (error == null || selection != null)) {
        val root = ExternalFolderOption(DatabaseManagerLocation(current.key), stringResource(R.string.external_folder_root))
        (listOf(root) + folders).matchingFolders(folderQuery)
    } else emptyList()
    AlertDialog(
        modifier = Modifier.testTag("external-folder-transfer"),
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(if (copy) R.string.copy else R.string.move)) },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(name, style = MaterialTheme.typography.bodyMedium)
            if (current != null) TextButton(modifier = Modifier.testTag("external-folder-back"),
                enabled = !busy, onClick = { store = null }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null); Spacer(Modifier.width(8.dp)); Text(current.title)
            }
            Text(stringResource(R.string.external_folder_choose_destination), style = MaterialTheme.typography.labelLarge)
            if (usePicker) StoragePickerSearchField(query, { value ->
                if (current == null) databaseQuery = value else folderQuery = value
            }, enabled = !busy)
            if (loading || busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            key(current, query, reload) {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (current == null) itemsIndexed(shownStores, key = { _, option -> option.key.key }) { index, option ->
                        val tag = Modifier.testTag("external-folder-store-${option.key.key}")
                        if (usePicker) {
                            val icon = when (option.key.kind) {
                                ImportDestinationKind.KEEPASS -> Icons.Default.Key
                                ImportDestinationKind.LOCAL -> Icons.Default.Shield
                                else -> Icons.Default.Storage
                            }
                            StoragePickerRow(option.title, icon, false, { store = option }, index, shownStores.lastIndex,
                                modifier = tag, enabled = !busy && !loading)
                        } else ListItem(headlineContent = { Text(option.title) },
                            modifier = tag.clickable(enabled = !busy && !loading) { store = option })
                    } else itemsIndexed(locations, key = { _, option -> option.location.folderId.orEmpty() }) { index, option ->
                        val id = option.location.folderId
                        val tag = Modifier.testTag("external-folder-location-${id ?: "root"}")
                        if (usePicker) {
                            val display = option.pickerDisplay()
                            StoragePickerRow(display.title, if (id == null) Icons.Default.FolderOff else Icons.Default.Folder,
                                selection == option, { selection = option }, index, locations.lastIndex,
                                modifier = tag, supportingText = display.parentPathLabel, depth = display.depth, enabled = !busy)
                        } else ListItem(headlineContent = { Text(option.name) },
                            leadingContent = { RadioButton(selection == option, onClick = null, enabled = !busy) },
                            modifier = tag.clickable(enabled = !busy) { selection = option })
                    }
                }
            }
            if (!loading && error == null && query.isNotBlank() &&
                (if (current == null) shownStores.isEmpty() else locations.isEmpty())) {
                Text(stringResource(R.string.no_results))
            }
            selection?.takeIf { usePicker && it !in locations }?.let { chosen ->
                Text(stringResource(R.string.legacy_ui_target_label, (chosen.ancestors + chosen.name).joinToString(" / ")))
            }
            Text(stringResource(if (copy) R.string.external_folder_copy_hint else R.string.external_folder_move_hint),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            accountHint?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            error?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
                TextButton(enabled = !busy, onClick = { reload++ }) { Text(stringResource(R.string.retry)) }
            }
        } },
        confirmButton = { TextButton(modifier = Modifier.testTag("external-folder-confirm"), enabled = selection != null && !loading && !busy, onClick = {
            if (busy || loading || store != current) return@TextButton
            val destination = selection?.location ?: return@TextButton
            busy = true
            error = null
            scope.launch {
                try { onConfirm(destination); onDismiss() }
                catch (cancel: CancellationException) { throw cancel }
                catch (failure: Exception) { error = screenStrings.get(R.string.save_failed_with_error, failure.message.orEmpty()) }
                finally { busy = false }
            }
        }) { Text(stringResource(if (copy) R.string.copy else R.string.move)) } },
        dismissButton = { TextButton(enabled = !busy, onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
