package com.qrcode.studio.ui

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qrcode.studio.viewmodel.QrGeneratorViewModel
import com.qrcode.studio.viewmodel.UiState
import com.qrcode.studio.model.QrType
import com.qrcode.studio.repository.QrRepository
import java.io.File

class MainActivity : ComponentActivity() {

    private val viewModel: QrGeneratorViewModel by viewModels {
        QrGeneratorViewModel.Factory(QrRepository(this))
    }

    private var generatedBitmap by mutableStateOf<Bitmap?>(null)
    private var bitmapUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QRStudioTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .background(Brush.linearGradient(listOf(Color(0xFF6366f1), Color(0xFF4f46e5), Color(0xFFec4899))))
                                .padding(horizontal(16.dp), vertical(14.dp))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        "QR Studio",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        "Professional QR Code Generator",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                Text(
                                    "v1.0",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .padding(horizontal(8.dp), vertical(4.dp))
                                )
                            }
                        }

                        // Content Area
                        if (generatedBitmap != null && bitmapUri != null) {
                            // Show generated QR
                            GeneratedQROutput(
                                bitmap = generatedBitmap!!,
                                uri = bitmapUri!!,
                                onBack = {
                                    generatedBitmap = null
                                    bitmapUri = null
                                },
                                onSave = { saveBitmapToDownloads(it) }
                            )
                        } else {
                            // Show input form
                            InputFormScreen(
                                viewModel = viewModel,
                                onGenerate = { bitmap ->
                                    val uri = saveTempBitmap(bitmap)
                                    generatedBitmap = bitmap
                                    bitmapUri = uri
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun saveTempBitmap(bitmap: Bitmap): Uri {
        val file = File(cacheDir, "qr_${System.currentTimeMillis()}.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
            out.flush()
        }
        return Uri.fromFile(file)
    }

    private fun saveBitmapToDownloads(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(filesDir, "qrcode.png").apply {
                outputStream().use { outputStream ->
                    inputStream?.copyTo(outputStream)
                }
            }
            Toast.makeText(this, "Saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun InputFormScreen(viewModel: QrGeneratorViewModel, onGenerate: (android.graphics.Bitmap) -> Unit) {
    val uiState by produceInitialStateFlow(viewModel)

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            val bitmap = (uiState as UiState.Success).bitmap
            onGenerate(bitmap)
            viewModel.clear()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Type Selector Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QrType.entries.forEachIndexed { index, type ->
                    val isSelected = viewModel.selectedType.value == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .then(if (isSelected) Modifier.background(Brush.linearGradient(listOf(Color(0xFF6366f1), Color(0xFF4f46e5)))) else Modifier.background(Color.White))
                            .border(
                                1.5.dp,
                                if (isSelected) Color.Transparent else Color.LightGray.copy(alpha = 0.3f),
                                RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                viewModel.setType(type)
                            }
                            .padding(horizontal(4.dp), vertical(6.dp))
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = when (type) {
                                    QrType.TEXT -> Icons.Default.Text
                                    QrType.WIFI -> Icons.Default.VpnKey
                                    QrType.EMAIL -> Icons.Default.Mail
                                    QrType.PHONE -> Icons.Default.Phone
                                    QrType.VCARD -> Icons.Default.Person
                                },
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (isSelected) Color.White else Color(0xFF6b7280)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = type.label.replace(" / ", "\n"),
                                fontWeight = FontWeight.Medium,
                                fontSize = 9.sp,
                                color = if (isSelected) Color.White else Color(0xFF6b7280),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Form Fields based on selected type
            var currentTab by remember { mutableIntStateOf(QrType.TEXT.ordinal) }
            val types = QrType.entries.toList()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal(12.dp)),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Text/URL Tab
                if (currentTab == 0 || types[0] == viewModel.selectedType.value) {
                    OutlinedTextField(
                        value = viewModel.textInput,
                        onValueChange = { viewModel.textInput = it },
                        placeholder = { Text("Enter text or URL...", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Text, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Your Content", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        singleLine = false,
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 70.dp)
                    )
                    currentTab = 0
                }

                // WiFi Tab
                if (currentTab == 1 || types[1] == viewModel.selectedType.value) {
                    OutlinedTextField(
                        value = viewModel.wifiSsid,
                        onValueChange = { viewModel.wifiSsid = it },
                        placeholder = { Text("Network name (SSID)", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Network Name", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.wifiPassword,
                        onValueChange = { viewModel.wifiPassword = it },
                        placeholder = { Text("WiFi password", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Password", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    currentTab = 1
                }

                // Email Tab
                if (currentTab == 2 || types[2] == viewModel.selectedType.value) {
                    OutlinedTextField(
                        value = viewModel.emailAddr,
                        onValueChange = { viewModel.emailAddr = it },
                        placeholder = { Text("hello@example.com", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AtSign, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Email Address", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.emailSubject,
                        onValueChange = { viewModel.emailSubject = it },
                        placeholder = { Text("Subject", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Subject", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.emailBody,
                        onValueChange = { viewModel.emailBody = it },
                        placeholder = { Text("Write your message...", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Message", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        singleLine = false,
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                    )
                    currentTab = 2
                }

                // Phone Tab
                if (currentTab == 3 || types[3] == viewModel.selectedType.value) {
                    OutlinedTextField(
                        value = viewModel.phoneNumber,
                        onValueChange = { viewModel.phoneNumber = it },
                        placeholder = { Text("+880 1XXX-XXXXXX", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Smartphone, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Phone Number", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    currentTab = 3
                }

                // vCard Tab
                if (currentTab == 4 || types[4] == viewModel.selectedType.value) {
                    OutlinedTextField(
                        value = viewModel.vcardFirst,
                        onValueChange = { viewModel.vcardFirst = it },
                        placeholder = { Text("John", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("First Name", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.vcardLast,
                        onValueChange = { viewModel.vcardLast = it },
                        placeholder = { Text("Doe", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Last Name", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.vcardOrg,
                        onValueChange = { viewModel.vcardOrg = it },
                        placeholder = { Text("Company Inc.", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Organization", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.vcardPhone,
                        onValueChange = { viewModel.vcardPhone = it },
                        placeholder = { Text("+880 1XXX-XXXXXX", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Phone", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.vcardEmail,
                        onValueChange = { viewModel.vcardEmail = it },
                        placeholder = { Text("john@company.com", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Email", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = viewModel.vcardWebsite,
                        onValueChange = { viewModel.vcardWebsite = it },
                        placeholder = { Text("https://example.com", fontSize = 12.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Globe, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF6366f1))
                                Spacer(Modifier.width(3.dp))
                                Text("Website", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6366f1),
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    currentTab = 4
                }

                // Customization Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Customize", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Preset colors grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(8) { index ->
                                val gradientColors = when (index) {
                                    0 -> listOf(Color(0xFF1a1a2e), Color(0xFF16213e))
                                    1 -> listOf(Color(0xFFFF6B6B), Color(0xFFEE5A24))
                                    2 -> listOf(Color(0xFF4ECDC4), Color(0xFF44BD97))
                                    3 -> listOf(Color(0xFF6C5CE7), Color(0xFFA55EEA))
                                    4 -> listOf(Color(0xFFFFCB6E), Color(0xFFE17055))
                                    5 -> listOf(Color(0xFF00B894), Color(0xFF55EFB4))
                                    6 -> listOf(Color(0xFFE84393), Color(0xFFFF79A8))
                                    else -> listOf(Color(0xFF0984E3), Color(0xFF74B9FF))
                                }
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Brush.linearGradient(gradientColors))
                                        .border(2.dp, Color.White, RoundedCornerShape(6.dp))
                                        .clickable {
                                            viewModel.updateConfig { copy(fgColor = gradientColors[0].value.toInt(), bgColor = gradientColors[1].value.toInt()) }
                                        }
                                        .padding(1.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Foreground color section
                        Text("Foreground", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier.size(30.dp),
                                shape = RoundedCornerShape(6.dp),
                                color = Color(viewModel.config.fgColor)
                            ) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            ExpandedMiniPicker(
                                initialColor = viewModel.config.fgColor,
                                onColorSelected = { color -> viewModel.updateConfig { copy(fgColor = color) } }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Background color section
                        Text("Background", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier.size(30.dp),
                                shape = RoundedCornerShape(6.dp),
                                color = Color(viewModel.config.bgColor)
                            ) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            ExpandedMiniPicker(
                                initialColor = viewModel.config.bgColor,
                                onColorSelected = { color -> viewModel.updateConfig { copy(bgColor = color) } }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Size slider
                        Text("Size: ${viewModel.config.qrSize}px", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                        Slider(
                            value = viewModel.config.qrSize.toFloat(),
                            onValueChange = { newValue ->
                                viewModel.updateConfig { copy(qrSize = newValue.toInt().coerceIn(200, 1024)) }
                            },
                            valueRange = 200f..1024f,
                            steps = 5,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Margin slider
                        Text("Margin: ${viewModel.config.margin}px", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                        Slider(
                            value = viewModel.config.margin.toFloat(),
                            onValueChange = { newValue ->
                                viewModel.updateConfig { copy(margin = newValue.toInt().coerceIn(0, 50)) }
                            },
                            valueRange = 0f..50f,
                            steps = 5,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Generate Button
                Button(
                    onClick = { viewModel.generate() },
                    enabled = uiState !is UiState.Loading,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366f1),
                        disabledContainerColor = Color.Gray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (uiState is UiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generating...", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Generate QR Code",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun GeneratedQROutput(bitmap: android.graphics.Bitmap, uri: android.net.Uri, onBack: () -> Unit, onSave: (android.net.Uri) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your QR Code", fontWeight = FontWeight.SemiBold, fontSize = 17.sp) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White, titleContentColor = Color.Black)
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { padding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10b981), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("QR Ready!", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier.wrapContentSize().clip(RoundedCornerShape(8.dp)).background(Color.White).shadow(6.dp, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Generated QR Code",
                    modifier = Modifier.width(250.dp).height(250.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action buttons row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal(12.dp))) {
                MiniActionButton(icon = Icons.Default.Download, label = "PNG", tint = Color(0xFF6366f1), onClick = { /* Save PNG */ })
                MiniActionButton(icon = Icons.Default.Image, label = "JPG", tint = Color(0xFFec4899), onClick = { /* Save JPG */ })
                MiniActionButton(icon = Icons.Default.Share, label = "Share", tint = Color(0xFF14b8a6), onClick = { /* Share */ })
                MiniActionButton(icon = Icons.Default.Folder, label = "Save", tint = Color(0xFFfdcb6e), onClick = { onSave(uri) })
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBack,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366f1)),
                modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal(12.dp))
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate Another", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MiniActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.weight(1f).height(40.dp),
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        IconButton(onClick = onClick, modifier = Modifier.fillMaxSize().padding(vertical = 2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(label, fontWeight = FontWeight.Medium, fontSize = 11.sp, color = tint)
            }
        }
    }
}

@Composable
fun ExpandedMiniPicker(initialColor: Int, onColorSelected: (Int) -> Unit) {
    val currentColor = remember { mutableIntStateOf(initialColor) }
    val presetColors = getPresets().flatten().distinct()

    Column {
        Box(
            modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)).background(Color(currentColor.intValue))
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth()) {
            presetColors.take(8).forEach { c ->
                Box(
                    modifier = Modifier.size(20.dp).clip(RoundedCornerShape(3.dp)).background(c).clickable {
                        currentColor.intValue = c.value
                        onColorSelected(c.value)
                    }
                )
            }
        }
    }
}

private fun getPresets(): List<List<Color>> = listOf(
    listOf(Color(0xFF1a1a2e), Color(0xFF16213e)),
    listOf(Color(0xFFFF6B6B), Color(0xFFEE5A24)),
    listOf(Color(0xFF4ECDC4), Color(0xFF44BD97)),
    listOf(Color(0xFF6C5CE7), Color(0xFFA55EEA)),
    listOf(Color(0xFFFFCB6E), Color(0xFFE17055)),
    listOf(Color(0xFF00B894), Color(0xFF55EFB4)),
    listOf(Color(0xFFE84393), Color(0xFFFF79A8)),
    listOf(Color(0xFF0984E3), Color(0xFF74B9FF))
)
