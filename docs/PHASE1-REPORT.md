# Báo cáo bàn giao — Giai đoạn 1 (Nền tảng)

## Môi trường
- Repository ban đầu trống (git, chưa commit). Debian 13, 4 CPU, 13 GB RAM, 25 GB disk.
- Đã cài đặt: OpenJDK 21, Android SDK (platform-tools, platforms;android-35, build-tools;35.0.0), Gradle 8.10.2 (wrapper 8.10.2).

## Bàn giao
- Dự án Android build được: single-module `:app`, Kotlin 2.0.21, AGP 8.7.3, Compose BOM 2024.10.01, Material 3, minSdk 29 / targetSdk 35.
- Design System có thể tái sử dụng (`core/design`): color tokens sáng/tối theo đặc tả, typography, shape, Dimens, component chuẩn (AppCard, StatusBadge, AgentAvatar, Empty/Loading/Error, SettingsSection/Row/SwitchRow, SwarmLogo, TypeIcons).
- 4 màn hình chính + điều hướng bottom bar + Navigation Compose:
  - Home, Agents (+ chi tiết), Workspace (Canvas/Split, con trỏ đa Agent event-driven, timeline), Settings (+ Trung tâm kết nối AI).
- Giao diện sáng và tối, chuyển theme runtime theo cài đặt (Hệ thống/Sáng/Tối).

## Kết quả build & kiểm thử
- `assembleDebug`: BUILD SUCCESSFUL — APK tại `app/build/outputs/apk/debug/app-debug.apk`.
- `testDebugUnitTest`: **19/19 pass** (AgentRepository, TaskRepository, TimeFormatter, HomeViewModel, WorkspaceViewModel).
- `lintDebug`: BUILD SUCCESSFUL — 0 errors, warnings còn lại chủ yếu là "đã có phiên bản thư viện mới hơn".

## Ghi chú thiết kế & minh bạch
- Con trỏ Workspace chỉ render theo sự kiện từ `AgentEventBus`; không hiệu ứng ngẫu nhiên. Nút "Xem trước giao diện (mô phỏng UI)" trong Workspace phát kịch bản qua **cùng kênh event** và được dán nhãn rõ là mô phỏng, phục vụ kiểm tra UI trước Phase 4.
- API key nhà cung cấp AI chỉ lưu trong bộ nhớ phiên — không ghi xuống đĩa (Phase 1). Nút "Kiểm tra kết nối" thực hiện HTTP thật.
- Nút đính kèm tệp ở Home hiện hiển thị thông báo rõ ràng rằng tính năng đến ở Phase 7 — không phải nút giả im lặng.