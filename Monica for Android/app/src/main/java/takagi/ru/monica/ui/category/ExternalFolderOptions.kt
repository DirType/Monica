package takagi.ru.monica.ui.category

import takagi.ru.monica.credentialexchange.ImportDestinationKind
import takagi.ru.monica.repository.ExternalFolderOption
import takagi.ru.monica.ui.components.StoragePickerFolderDisplay
import takagi.ru.monica.ui.components.matchesStoragePickerFolderQuery
import takagi.ru.monica.utils.KEEPASS_DISPLAY_PATH_SEPARATOR

internal fun ExternalFolderOption.pickerDisplay(): StoragePickerFolderDisplay {
    val separator = if (location.database.kind == ImportDestinationKind.KEEPASS) KEEPASS_DISPLAY_PATH_SEPARATOR else " / "
    return StoragePickerFolderDisplay(name, ancestors.takeIf { it.isNotEmpty() }?.joinToString(separator), ancestors.size)
}

internal fun List<ExternalFolderOption>.matchingFolders(query: String) =
    if (query.isBlank()) this else filter {
        val display = it.pickerDisplay()
        matchesStoragePickerFolderQuery(display.title, display.parentPathLabel, query)
    }
