package takagi.ru.monica.ui.category

import org.junit.Assert.*
import org.junit.Test
import takagi.ru.monica.credentialexchange.ImportDestination
import takagi.ru.monica.credentialexchange.ImportDestinationKind
import takagi.ru.monica.repository.DatabaseManagerLocation
import takagi.ru.monica.repository.ExternalFolderOption
import takagi.ru.monica.ui.components.matchesStoragePickerFolderQuery

class ExternalFolderOptionsTest {
    @Test fun nativeNamesAreNeverParsedAsPaths() {
        val store = ImportDestination(ImportDestinationKind.KEEPASS, 7)
        val option = ExternalFolderOption(DatabaseManagerLocation(store, "uuid"), "CI / CD", listOf("A/B", "Work"))
        val display = option.pickerDisplay()
        assertEquals("CI / CD", display.title)
        assertEquals("A/B > Work", display.parentPathLabel)
        assertEquals(2, display.depth)
        assertTrue(matchesStoragePickerFolderQuery(display.title, display.parentPathLabel, "work/ci"))
    }

    @Test fun duplicateTitlesKeepTheirNativeLocationAndRootIsExplicit() {
        val store = ImportDestination(ImportDestinationKind.MDBX, 8)
        val rows = listOf(ExternalFolderOption(DatabaseManagerLocation(store, "1"), "Leaf", listOf("A", "B")),
            ExternalFolderOption(DatabaseManagerLocation(store, "2"), "Leaf", listOf("C")))
        val result = rows.matchingFolders("a/b/leaf")
        assertEquals(listOf("1"), result.map { it.location.folderId })
        assertEquals("A / B", result.single().pickerDisplay().parentPathLabel)
        val root = ExternalFolderOption(DatabaseManagerLocation(store), "Root")
        assertNull(root.pickerDisplay().parentPathLabel)
        assertEquals(0, root.pickerDisplay().depth)
        assertEquals(3, (listOf(root) + rows).matchingFolders(" ").size)
    }
}
