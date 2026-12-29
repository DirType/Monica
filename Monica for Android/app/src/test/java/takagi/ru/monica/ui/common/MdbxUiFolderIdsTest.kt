package takagi.ru.monica.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test

class MdbxUiFolderIdsTest {
    @Test
    fun normalizesOnlyBlankAndExactRootMarkers() {
        val cases = listOf(
            null to null,
            "" to null,
            "  \t" to null,
            "root" to null,
            "RoOt" to null,
            "  ROOT  " to null,
            "Folder_AbC-123" to "Folder_AbC-123",
            "  Folder_AbC-123  " to "Folder_AbC-123",
            "root_prefix" to "root_prefix",
            "root/child" to "root/child",
            "  ROOT/Child  " to "ROOT/Child"
        )
        cases.forEach { (input, expected) ->
            assertEquals("Parent: $input", expected, input.normalizedMdbxParentId())
        }
    }
}
