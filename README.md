# SWARM AI

> Trợ lý AI di động phối hợp nhiều AI Agent. **Đơn giản khi sử dụng. Mạnh mẽ bên trong. Trực quan khi cần thiết.**

SWARM AI là ứng dụng Android cho phép:
- Trò chuyện với các mô hình AI và kết nối nhiều nhà cung cấp.
- Tạo, quản lý nhiệm vụ và điều phối nhiều AI Agent cùng làm việc.
- Quan sát các Agent phối hợp trực quan qua **con trỏ chuột có màu riêng** — cập nhật theo sự kiện **thực** từ Agent Runtime, không phải hoạt ảnh ngẫu nhiên.
- Làm việc với tài liệu, thuyết trình, mã nguồn, nghiên cứu và hình ảnh (Phase 7 — Artifact Engine).

## 🎨 Bộ nhận diện

Tối giản hiện đại — sang trọng — chuyên nghiệp (tham khảo Linear, Notion, Raycast).

| | Tối | Sáng |
|---|---|---|
| Nền chính | `#111318` | `#F7F7F9` |
| Bề mặt | `#1A1D24` | `#FFFFFF` |
| Bề mặt phụ | `#222630` | `#F0F0F4` |
| Chữ chính | `#F5F5F7` | `#191A20` |
| Chữ phụ | `#969BA8` | `#777985` |
| Nhấn | `#A78BFA` | `#8060CF` |
| Viền nhẹ | `#303440` | `#E3E3EA` |

Màu con trỏ theo vai trò Agent: Planner (tím), Researcher (xanh dương), Designer (cam), Builder (xanh lá), Reviewer (hồng).

## 🛠 Công nghệ

- **Kotlin + Jetpack Compose + Material 3** (tùy chỉnh theo bộ nhận diện SWARM AI).
- Kiến trúc **MVVM**, **Coroutines + Flow**, **Navigation Compose**.
- `minSdk 29 / targetSdk 35`, Android 10 trở lên.

## 📁 Cấu trúc dự án

```
swarm-ai/
├── app/src/main/java/com/swarmai/app/
│   ├── core/
│   │   ├── design/          # Design System: theme (sáng/tối), components tái sử dụng
│   │   ├── common/          # Model + util (typography, time, container)
│   │   └── data/            # Repository, event bus, connection tester
│   ├── feature/
│   │   ├── home/            # Trang chủ: prompt, thao tác nhanh, nhiệm vụ gần đây
│   │   ├── agents/          # Quản lý đội ngũ Agent + chi tiết/cấu hình
│   │   ├── workspace/       # Canvas & Split View, con trỏ đa Agent, timeline
│   │   └── settings/        # Cài đặt + Trung tâm kết nối AI
│   └── navigation/          # SwarmApp: NavHost + bottom bar
├── docset/                  # (chỗ dự phòng cho tài liệu đặc tả/giai đoạn)
├── docs/                    # Tài liệu
└── app/build/outputs/apk/debug/app-debug.apk
```

Vì dự án ở Phase 1, các thành phần được tách bằng package (core/design, core/data, feature/*) nhưng dùng một module `:app` — giữ build ổn định, nhanh. Khi lớn lên có thể tách thành module Gradle riêng mà không đổi cấu trúc package.

## 🧭 Các màn hình

1. **Home** — logo, trạng thái kết nối, lời chào, khung nhập yêu cầu (gửi / đính kèm), thao tác nhanh, nhiệm vụ gần đây, empty state.
2. **Agents** — danh sách 5 Agent (Planner, Researcher, Designer, Builder, Reviewer) với vai trò, mô hình, trạng thái, bật/tắt; màn chi tiết chọn mô hình AI.
3. **Workspace** — tính năng đặc trưng: Canvas View / Split View, con trỏ Agent màu riêng, dòng thời gian hoạt động. **Con trỏ chỉ xuất hiện theo sự kiện thực**; có "Xem trước giao diện (mô phỏng)" được dán nhãn rõ ràng.
4. **Settings** — theme sáng/tối/hệ thống, Trung tâm kết nối AI, cấu hình Agent, tùy chỉnh Workspace, quyền, quyền riêng tư, giới thiệu.

## 🔐 Bảo mật (giá trị đã giữ ở Phase 1)

- **API key chỉ giữ trong bộ nhớ phiên**, không ghi xuống đĩa (Android Keystore + encrypted storage ở Phase 3).
- Nút **Kiểm tra kết nối** gọi mạng thật (HTTP) và báo cáo trung thực.
- Không giả định tài khoản Google đăng nhập tự động cấp quyền dùng Gemini API.

## 🧪 Build & kiểm thử

```bash
# Yêu cầu: JDK 17+, Android SDK (sdk.dir trong local.properties)
./gradlew :app:assembleDebug          # Build APK
./gradlew :app:testDebugUnitTest      # Chạy unit test
./gradlew :app:lintDebug              # Lint
```

Kết quả hiện tại:
- `assembleDebug` ✅ — APK tại `app/build/outputs/apk/debug/app-debug.apk`
- `testDebugUnitTest` ✅ — **19/19** test pass
- `lintDebug` ✅ — 0 errors

## 🗺 Lộ trình

| Phase | Nội dung | Trạng thái |
|---|---|---|
| 1 | Nền tảng: cấu trúc, Design System, Home, Agents, Workspace, Settings, sáng/tối, navigation | ✅ Hoàn thành |
| 2 | Floating Assistant (overlay + foreground service) | ⏳ |
| 3 | AI Connection Center (Gemini, OpenAI-compatible, Custom; bảo mật) | ⏳ |
| 4 | Agent Runtime (task, orchestrator, trạng thái, event streaming) | ⏳ |
| 5 | Swarm Visual Engine (kết nối con trỏ với event thật từ backend) | ⏳ |
| 6 | Tích hợp Android (MediaProjection, Accessibility, xác nhận hành động) | ⏳ |
| 7 | Artifact Engine (PowerPoint, Word, Excel, hình ảnh, mã nguồn; xem trước, xuất) | ⏳ |

## Nguyên tắc sản phẩm

**Không dữ liệu giả:** hệ thống con trỏ Workspace hoạt động hoàn toàn theo sự kiện từ `AgentEventBus`. Khi chưa có nhiệm vụ, workspace trống; khi nhiệm vụ hoàn thành, con trỏ bị loại bỏ. Bản "mô phỏng giao diện" trong Workspace được dán nhãn rõ ràng để kiểm tra UI trước khi Agent Runtime (Phase 4) xuất hiện.