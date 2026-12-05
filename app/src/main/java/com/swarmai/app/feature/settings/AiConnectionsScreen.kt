@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.swarmai.app.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.common.model.AiProvider
import com.swarmai.app.core.data.ConnectionTestResult
import com.swarmai.app.core.data.ConnectionTester
import com.swarmai.app.core.design.components.AppCard
import com.swarmai.app.core.design.theme.Dimens
import com.swarmai.app.core.design.theme.ErrorColor
import com.swarmai.app.core.design.theme.SuccessColor
import kotlinx.coroutines.launch

@Composable
fun AiConnectionsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val providers by viewModel.providers.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Dimens.PagePadding, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Quay lại",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Trung tâm kết nối AI",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        item {
            Text(
                text = "Kết nối các nhà cung cấp AI. API key chỉ được giữ trong bộ nhớ " +
                    "phiên làm việc — không ghi xuống đĩa ở phiên bản này.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(providers, key = { provider -> provider.id }) { provider ->
            ProviderEditor(
                provider = provider,
                onSave = { baseUrl, model, key ->
                    viewModel.saveProviderConfig(provider.id, baseUrl, model, key)
                },
            )
        }

        item {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Không giả định tài khoản Google đăng nhập trên máy tự động " +
                        "được dùng cho Gemini API. OAuth chỉ triển khai khi nhà cung cấp " +
                        "hỗ trợ luồng chính thức.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProviderEditor(
    provider: AiProvider,
    onSave: (String, String, String) -> Unit,
) {
    var expanded by remember(provider.id) { mutableStateOf(false) }
    var baseUrl by remember(provider.id) { mutableStateOf(provider.effectiveBaseUrl) }
    var apiKey by remember(provider.id) { mutableStateOf(provider.apiKey.orEmpty()) }
    var selectedModel by remember(provider.id) {
        mutableStateOf(provider.selectedModel ?: provider.availableModels.firstOrNull().orEmpty())
    }
    var showKey by remember(provider.id) { mutableStateOf(false) }
    var testing by remember(provider.id) { mutableStateOf(false) }
    var testResult by remember(provider.id) { mutableStateOf<ConnectionTestResult?>(null) }
    var saved by remember(provider.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AppCard(
        shape = 14.dp,
        contentPadding = PaddingValues(16.dp),
        onClick = { expanded = !expanded; saved = false },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Cloud,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = provider.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = provider.kind.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ProviderConnectionLabel(configured = provider.isConfigured)
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (expanded) {
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FieldLabel("Base URL")
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it; saved = false },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(provider.defaultBaseUrl.ifEmpty { "https://…" }) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = swarmFieldColors(),
                )

                FieldLabel("API Key")
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it; saved = false },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Nhập API key của bạn") },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showKey) "Ẩn key" else "Hiện key",
                            )
                        }
                    },
                    colors = swarmFieldColors(),
                )

                FieldLabel("Mô hình AI")
                ModelDropdown(
                    options = provider.availableModels,
                    selected = selectedModel,
                    onSelect = { selectedModel = it; saved = false },
                )

                testResult?.let { result ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = result.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (result.ok) SuccessColor else ErrorColor,
                        )
                    }
                }

                if (saved) {
                    Text(
                        text = "Đã lưu cấu hình.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessColor,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                testing = true
                                testResult = ConnectionTester.test(baseUrl)
                                testing = false
                            }
                        },
                        enabled = !testing,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Outlined.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (testing) "Đang kiểm tra…" else "Kiểm tra kết nối")
                    }
                    Button(
                        onClick = {
                            onSave(baseUrl.trim(), selectedModel, apiKey.trim())
                            saved = true
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lưu")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderConnectionLabel(configured: Boolean) {
    val color = if (configured) SuccessColor else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = if (configured) "Đã cấu hình" else "Chưa cấu hình",
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier.padding(horizontal = 2.dp),
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ModelDropdown(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            shape = RoundedCornerShape(12.dp),
            colors = swarmFieldColors(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun swarmFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
    )