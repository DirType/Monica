package takagi.ru.monica.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.ui.components.LocalEntryContentStyle
import takagi.ru.monica.ui.components.LocalWalletContentEditor

class WalletEditSharedComponentsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun sectionKeepsContentAndEntryStyleWithoutRepeatingEmbeddedTitle() {
        val embedded = mutableStateOf(false)
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalWalletContentEditor provides embedded.value) {
                    WalletInfoCard(title = "Test section") {
                        Text(if (LocalEntryContentStyle.current) "Styled test content" else "Unstyled test content")
                    }
                }
            }
        }
        compose.onNodeWithText("Test section").assertIsDisplayed()
        compose.onNodeWithText("Styled test content").assertIsDisplayed()
        compose.runOnIdle { embedded.value = true }
        compose.onNodeWithText("Test section").assertDoesNotExist()
        compose.onNodeWithText("Styled test content").assertIsDisplayed()
        compose.onNodeWithText("Unstyled test content").assertDoesNotExist()
    }
}
