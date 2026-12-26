package takagi.ru.monica.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import takagi.ru.monica.data.model.TemplateCredentialDraft
import takagi.ru.monica.ui.screens.CloudBackupTonalTextField
import java.io.File

/**
 * Simple visual checks for the changed field components at normal and large
 * system font scales. Screenshots are written to the target app cache and
 * pulled by the verification workflow.
 */
@RunWith(AndroidJUnit4::class)
class MonicaTextFieldVisualTest {
    @get:Rule
    val compose = createComposeRule()

    private fun capture(name: String, fontScale: Float, content: @Composable () -> Unit) {
        compose.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale),
            ) {
                MaterialTheme {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(Color.White)
                            .padding(16.dp),
                    ) {
                        Text("$name (fontScale=$fontScale)")
                        content()
                    }
                }
            }
        }
        compose.waitForIdle()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        File(context.cacheDir, "$name.png").outputStream().use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }

    @Test
    fun masterPasswordNormal() = capture("pr3-master-normal", 1f) {
        MasterPasswordTextField(
            value = "example",
            onValueChange = {},
            visible = true,
            onVisibilityChange = {},
        )
    }

    @Test
    fun masterPasswordLarge() = capture("pr3-master-large", 1.5f) {
        MasterPasswordTextField(
            value = "example",
            onValueChange = {},
            visible = true,
            onVisibilityChange = {},
        )
    }

    @Test
    fun cloudBackupNormal() = capture("pr3-cloud-normal", 1f) {
        CloudBackupTonalTextField(
            value = "example",
            onValueChange = {},
            label = "Cloud backup field",
        )
    }

    @Test
    fun cloudBackupLarge() = capture("pr3-cloud-large", 1.5f) {
        CloudBackupTonalTextField(
            value = "example",
            onValueChange = {},
            label = "Cloud backup field",
        )
    }

    @Test
    fun templateCredentialNormal() = capture("pr3-template-normal", 1f) {
        TemplateCredentialFields(
            draft = TemplateCredentialDraft(
                type = "API_KEY",
                values = mapOf(
                    "url" to "https://example.invalid",
                    "key" to "example-secret",
                ),
            ),
            onChange = { _ -> },
        )
    }

    @Test
    fun templateCredentialLarge() = capture("pr3-template-large", 1.5f) {
        TemplateCredentialFields(
            draft = TemplateCredentialDraft(
                type = "API_KEY",
                values = mapOf(
                    "url" to "https://example.invalid",
                    "key" to "example-secret",
                ),
            ),
            onChange = { _ -> },
        )
    }
}
