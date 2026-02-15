package com.farmeris.mobile.products.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.farmeris.mobile.R
import com.farmeris.mobile.products.model.ProductListItem

@Composable
fun ProductListItemCard(
    item: ProductListItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AsyncImage(
            model = item.cardImageUrl,
            contentDescription = stringResource(R.string.product_card_image_content_description),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color.LightGray),
            contentScale = ContentScale.Crop,
        )
        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(stringResource(R.string.product_card_seller_format, item.sellerId), style = MaterialTheme.typography.bodySmall)
        Text(item.subtitle, style = MaterialTheme.typography.bodyMedium)
        Text(item.priceLabel, style = MaterialTheme.typography.bodySmall)
        Text(item.tagsLabel, style = MaterialTheme.typography.bodySmall)
    }
}
