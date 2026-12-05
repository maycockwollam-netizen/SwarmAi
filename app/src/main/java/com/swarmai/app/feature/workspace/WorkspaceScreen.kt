package com.swarmai.app.feature.workspace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.design.theme.Dimens
import com.swarmai.app.feature.workspace.components.ActivityTimeline
import com.swarmai.app.feature.workspace.components.AgentCanvas
import com.swarmai.app.feature.workspace.components.AgentStatusStrip
import com.swarmai.app.feature.workspace.components.EmptyWorkspace
import com.swarmai.app.feature.workspace.components.TaskSummary

@Composable
fun WorkspaceScreen(
    viewModel: WorkspaceViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Chọn chế độ Preview sẽ tự khởi động bản mô phỏng UI.
    LaunchedEffect(state.mode) {
        if (state.mode == WorkspaceMode.Preview && !state.previewRunning && state.activeTask == null) {
            viewModel.startPreview()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Dimens.PagePadding),
    ) {
        Spacer(Modifier.height(16.dp))
        WorkspaceTopBar(
            mode = state.mode,
            onModeChange = viewModel::selectMode,
        )
        Spacer(Modifier.height(14.dp))

        val showCanvas = state.activeTask != null || state.previewRunning || state.mode == WorkspaceMode.Preview

        if (!showCanvas) {
            EmptyWorkspace(
                onStartPreview = viewModel::startPreview,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Chọn Preview trên thanh điều hướng để xem trước giao diện.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        } else {
            state.activeTask?.let { task ->
                TaskSummary(
                    task = task,
                    previewRunning = state.previewRunning,
                    onStopPreview = viewModel::stopPreview,
                    onCancel = viewModel::cancelActiveTask,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
            }

            when (state.mode) {
                WorkspaceMode.Canvas -> {
                    AgentCanvas(
                        cursors = state.cursors,
                        agents = state.agents,
                        cursorEffectsEnabled = state.cursorEffectsEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = canvasHint(state),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                }

                WorkspaceMode.Split,
                WorkspaceMode.Preview,
                -> {
                    AgentCanvas(
                        cursors = state.cursors,
                        agents = state.agents,
                        cursorEffectsEnabled = state.cursorEffectsEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.62f),
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(Modifier.weight(0.38f)) {
                        AgentStatusStrip(
                            agents = state.agents,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        ActivityTimeline(
                            entries = state.timeline,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

private fun canvasHint(state: WorkspaceUiState): String = when {
    state.previewRunning -> "Bản mô phỏng giao diện — con trỏ từ sự kiện mô phỏng, có dán nhãn rõ."
    state.cursors.isNotEmpty() -> "${state.cursors.size} Agent đang hoạt động trên canvas."
    state.activeTask != null ->
        "Nhiệm vụ đang chờ phân công. Khi Agent làm việc, con trỏ của họ sẽ xuất hiện tại đây."
    else -> "Workspace đang trống."
}

@Composable
private fun WorkspaceTopBar(
    mode: WorkspaceMode,
    onModeChange: (WorkspaceMode) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Workspace",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        SingleChoiceSegmentedButtonRow {
            WorkspaceMode.entries.forEachIndexed { index, m ->
                SegmentedButton(
                    selected = mode == m,
                    onClick = { onModeChange(m) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = WorkspaceMode.entries.size,
                    ),
                ) {
                    Text(m.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
