package com.herbalkitchen.cabinets.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.herbalkitchen.cabinets.R
import com.herbalkitchen.cabinets.ui.HerbalViewModel
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeContainer
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeText
import com.herbalkitchen.cabinets.ui.theme.HerbalCardTextDark
import com.herbalkitchen.cabinets.ui.theme.HerbalCardTextMuted
import com.herbalkitchen.cabinets.ui.theme.HerbalDarkGreen
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldAccent

@Composable
fun DashboardScreen(
    viewModel: HerbalViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HerbalDarkGreen)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.p1_icon_header_logo_mark),
                contentDescription = "Logo",
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "Herbal Kitchen",
                color = HerbalBeigeText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, HerbalGoldAccent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.p1_image_home_hero_still_life),
                contentDescription = "Herbs",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))))
            )
            Text(
                text = "A practical cabinet for everyday soups, teas, and pantry herbs.",
                color = HerbalBeigeText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ActionCard(
                title = "Scan Herb",
                body = "Identify and add a pantry item.",
                imageRes = R.drawable.p1_icon_action_scan,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("start_scan_card"),
                onClick = { viewModel.selectTab("scan") }
            )
            ActionCard(
                title = "My Cabinet",
                body = "Review stock and recipes.",
                imageRes = R.drawable.p1_icon_action_cabinet,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .testTag("my_cabinet_card"),
                onClick = { viewModel.selectTab("cabinet") }
            )
        }

        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun ActionCard(
    title: String,
    body: String,
    imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = HerbalBeigeContainer),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                modifier = Modifier.size(60.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(title, color = HerbalCardTextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(body, color = HerbalCardTextMuted, fontSize = 12.sp)
        }
    }
}
