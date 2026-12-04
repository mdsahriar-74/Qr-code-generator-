package com.qrcode.studio.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qrcode.studio.BuildConfig
import com.qrcode.studio.model.QrFormData
import com.qrcode.studio.model.QrType
import com.qrcode.studio.repository.QrRepository
import com.qrcode.studio.ui.theme.BrandIndigo
import com.qrcode.studio.ui.theme.BrandIndigoDark
import com.qrcode.studio.ui.theme.BrandPink
import com.qrcode.studio.ui.theme.QrPalette
import com.qrcode.studio.ui.theme.QrPalettes
import com.qrcode.studio.viewmodel.QrConfig
import com.qrcode.studio.viewmodel.QrGeneratorViewModel
import com.qrcode.studio.viewmodel.UiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(viewModel: QrGeneratorViewModel) {
    val form by viewModel.form.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val config by viewModel.config.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val isGenerating = uiState is UiState.Loading
    val errorMessage = (uiState as? UiState.Error)?.message

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage)
            viewModel.dismissError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppHeader()

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .imePadding()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionLabel("Content type")
                        TypeSelector(
                            selected = selectedType,
                            onSelect = viewModel::setType
                        )
                    }
                }

                item {
                    FormCard(
                        type = selectedType,
                        form = form,
                        onFormChange = viewModel::updateForm
                    )
                }

                item {
                    CustomizeCard(
                        config = config,
                        onConfigChange = viewModel::updateConfig
                    )
                }

                item {
                    GenerateButton(
                        isGenerating = isGenerating,
                        onClick = viewModel::generate
                    )
                }

                item {
                    PrivacyNote()
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}

@Composable
private fun AppHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(BrandIndigoDark, BrandIndigo, BrandPink)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "QR Studio",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Scan-ready codes in seconds",
                    color = Color.White.copy(alpha = 0.76f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun TypeSelector(
    selected: QrType,
    onSelect: (QrType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QrType.entries.forEach { type ->
            val active = type == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .then(
                        if (active) {
                            Modifier.background(
                                Brush.linearGradient(
                                    listOf(BrandIndigoDark, BrandIndigo)
                                )
                            )
                        } else {
                            Modifier.background(MaterialTheme.colorScheme.surface)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (active) Color.Transparent else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .selectable(
                        selected = active,
                        role = Role.Tab,
                        onClick = { onSelect(type) }
                    )
                    .padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = type.icon(),
                    contentDescription = type.label,
                    tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = type.shortLabel,
                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FormCard(
    type: QrType,
    form: QrFormData,
    onFormChange: ((QrFormData) -> QrFormData) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = type.formTitle(),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when (type) {
                QrType.TEXT -> QrTextField(
                    value = form.text,
                    onValueChange = { value -> onFormChange { it.copy(text = value) } },
                    label = "Your content",
                    placeholder = "Enter text or a URL...",
                    icon = Icons.Default.TextFields,
                    singleLine = false,
                    minLines = 3,
                    keyboardType = KeyboardType.Uri
                )

                QrType.WIFI -> {
                    QrTextField(
                        value = form.wifiSsid,
                        onValueChange = { value -> onFormChange { it.copy(wifiSsid = value) } },
                        label = "Network name (SSID)",
                        placeholder = "My home network",
                        icon = Icons.Default.Wifi
                    )
                    QrTextField(
                        value = form.wifiPassword,
                        onValueChange = { value -> onFormChange { it.copy(wifiPassword = value) } },
                        label = "Password",
                        placeholder = "Network password",
                        icon = Icons.Default.Lock,
                        keyboardType = KeyboardType.Password,
                        visualTransformation = PasswordVisualTransformation(),
                        enabled = form.wifiEncryption != "NOPASS"
                    )
                    SecuritySelector(
                        selected = form.wifiEncryption,
                        onSelect = { value -> onFormChange { it.copy(wifiEncryption = value) } }
                    )
                }

                QrType.EMAIL -> {
                    QrTextField(
                        value = form.emailAddress,
                        onValueChange = { value -> onFormChange { it.copy(emailAddress = value) } },
                        label = "Email address",
                        placeholder = "hello@example.com",
                        icon = Icons.Default.AlternateEmail,
                        keyboardType = KeyboardType.Email
                    )
                    QrTextField(
                        value = form.emailSubject,
                        onValueChange = { value -> onFormChange { it.copy(emailSubject = value) } },
                        label = "Subject (optional)",
                        placeholder = "Subject line",
                        icon = Icons.Default.Mail
                    )
                    QrTextField(
                        value = form.emailBody,
                        onValueChange = { value -> onFormChange { it.copy(emailBody = value) } },
                        label = "Message (optional)",
                        placeholder = "Write your message...",
                        icon = Icons.Default.Email,
                        singleLine = false,
                        minLines = 3,
                        keyboardType = KeyboardType.Text
                    )
                }

                QrType.PHONE -> QrTextField(
                    value = form.phoneNumber,
                    onValueChange = { value -> onFormChange { it.copy(phoneNumber = value) } },
                    label = "Phone number",
                    placeholder = "+880 1XXX-XXXXXX",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )

                QrType.VCARD -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QrTextField(
                            value = form.vcardFirstName,
                            onValueChange = { value -> onFormChange { it.copy(vcardFirstName = value) } },
                            label = "First name",
                            placeholder = "John",
                            icon = Icons.Default.Person,
                            modifier = Modifier.weight(1f)
                        )
                        QrTextField(
                            value = form.vcardLastName,
                            onValueChange = { value -> onFormChange { it.copy(vcardLastName = value) } },
                            label = "Last name",
                            placeholder = "Doe",
                            icon = Icons.Default.Badge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    QrTextField(
                        value = form.vcardOrganization,
                        onValueChange = { value -> onFormChange { it.copy(vcardOrganization = value) } },
                        label = "Organization (optional)",
                        placeholder = "Company Inc.",
                        icon = Icons.Default.Business
                    )
                    QrTextField(
                        value = form.vcardPhone,
                        onValueChange = { value -> onFormChange { it.copy(vcardPhone = value) } },
                        label = "Phone (optional)",
                        placeholder = "+880 1XXX-XXXXXX",
                        icon = Icons.Default.Phone,
                        keyboardType = KeyboardType.Phone
                    )
                    QrTextField(
                        value = form.vcardEmail,
                        onValueChange = { value -> onFormChange { it.copy(vcardEmail = value) } },
                        label = "Email (optional)",
                        placeholder = "john@company.com",
                        icon = Icons.Default.AlternateEmail,
                        keyboardType = KeyboardType.Email
                    )
                    QrTextField(
                        value = form.vcardWebsite,
                        onValueChange = { value -> onFormChange { it.copy(vcardWebsite = value) } },
                        label = "Website (optional)",
                        placeholder = "https://example.com",
                        icon = Icons.Default.Language,
                        keyboardType = KeyboardType.Uri
                    )
                }
            }
        }
    }
}

@Composable
private fun QrTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = if (singleLine) 1 else 6,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun SecuritySelector(
    selected: String,
    onSelect: (String) -> Unit
) {
    val options = listOf(
        "WPA" to "WPA / WPA2",
        "WEP" to "WEP",
        "NOPASS" to "Open"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Security",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (value, label) ->
                val active = selected == value
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .border(
                            width = 1.dp,
                            color = if (active) Color.Transparent else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable { onSelect(value) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomizeCard(
    config: QrConfig,
    onConfigChange: (QrConfig.() -> QrConfig) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Style & size",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            QrPalettes.chunked(4).forEach { palettes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    palettes.forEach { palette ->
                        PaletteSwatch(
                            palette = palette,
                            selected = palette.foreground.toArgb() == config.fgColor &&
                                palette.background.toArgb() == config.bgColor,
                            onClick = {
                                onConfigChange {
                                    copy(
                                        fgColor = palette.foreground.toArgb(),
                                        bgColor = palette.background.toArgb()
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(4 - palettes.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            SliderSetting(
                label = "Size",
                valueText = "${config.qrSize} px",
                value = config.qrSize.toFloat(),
                valueRange = 256f..1024f,
                steps = 11,
                onValueChange = { raw ->
                    val snapped = ((raw / 64f).roundToInt() * 64)
                        .coerceIn(256, 1024)
                    onConfigChange { copy(qrSize = snapped) }
                }
            )

            SliderSetting(
                label = "Quiet zone",
                valueText = if (config.margin == 1) "1 module" else "${config.margin} modules",
                value = config.margin.toFloat(),
                valueRange = QrRepository.MIN_MODULES.toFloat()..QrRepository.MAX_MODULES.toFloat(),
                steps = QrRepository.MAX_MODULES - QrRepository.MIN_MODULES - 1,
                onValueChange = { raw ->
                    val modules = raw.roundToInt()
                        .coerceIn(QrRepository.MIN_MODULES, QrRepository.MAX_MODULES)
                    onConfigChange { copy(margin = modules) }
                }
            )
        }
    }
}

@Composable
private fun PaletteSwatch(
    palette: QrPalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(palette.foreground, palette.background)
                )
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "${palette.name} selected",
                tint = if (palette.foreground.luminance() > 0.5f) Color.Black else Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SliderSetting(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = valueText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps
        )
    }
}

@Composable
private fun GenerateButton(
    isGenerating: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = !isGenerating,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BrandIndigo,
            contentColor = Color.White,
            disabledContainerColor = BrandIndigo.copy(alpha = 0.55f),
            disabledContentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        if (isGenerating) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Generating...",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        } else {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Generate QR code",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PrivacyNote() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Everything is generated on your device.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun QrType.icon(): ImageVector = when (this) {
    QrType.TEXT -> Icons.Default.TextFields
    QrType.WIFI -> Icons.Default.Wifi
    QrType.EMAIL -> Icons.Default.Mail
    QrType.PHONE -> Icons.Default.Phone
    QrType.VCARD -> Icons.Default.Person
}

private fun QrType.formTitle(): String = when (this) {
    QrType.TEXT -> "Text or link"
    QrType.WIFI -> "Wi-Fi network"
    QrType.EMAIL -> "Email message"
    QrType.PHONE -> "Phone call"
    QrType.VCARD -> "Contact card"
}
