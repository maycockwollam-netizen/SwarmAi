package com.swarmai.app.assistant

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Kiểm tra logic quyết định dựa trên trạng thái THỰC của hệ thống
 * (không dùng trạng thái quyền cache — đây là gốc của lỗi vòng lặp cấp quyền).
 */
class AssistantControllerLogicTest {

    @Test
    fun `chưa cấp quyền overlay thì mở cài đặt dù đang chạy hay không`() {
        assertEquals(AssistantAction.OpenOverlaySettings, decideAssistantAction(overlayGranted = false, isRunning = false))
        assertEquals(AssistantAction.OpenOverlaySettings, decideAssistantAction(overlayGranted = false, isRunning = true))
    }

    @Test
    fun `đã cấp quyền và đang chạy thì dừng`() {
        assertEquals(AssistantAction.Stop, decideAssistantAction(overlayGranted = true, isRunning = true))
    }

    @Test
    fun `đã cấp quyền và chưa chạy thì bật`() {
        assertEquals(AssistantAction.Start, decideAssistantAction(overlayGranted = true, isRunning = false))
    }

    @Test
    fun `không dùng trạng thái cũ — luôn phụ thuộc overlayGranted hiện tại`() {
        // Cho dù trước đó "isRunning" hay không, khi overlay thiếu → luôn xin quyền.
        assertEquals(AssistantAction.OpenOverlaySettings, decideAssistantAction(overlayGranted = false, isRunning = false))
    }

    @Test
    fun `notification chỉ xin khi API tu 33 va chua cap`() {
        assertTrue(shouldRequestNotificationPermission(apiLevel = 34, notifGranted = false))
        assertFalse(shouldRequestNotificationPermission(apiLevel = 34, notifGranted = true))
    }

    @Test
    fun `notification khong xin khi API duoi 33 du chua cap`() {
        assertFalse(shouldRequestNotificationPermission(apiLevel = 32, notifGranted = false))
    }
}