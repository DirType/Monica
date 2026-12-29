package takagi.ru.monica.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import takagi.ru.monica.ui.components.LocalEntryContentStyle
import takagi.ru.monica.ui.components.LocalWalletContentEditor
import takagi.ru.monica.ui.components.TemplateFormSection

@Composable
internal fun WalletEditLoadingPlaceholder(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LoadingPlaceholderCard(lines = 2)
        LoadingPlaceholderCard(lines = 4)
        LoadingPlaceholderCard(lines = 3)
        LoadingPlaceholderCard(lines = 2)
    }
}

@Composable
private fun LoadingPlaceholderCard(lines: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LoadingPlaceholderBar(widthFraction = 0.38f, height = 18.dp)
            repeat(lines) { index ->
                LoadingPlaceholderBar(
                    widthFraction = when (index % 3) {
                        0 -> 0.88f
                        1 -> 0.72f
                        else -> 0.52f
                    },
                    height = 44.dp
                )
            }
        }
    }
}

@Composable
private fun LoadingPlaceholderBar(
    widthFraction: Float,
    height: androidx.compose.ui.unit.Dp
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(height),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
        content = {}
    )
}

@Composable
internal fun WalletInfoCard(
    title: String,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalEntryContentStyle provides true) {
        TemplateFormSection(if (LocalWalletContentEditor.current) "" else title) { content() }
    }
}
