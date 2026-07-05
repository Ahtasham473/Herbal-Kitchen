package com.herbalkitchen.cabinets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun RegisterScreen(
    viewModel: HerbalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val verificationCode by viewModel.verificationCode.collectAsState()
    val otpSent by viewModel.otpSent.collectAsState()
    val simulatedOtp by viewModel.simulatedOtp.collectAsState()
    val loginError by viewModel.loginError.collectAsState()

    LaunchedEffect(loginError) {
        loginError?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    LaunchedEffect(simulatedOtp) {
        simulatedOtp?.let { Toast.makeText(context, "Demo code: $it", Toast.LENGTH_LONG).show() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HerbalDarkGreen)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.p0_icon_logo_mark),
                contentDescription = "Logo",
                modifier = Modifier.size(72.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Herbal Kitchen Cabinets HK",
                color = HerbalBeigeText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Track, scan, and pair your home herbs.",
                color = HerbalGoldLight,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }

        Image(
            painter = painterResource(R.drawable.p0_image_auth_still_life),
            contentDescription = "Herbs",
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, HerbalGoldAccent.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = HerbalBeigeContainer),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = viewModel::updatePhoneNumber,
                    label = { Text("Hong Kong phone number") },
                    prefix = { Text("+852 ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phone_input")
                )

                if (otpSent) {
                    OutlinedTextField(
                        value = verificationCode,
                        onValueChange = viewModel::updateVerificationCode,
                        label = { Text("Verification code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_input")
                    )
                    Text(
                        text = "This local demo accepts the toast code or 1234.",
                        color = HerbalCardTextMuted,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = { if (otpSent) viewModel.verifyOtp() else viewModel.sendOtp() },
                    colors = ButtonDefaults.buttonColors(containerColor = HerbalDarkGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("action_button")
                ) {
                    Text(
                        text = if (otpSent) "Verify and continue" else "Send code",
                        color = HerbalGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "Your cabinet data stays local in this demo project.",
            color = HerbalBeigeText.copy(alpha = 0.75f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}
