package takagi.ru.monica.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.utils.FileSourceEntry

class CloudFileEntryListTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun duplicateNamesAndMissingIdsKeepDistinctRowsAndNativeSelection() {
        val entries = listOf(
            FileSourceEntry(id = "first", name = "vault.kdbx", path = "a/vault.kdbx", isDirectory = false),
            FileSourceEntry(id = "orphan.kdbx:false", name = "vault.kdbx", path = "b/vault.kdbx", isDirectory = false),
            FileSourceEntry(name = "orphan.kdbx", path = "orphan.kdbx", isDirectory = false),
            FileSourceEntry(name = "orphan.kdbx", path = "orphan.kdbx", isDirectory = false),
        )
        val clicked = mutableListOf<FileSourceEntry>()
        compose.setContent {
            MaterialTheme { ListContent(entries, onEntryClick = { clicked.add(it) }) }
        }
        compose.onAllNodesWithText("vault.kdbx").assertCountEquals(2)
        compose.onNodeWithText("a/vault.kdbx").assertIsEnabled().performClick()
        compose.onNodeWithText("b/vault.kdbx").assertIsEnabled().performClick()
        val disabled = compose.onAllNodesWithText("orphan.kdbx").assertCountEquals(2)
        disabled[0].assertIsNotEnabled().performTouchInput { click() }
        disabled[1].assertIsNotEnabled().performTouchInput { click() }
        compose.runOnIdle { assertEquals(entries.take(2), clicked) }
    }

    @Test
    fun folderClickKeepsRemoteIdAndPath() {
        val folder = FileSourceEntry(id = "folder-id", name = "Shared", path = "parent/Shared", isDirectory = true)
        val clicked = mutableListOf<FileSourceEntry>()
        compose.setContent {
            MaterialTheme { ListContent(listOf(folder), onEntryClick = { clicked.add(it) }) }
        }
        compose.onNodeWithText("parent/Shared").assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(listOf(folder), clicked) }
    }

    @Test
    fun loadingAndEmptyAreMutuallyExclusive() {
        val loading = androidx.compose.runtime.mutableStateOf(true)
        compose.setContent {
            MaterialTheme { ListContent(emptyList(), loading = loading.value) }
        }
        compose.onNodeWithText("Loading files").assertIsDisplayed()
        compose.onNodeWithText("Empty directory").assertDoesNotExist()
        compose.runOnIdle { loading.value = false }
        compose.onNodeWithText("Empty directory").assertIsDisplayed()
        compose.onNodeWithText("Loading files").assertDoesNotExist()
    }

    @Composable
    private fun ListContent(
        entries: List<FileSourceEntry>,
        loading: Boolean = false,
        onEntryClick: (FileSourceEntry) -> Unit = {},
    ) {
        CloudFileEntryList(
            entries = entries,
            isLoading = loading,
            loadingMessage = "Loading files",
            emptyMessage = "Empty directory",
            entryEnabled = { it.id != null },
            entrySelected = { false },
            entryIcon = { if (it.isDirectory) Icons.Default.Folder else Icons.Default.Link },
            entrySupportingText = { it.path.takeUnless { path -> path == it.name } },
            onEntryClick = onEntryClick,
        )
    }
}
