package takagi.ru.monica.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.R
import takagi.ru.monica.data.KeePassCipherAlgorithm

class KeepassOptionDropdownTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun restrictedCipherMenuShowsOnlySuppliedChoicesAndClosesAfterSelection() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cipher = mutableStateOf(KeePassCipherAlgorithm.AES)
        val choices = listOf(KeePassCipherAlgorithm.AES, KeePassCipherAlgorithm.TWOFISH)
        compose.setContent {
            MaterialTheme {
                KeepassOptionDropdown(
                    label = "Cipher",
                    selectedText = cipher.value.toReadableLabel(),
                    options = choices,
                    optionLabel = { it.toReadableLabel() },
                    onSelected = { cipher.value = it }
                )
            }
        }
        compose.onNodeWithText(context.getString(R.string.local_keepass_cipher_aes)).performClick()
        compose.onNode(isPopup()).assertExists()
        compose.onNodeWithText(context.getString(R.string.local_keepass_cipher_chacha20)).assertDoesNotExist()
        val twofish = context.getString(R.string.local_keepass_cipher_twofish)
        compose.onNodeWithText(twofish).performClick()
        compose.waitForIdle()
        compose.onNode(isPopup()).assertDoesNotExist()
        compose.onNodeWithText(twofish).assertIsDisplayed()
        compose.runOnIdle { assertEquals(KeePassCipherAlgorithm.TWOFISH, cipher.value) }
    }
}
