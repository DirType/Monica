package takagi.ru.monica.ui.screens

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class KeePassCreateFolderDialogGuardTest {
    @Test
    fun browsersShareOnlyTheFormAndKeepTheirCreationTargets() {
        checkBrowser("WebDav", "webdav", false, "displayedPath, folderName", "canOperate(connection)")
        checkBrowser("OneDrive", "onedrive", false, "currentPath = currentPath", "accountId = session!!.accountId")
        checkBrowser("GoogleDrive", "gdrive", true, "folderPath, folderId, folderName", "request != requestNumber")
    }

    private fun checkBrowser(provider: String, resource: String, saveText: Boolean, vararg targets: String) {
        val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
            .first { File(it, "app/src/main").isDirectory }
        val source = File(root, "app/src/main/java/takagi/ru/monica/ui/screens/LocalKeePass${provider}Browser.kt").readText()
        val call = source.substringAfter("KeePassCreateFolderDialog(", "").substringBefore("\n        )")
        assertTrue(provider, call.contains("R.string.keepass_${resource}_create_folder_title"))
        assertTrue(provider, call.contains("R.string.keepass_${resource}_create_folder_message"))
        assertTrue(provider, call.contains("saveTextState = $saveText"))
        assertTrue(provider, call.contains("viewModel.create${provider}Folder("))
        targets.forEach { assertTrue("$provider needs $it", call.contains(it)) }
    }
}
