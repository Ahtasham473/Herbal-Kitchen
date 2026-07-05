package com.herbalkitchen.cabinets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldLight

private data class ScanCandidate(val name: String, val confidence: Int, val imageRes: Int)

@Composable
fun ScanResultScreen(
    viewModel: HerbalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedScanId by viewModel.selectedScanId.collectAsState()
    val imageQuality by viewModel.imageQuality.collectAsState()
    val capturedBitmap by viewModel.scanCaptureBitmap.collectAsState()
    val capturedRes by viewModel.scanCaptureRes.collectAsState()
    val candidates = listOf(
        ScanCandidate("Red dates", 91, R.drawable.p2_image_option_red_date),
        ScanCandidate("Goji berries", 6, R.drawable.p2_image_option_goji),
        ScanCandidate("Longan", 3, R.drawable.p2_image_option_longan)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HerbalDarkGreen)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Scan result", color = HerbalBeigeText, fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, HerbalGoldAccent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
        ) {
            val previewBitmap = capturedBitmap
            if (previewBitmap != null) {
                Image(previewBitmap.asImageBitmap(), "Scanned herb", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Image(painterResource(capturedRes), "Scanned herb", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
            Text(
                text = "Quality: $imageQuality",
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HerbalBeigeContainer),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Best matches", color = HerbalCardTextDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                candidates.forEach { candidate ->
                    CandidateRow(
                        candidate = candidate,
                        selected = candidate.name == selectedScanId,
                        onClick = { viewModel.selectScanHerb(candidate.name) }
                    )
                }
            }
        }

        Button(
            onClick = {
                viewModel.addScannedHerbToCabinet()
                Toast.makeText(context, "Added 90g $selectedScanId", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = HerbalGoldAccent),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("add_to_cabinet_btn")
        ) {
            Text("Add to cabinet", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { viewModel.selectTab("cabinet") },
                modifier = Modifier.weight(1f).testTag("view_cabinet_btn")
            ) {
                Text("Cabinet", color = HerbalGoldLight)
            }
            OutlinedButton(
                onClick = { viewModel.setScanState("viewfinder") },
                modifier = Modifier.weight(1f).testTag("retake_btn")
            ) {
                Text("Retake", color = HerbalGoldLight)
            }
        }
    }
}

@Composable
private fun CandidateRow(candidate: ScanCandidate, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) HerbalGoldAccent.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(candidate.imageRes),
            contentDescription = candidate.name,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(candidate.name, color = HerbalCardTextDark, fontWeight = FontWeight.Bold)
                Text("${candidate.confidence}%", color = HerbalCardTextMuted)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { candidate.confidence / 100f },
                color = HerbalDarkGreen,
                trackColor = HerbalCardTextMuted.copy(alpha = 0.15f),
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )
        }
    }
}
