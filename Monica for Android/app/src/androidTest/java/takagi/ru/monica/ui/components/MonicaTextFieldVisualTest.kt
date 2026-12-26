package takagi.ru.monica.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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

    private fun capture(name: String, fontScale: Float) {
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
                        Text("Master field (fontScale=$fontScale)")
                        MasterPasswordTextField(
                            value = "example",
                            onValueChange = {},
                            visible = true,
                            onVisibilityChange = {},
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        File(context.cacheDir, name).outputStream().use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
    }

    @Test
    fun masterPasswordNormal() = capture("pr3-master-normal.png", 1f)

    @Test
    fun masterPasswordLarge() = capture("pr3-master-large.png", 1.5f)
}
