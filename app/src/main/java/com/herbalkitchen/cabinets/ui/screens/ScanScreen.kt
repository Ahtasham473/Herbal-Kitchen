package com.herbalkitchen.cabinets.ui.screens

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.herbalkitchen.cabinets.ui.theme.HerbalBeigeText
import com.herbalkitchen.cabinets.ui.theme.HerbalDarkGreen
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldAccent
import com.herbalkitchen.cabinets.ui.theme.HerbalGoldLight
import com.herbalkitchen.cabinets.ui.theme.HerbalGreenAccent
import kotlinx.coroutines.delay

@Composable
fun ScanScreen(
    viewModel: HerbalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scanState by viewModel.scanState.collectAsState()
    val capturedBitmap by viewModel.scanCaptureBitmap.collectAsState()

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            viewModel.setScanCaptureBitmap(bitmap)
            viewModel.setScanState("loading")
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                if (android.os.Build.VERSION.SDK_INT >= 28) {
                    val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                    android.graphics.ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.onSuccess {
                viewModel.setScanCaptureBitmap(it)
                viewModel.setScanState("loading")
            }.onFailure {
                Toast.makeText(context, "Could not load image.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (scanState == "loading") {
        LoadingScan(viewModel = viewModel)
        return
    }

    val transition = rememberInfiniteTransition(label = "scan-line")
    val scanOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scanOffset"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HerbalDarkGreen)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Scan herb", color = HerbalBeigeText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = { viewModel.setScanState("loading") },
                colors = ButtonDefaults.buttonColors(containerColor = HerbalGoldAccent)
            ) {
                Text("Demo")
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, HerbalGoldAccent.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
        ) {
            val previewBitmap = capturedBitmap
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap.asImageBitmap(),
                    contentDescription = "Selected herb photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(HerbalGreenAccent, Color(0xFF02100A)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = HerbalGoldLight,
                        modifier = Modifier.size(76.dp)
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .offset(y = maxHeight * scanOffset)
                        .background(HerbalGoldAccent)
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(18.dp),
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HerbalGoldLight.copy(alpha = 0.3f))
            ) {
                Text(
                    text = "Place one herb in the frame",
                    color = HerbalBeigeText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(HerbalGreenAccent)
                    .testTag("gallery_picker")
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = HerbalGoldLight)
            }

            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(5.dp, HerbalGoldLight, CircleShape)
                    .clickable {
                        runCatching {
                            cameraLauncher.launch(Intent(MediaStore.ACTION_IMAGE_CAPTURE))
                        }.onFailure {
                            viewModel.setScanState("loading")
                        }
                    }
                    .testTag("shutter_button")
            )

            IconButton(
                onClick = { viewModel.selectTab("home") },
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(HerbalGreenAccent)
            ) {
                Text("X", color = HerbalGoldLight, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LoadingScan(viewModel: HerbalViewModel) {
    LaunchedEffect(Unit) {
        delay(1600)
        viewModel.selectScanHerb("Red dates")
        viewModel.setScanState("result")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HerbalDarkGreen)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = HerbalGoldAccent, trackColor = HerbalGoldLight.copy(alpha = 0.2f))
        Spacer(Modifier.height(22.dp))
        Text("Checking image quality", color = HerbalBeigeText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Running local demo identification...", color = HerbalGoldLight, fontSize = 14.sp)
    }
}
