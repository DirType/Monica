package takagi.ru.monica.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import takagi.ru.monica.R
import takagi.ru.monica.data.KeePassOperationBlockReason

class KeePassBlockReasonLabelMappingTest {
    @Test
    fun mapsAllReasonsAndNullToExistingResources() {
        assertEquals(R.string.keepass_connection_status_missing, keepassBlockReasonResId(KeePassOperationBlockReason.MISSING_DATABASE))
        assertEquals(R.string.keepass_connection_status_needs_refresh, keepassBlockReasonResId(KeePassOperationBlockReason.NEEDS_REFRESH))
        assertEquals(R.string.keepass_connection_status_syncing, keepassBlockReasonResId(KeePassOperationBlockReason.SYNCING))
        assertEquals(R.string.keepass_connection_status_conflict, keepassBlockReasonResId(KeePassOperationBlockReason.CONFLICT))
        assertEquals(R.string.keepass_connection_status_failed, keepassBlockReasonResId(KeePassOperationBlockReason.FAILED))
        assertEquals(R.string.keepass_connection_status_needs_refresh, keepassBlockReasonResId(null))
    }
}
