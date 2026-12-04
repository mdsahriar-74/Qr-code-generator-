package com.qrcode.studio.ui.screens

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
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qrcode.studio.model.QrType
import com.qrcode.studio.repository.QrRepository
import com.qrcode.studio.viewmodel.QrGeneratorViewModel
import com.qrcode.studio.viewmodel.UiState

@Composable
fun HomeScreen(
    onGenerateComplete: (android.net.Uri) -> Unit,
    viewModel: QrGeneratorViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val config by viewModel.config.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) }
    val types = listOf(QrType.TEXT, QrType.WIFI, QrType.EMAIL, QrType.PHONE, QrType.VCARD)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        Column {
            // Header
            Surface(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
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
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "QR Studio",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                "Professional QR Generator",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Chip(
                            onClick = {},
                            colors = ChipDefaults.chipColors(
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White,
                            ),
                            border = null,
                            modifier = Modifier.height(24.dp)
                        ) {
                            Text("v1.0", fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Content
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal(16.dp)),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Type Selector Pills
                Text(
                    "Content Type",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    types.forEachIndexed { index, type ->
                        val isSelected = activeTab == index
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
                                    activeTab = index
                                    viewModel.setType(type)
                                }
                                .padding(horizontal(6.dp), vertical(8.dp))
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
                                    modifier = Modifier.size(13.dp),
                                    tint = if (isSelected) Color.White else Color(0xFF6b7280)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = type.label,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else Color(0xFF6b7280)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Form Fields based on active tab
                when (activeTab) {
                    0 -> {
                        // Text / URL
                        OutlinedTextField(
                            value = viewModel.textInput,
                            onValueChange = { viewModel.textInput = it },
                            placeholder = { Text("Enter text or URL...", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Text, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Your Content", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            singleLine = false,
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp)
                        )
                    }
                    1 -> {
                        // WiFi
                        OutlinedTextField(
                            value = viewModel.wifiSsid,
                            onValueChange = { viewModel.wifiSsid = it },
                            placeholder = { Text("Network name (SSID)", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Network Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.wifiPassword,
                            onValueChange = { viewModel.wifiPassword = it },
                            placeholder = { Text("WiFi password", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        ExposedDropdownMenuBox(
                            expanded = false,
                            onExpandedChange = {}
                        ) {
                            TextField(
                                value = viewModel.wifiEncryption,
                                onValueChange = {},
                                readOnly = true,
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Encryption", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                    }
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    2 -> {
                        // Email
                        OutlinedTextField(
                            value = viewModel.emailAddr,
                            onValueChange = { viewModel.emailAddr = it },
                            placeholder = { Text("hello@example.com", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AtSign, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Email Address", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.emailSubject,
                            onValueChange = { viewModel.emailSubject = it },
                            placeholder = { Text("Subject", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Subject", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.emailBody,
                            onValueChange = { viewModel.emailBody = it },
                            placeholder = { Text("Write your message...", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Message, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Message", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            singleLine = false,
                            maxLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)
                        )
                    }
                    3 -> {
                        // Phone
                        OutlinedTextField(
                            value = viewModel.phoneNumber,
                            onValueChange = { viewModel.phoneNumber = it },
                            placeholder = { Text("+880 1XXX-XXXXXX", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Smartphone, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Phone Number", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    4 -> {
                        // vCard
                        OutlinedTextField(
                            value = viewModel.vcardFirst,
                            onValueChange = { viewModel.vcardFirst = it },
                            placeholder = { Text("John", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("First Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.vcardLast,
                            onValueChange = { viewModel.vcardLast = it },
                            placeholder = { Text("Doe", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Last Name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.vcardOrg,
                            onValueChange = { viewModel.vcardOrg = it },
                            placeholder = { Text("Company Inc.", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Organization", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.vcardPhone,
                            onValueChange = { viewModel.vcardPhone = it },
                            placeholder = { Text("+880 1XXX-XXXXXX", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Phone", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.vcardEmail,
                            onValueChange = { viewModel.vcardEmail = it },
                            placeholder = { Text("john@company.com", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Email", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = viewModel.vcardWebsite,
                            onValueChange = { viewModel.vcardWebsite = it },
                            placeholder = { Text("https://example.com", fontSize = 13.sp, color = Color.Gray.copy(alpha = 0.6f)) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Globe, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color(0xFF6366f1))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Website", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF6366f1),
                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Customization Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Customize",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Color presets row
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(8) { index ->
                                val colors = getPresets()[index]
                                val gradient = Brush.linearGradient(colors)
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(gradient)
                                        .border(
                                            2.dp,
                                            Color.White,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            viewModel.updateConfig { copy(fgColor = colors[0], bgColor = colors[1]) }
                                        }
                                        .padding(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(if (index % 2 == 0) Color.Black.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.3f))
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Foreground color picker
                        Text("Foreground", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = Color(viewModel.config.fgColor)
                            ) {}
                            Spacer(modifier = Modifier.width(12.dp))
                            ExpandedColorPicker(
                                initialColor = viewModel.config.fgColor,
                                onColorSelected = { color ->
                                    viewModel.updateConfig { copy(fgColor = color) }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Background color picker
                        Text("Background", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = Color(viewModel.config.bgColor)
                            ) {}
                            Spacer(modifier = Modifier.width(12.dp))
                            ExpandedColorPicker(
                                initialColor = viewModel.config.bgColor,
                                onColorSelected = { color ->
                                    viewModel.updateConfig { copy(bgColor = color) }
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Size slider
                        Text("Size: ${viewModel.config.qrSize}px", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                        Slider(
                            value = viewModel.config.qrSize.toFloat(),
                            onValueChange = { newValue ->
                                viewModel.updateConfig { copy(qrSize = newValue.toInt().coerceIn(200, 1024)) }
                            },
                            valueRange = 200f..1024f,
                            steps = 5,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Margin slider
                        Text("Margin: ${viewModel.config.margin}px", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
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

                Spacer(modifier = Modifier.height(20.dp))

                // Generate Button
                Button(
                    onClick = { viewModel.generate() },
                    enabled = uiState !is UiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6366f1),
                        disabledContainerColor = Color.Gray.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (uiState is UiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Generating...", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Generate QR Code",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // Error/Success overlays
        when (val state = uiState) {
            is UiState.Error -> {
                Snackbar(
                    snackbarHostState = rememberSnack barHostState,
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Text("Error: ${state.message}")
                }
            }
            is UiState.Success -> {
                // Navigate to output screen
                // We'll handle this differently - show inline
            }
            else -> {}
        }
    }
}

// Simple gradient presets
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

@Composable
fun ExpandedColorPicker(initialColor: Int, onColorSelected: (Int) -> Unit) {
    val currentColor = remember { mutableIntStateOf(initialColor) }
    val colors = remember { getPresets().map { listOf(it[0], it[1]) }.flatten().distinct() }

    Column {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(currentColor.intValue))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            colors.take(8).forEach { c ->
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(c)
                        .clickable {
                            currentColor.intValue = c.value
                            onColorSelected(c.value)
                        }
                )
            }
        }
    }
}
