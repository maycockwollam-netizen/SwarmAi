package com.swarmai.app.feature.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.data.repository.ThemeMode
import com.swarmai.app.core.design.components.SettingsDivider
import com.swarmai.app.core.design.components.SettingsRow
import com.swarmai.app.core.design.components.SettingsSection
import com.swarmai.app.core.design.components.SwitchRow
import com.swarmai.app.core.design.theme.Dimens

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onOpenConnections: () -> Unit,
    onOpenAgents: () -> Unit,
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val providers by viewModel.providers.collectAsStateWithLifecycle()
    val autoAssign by viewModel.autoAssign.collectAsStateWithLifecycle()
    val cursorEffects by viewModel.cursorEffects.collectAsStateWithLifecycle()
    val preferSplit by viewModel.preferSplitView.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.PagePadding),
    ) {
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Cài đặt",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Tùy chỉnh SWARM AI theo cách của bạn.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(20.dp))

        val configuredCount = providers.count { it.isConfigured }

        SettingsSection("Giao diện") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Chế độ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                SingleChoiceSegmentedButtonRow {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeMode.entries.size),
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        SettingsSpacer()
        SettingsSection("Trí tuệ nhân tạo") {
            SettingsRow(
                icon = Icons.Outlined.Cloud,
                title = "Trung tâm kết nối AI",
                subtitle = "$configuredCount/${providers.size} nhà cung cấp đã cấu hình",
                onClick = onOpenConnections,
            )
        }

        SettingsSpacer()
        SettingsSection("Agent") {
            SwitchRow(
                icon = Icons.Outlined.SmartToy,
                title = "Tự động phân công Agent",
                subtitle = "Bộ điều phối tự quyết định Agent cần thiết cho từng nhiệm vụ.",
                checked = autoAssign,
                onCheckedChange = viewModel::setAutoAssign,
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.Tune,
                title = "Cấu hình Agent",
                subtitle = "Đội ngũ hiện có ${agents.size} agent",
                onClick = onOpenAgents,
            )
        }

        SettingsSpacer()
        SettingsSection("Workspace") {
            SwitchRow(
                icon = Icons.Outlined.Palette,
                title = "Hiệu ứng con trỏ Agent",
                subtitle = "Hiển thị con trỏ của từng Agent trên canvas.",
                checked = cursorEffects,
                onCheckedChange = viewModel::setCursorEffects,
            )
            SettingsDivider()
            SwitchRow(
                icon = Icons.Outlined.Tune,
                title = "Mở mặc định ở chế độ chia đôi",
                subtitle = "Bật để Workspace mở sẵn Split View.",
                checked = preferSplit,
                onCheckedChange = viewModel::setPreferSplitView,
            )
        }

        SettingsSpacer()
        SettingsSection("Quyền riêng tư & bảo mật") {
            SettingsRow(
                icon = Icons.Outlined.Security,
                title = "Hiển thị trên ứng dụng khác",
                subtitle = "Trợ lý nổi bên trên ứng dụng khác (Phase 2).",
                onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}"),
                        ),
                    )
                },
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.Lock,
                title = "Không lưu API key xuống đĩa",
                subtitle = "API key chỉ tồn tại trong bộ nhớ phiên làm việc.",
                tint = MaterialTheme.colorScheme.primary,
            )
            SettingsDivider()
            SettingsRow(
                icon = Icons.Outlined.Security,
                title = "Tương tác với ứng dụng khác",
                subtitle = "Chỉ dùng quyền do bạn cấp; bắt buộc xác nhận hành động nhạy cảm.",
                tint = MaterialTheme.colorScheme.primary,
            )
        }

        SettingsSpacer()
        SettingsSection("Giới thiệu") {
            SettingsRow(
                icon = Icons.Outlined.Info,
                title = "SWARM AI",
                subtitle = "Phiên bản 0.1.0 — Trợ lý AI đa tác tử",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SettingsSpacer() {
    Spacer(Modifier.height(20.dp))
}
