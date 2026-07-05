package com.herbalkitchen.cabinets.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.herbalkitchen.cabinets.R
import com.herbalkitchen.cabinets.model.NetworkArticle
import com.herbalkitchen.cabinets.ui.HerbalViewModel
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeContainer
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeText
import com.herbalkitchen.cabinets.ui.theme.HerbalCardTextDark
import com.herbalkitchen.cabinets.ui.theme.HerbalCardTextMuted
import com.herbalkitchen.cabinets.ui.theme.HerbalDarkGreen
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldAccent
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldLight

@Composable
fun PairingsScreen(
    viewModel: HerbalViewModel,
    modifier: Modifier = Modifier
) {
    var activeArticle by remember { mutableStateOf<NetworkArticle?>(null) }

    activeArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { activeArticle = null },
            title = { Text(article.title, color = HerbalCardTextDark, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(article.source, color = HerbalGoldAccent, fontWeight = FontWeight.Bold)
                    Text(article.articleContent, color = HerbalCardTextDark, lineHeight = 22.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = { activeArticle = null },
                    colors = ButtonDefaults.buttonColors(containerColor = HerbalDarkGreen)
                ) {
                    Text("Close", color = HerbalGoldLight)
                }
            },
            containerColor = HerbalBeigeContainer
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HerbalDarkGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pairings", color = HerbalBeigeText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "Home",
                color = HerbalGoldLight,
                modifier = Modifier.clickable { viewModel.selectTab("home") }
            )
        }

        viewModel.networkArticles.forEach { article ->
            PairingCard(article = article, onOpen = { activeArticle = article })
        }
    }
}

@Composable
private fun PairingCard(article: NetworkArticle, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = HerbalBeigeContainer),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(article.source, color = HerbalGoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(article.title, color = HerbalCardTextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(article.description, color = HerbalCardTextMuted, fontSize = 12.sp, lineHeight = 18.sp)
                Text(
                    text = "Read notes",
                    color = HerbalGoldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(onClick = onOpen)
                        .testTag("view_details_${article.id}")
                )
            }
            Image(
                painter = painterResource(article.imageResId ?: R.drawable.img_hero_herbs),
                contentDescription = article.title,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}
