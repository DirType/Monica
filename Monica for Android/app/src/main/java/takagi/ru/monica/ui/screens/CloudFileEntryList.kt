package takagi.ru.monica.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import takagi.ru.monica.utils.FileSourceEntry

/** Shared presentation only; callers own remote identity, navigation and selection. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun CloudFileEntryList(
    entries: List<FileSourceEntry>,
    isLoading: Boolean,
    emptyMessage: String,
    entryEnabled: (FileSourceEntry) -> Boolean,
    entrySelected: (FileSourceEntry) -> Boolean,
    entryIcon: (FileSourceEntry) -> ImageVector,
    entrySupportingText: @Composable (FileSourceEntry) -> String?,
    onEntryClick: (FileSourceEntry) -> Unit,
    tileContainerColor: Color = databaseManagementInnerTileColor(),
    loadingMessage: String? = null,
    maxTextLines: Int = 1,
) {
    val colors = MaterialTheme.colorScheme
    val entryKeys = remember(entries) {
        val idCounts = entries.mapNotNull { it.id }.groupingBy { it }.eachCount()
        entries.mapIndexed { index, entry ->
            val id = entry.id
            when {
                id != null && idCounts[id] == 1 -> "id:$id"
                id != null -> "duplicate:$index:$id"
                else -> "missing:$index:${entry.path}:${entry.isDirectory}"
            }
        }
    }
    when {
        isLoading && loadingMessage != null -> Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            DatabaseManagementExpressiveSpinner(color = colors.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(loadingMessage, color = colors.onSurfaceVariant)
        }
        isLoading -> Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 26.dp),
            contentAlignment = Alignment.Center
        ) {
            DatabaseManagementExpressiveSpinner(
                color = colors.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        entries.isEmpty() -> Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = tileContainerColor,
        ) {
            Text(
                text = emptyMessage,
                modifier = Modifier.padding(18.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(DatabaseManagementGroupSpacing),
        ) {
            itemsIndexed(entries, key = { index, _ -> entryKeys[index] }) { index, entry ->
                val enabled = entryEnabled(entry)
                val selected = entrySelected(entry)
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val shape = rememberDatabaseManagementInteractiveShape(
                    radii = DatabaseManagementCornerRadii.vertical(
                        first = index == 0,
                        last = index == entries.lastIndex,
                        outer = 20.dp,
                        inner = 6.dp,
                    ),
                    pressed = pressed && enabled,
                    pressedRadius = 12.dp,
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable(
                            enabled = enabled,
                            role = Role.Button,
                            interactionSource = interactionSource,
                            indication = ripple(color = colors.primary),
                            onClick = { onEntryClick(entry) },
                        ),
                    shape = shape,
                    color = if (selected) {
                        colors.primaryContainer.copy(alpha = 0.72f)
                    } else {
                        tileContainerColor
                    },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = if (selected) MaterialShapes.Cookie6Sided.toShape() else RoundedCornerShape(10.dp),
                            color = when {
                                selected -> colors.primary.copy(alpha = 0.16f)
                                entry.isDirectory -> colors.primaryContainer.copy(alpha = 0.58f)
                                enabled -> colors.secondaryContainer.copy(alpha = 0.50f)
                                else -> colors.surfaceContainerHighest.copy(alpha = 0.45f)
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = entryIcon(entry),
                                    contentDescription = null,
                                    tint = when {
                                        selected -> colors.primary
                                        entry.isDirectory -> colors.primary
                                        enabled -> colors.onSurfaceVariant
                                        else -> colors.outlineVariant
                                    },
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = when {
                                    selected -> colors.onPrimaryContainer
                                    enabled -> colors.onSurface
                                    else -> colors.outline
                                },
                                maxLines = maxTextLines,
                                overflow = TextOverflow.Ellipsis
                            )
                            entrySupportingText(entry)?.let { supporting ->
                                Text(
                                    text = supporting,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) colors.onPrimaryContainer.copy(alpha = 0.82f) else colors.onSurfaceVariant,
                                    maxLines = maxTextLines,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = if (selected) Icons.Default.CheckCircle
                            else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (selected) colors.primary
                            else colors.onSurfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
