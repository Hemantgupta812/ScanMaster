package com.scanmaster.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import coil.compose.AsyncImage
import com.scanmaster.core.designsystem.ScanMasterSpacing
import com.scanmaster.core.domain.model.Document
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DocumentCard(
    document: Document,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Document ${document.title}" }
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = ScanMasterSpacing.extraSmall),
    ) {
        Column {
            AsyncImage(
                model = document.thumbnailPath,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f),
                contentScale = ContentScale.Crop,
            )
            Text(
                text = document.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(ScanMasterSpacing.small),
                maxLines = 1,
            )
            Text(
                text = "${document.pageCount} pages · ${formatDate(document.updatedAt)}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(
                    start = ScanMasterSpacing.small,
                    end = ScanMasterSpacing.small,
                    bottom = ScanMasterSpacing.small,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return formatter.format(Date(timestamp))
}
