package takagi.ru.monica.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.R

class KeePassCreateFolderDialogTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun rejectsBlankNamesAndLeavesDismissalToTheBrowser() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val created = mutableListOf<String>()
        var dismissals = 0
        compose.setContent {
            MaterialTheme {
                KeePassCreateFolderDialog(
                    title = "New folder",
                    message = "In test directory",
                    saveTextState = false,
                    onDismiss = { dismissals++ },
                    onCreate = { created.add(it) }
                )
            }
        }

        compose.onNodeWithText("In test directory").assertIsDisplayed()
        val field = compose.onNode(hasSetTextAction())
        val confirm = compose.onNodeWithText(context.getString(R.string.keepass_webdav_create_folder_confirm))
        confirm.assertIsNotEnabled()
        field.performTextReplacement("   ")
        confirm.assertIsNotEnabled()
        field.performTextReplacement("  Test folder  ")
        confirm.assertIsEnabled().performClick()
        compose.runOnIdle {
            assertEquals(listOf("Test folder"), created)
            assertEquals(0, dismissals)
        }
        compose.onNodeWithText(context.getString(R.string.cancel)).performClick()
        compose.runOnIdle {
            assertEquals(1, dismissals)
            assertEquals(1, created.size)
        }
    }
}
