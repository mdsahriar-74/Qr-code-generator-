// Navigation destinations
package com.qrcode.studio.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qrcode.studio.model.QrType
import com.qrcode.studio.viewmodel.QrConfig
import com.qrcode.studio.viewmodel.QrGeneratorViewModel
import com.qrcode.studio.viewmodel.UiState

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Output : Screen("output/{bitmapUri}") {
        fun createRoute(bitmapUri: String) = "output/$bitmapUri"
    }
}

// Icon mapping for types
val TypeIcons = mapOf(
    QrType.TEXT to Icons.Default.Text,
    QrType.WIFI to Icons.Default.VpnKey,
    QrType.EMAIL to Icons.Default.Mail,
    QrType.PHONE to Icons.Default.Phone,
    QrType.VCARD to Icons.Default.Person
)

@Composable
fun QrTypePill(
    type: QrType,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (active) Modifier.background(Brush.linearGradient(listOf(Color(0xFF6366f1), Color(0xFF4f46e5)))) else Modifier.background(Color.White.copy(alpha = 0.5f)))
            .border(1.dp, if (active) Color.Transparent else Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = TypeIcons[type] ?: Icons.Default.Text,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = if (active) Color.White else Color.Gray
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = type.label,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = if (active) Color.White else Color.Gray
            )
        }
    }
}

@Composable
fun InputField(
    label: String,
    icon: ImageVector,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardType: androidx.compose.ui.text.input.KeyboardType = androidx.compose.ui.text.input.KeyboardType.Text,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(placeholder, fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f))
        },
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF6366f1))
                Spacer(Modifier.width(4.dp))
                Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            }
        },
        singleLine = maxLines == 1,
        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF6366f1),
            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f),
            focusedLabelColor = Color(0xFF6366f1)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun GenerateButton(
    onClick: () -> Unit,
    isLoading: Boolean
) {
    var shimmer by remember { mutableStateOf(false) }

    LaunchedEffect(isLoading) {
        if (isLoading) {
            while (isLoading) {
                shimmer = !shimmer
                kotlinx.coroutines.delay(200)
            }
        }
    }

    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366f1)),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = Color.White)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Generating...", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
        } else {
            // Shimmer shine effect on hover
            Box(modifier = Modifier.fillMaxSize()) {
                IconButton(onClick = { /* nothing */ }) {
                    Icon(Icons.Default.Selfie, contentDescription = null, modifier = Modifier.alpha(0f))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Generate QR Code",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(18.dp)
                        .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(50))
                ) {
                    Icon(Icons.Default.Spark, contentDescription = null, modifier = Modifier.align(Alignment.Center).size(14.dp), tint = Color.White)
                }
            }
        }
    }
}
