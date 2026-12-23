# KNOWN_ISSUES.md — Dex ATB

## BLOCKER-1 — Không thể build/run trong sandbox phát triển
- **Mô tả:** Sandbox không có JDK và chưa chạy được Gradle/Maven (wrapper đã có nhưng không có
  `java`). Do đó không compile, không build JAR, không chạy JUnit tại chỗ.
- **Tác động:** Toàn bộ `VERIFIED` về compile/in-game = **UNTESTED HERE**.
- **Giải pháp:** Build & verify trên máy Commander (có JDK 21 + network). Xem `TESTING.md`.
- **Trạng thái:** ⛔ Không thể fix trong sandbox này.

## ISSUE-2 — Artifact resolution chưa được thử
- Build đã được align với Fabric example mod `1.21.11`: official Mojang mappings, Loader `0.20.1`,
  Fabric API `0.141.7+1.21.11`, Loom `1.20-SNAPSHOT`, Gradle `9.9.4` (đối chiếu GitHub).
- **Rủi ro:** Sandbox không resolve Maven, nên chưa xác nhận artifact/type-check. Nếu build fail,
  kiểm tra lại version đã publish thay vì quay lại Yarn/placeholder cũ.
- **Trạng thái:** 🟡 Cấu hình đã cập nhật; cần build trên máy có JDK/network.

## ISSUE-3 — In-game placement path chưa verify
- `BuildController.attemptPlaceOnClientThread()` dùng `gameMode.useItemOn` theo hướng best-effort
  (target face của block bên dưới). Cần player đứng/về hướng đúng; chưa test live.
- **Rủi ro:** Có thể cần tinh chỉnh per-block (rotation, look direction, reach).
- **Trạng thái:** 🟡 UNTESTED HERE.

## ISSUE-4 — DonutSMP `/ah` & `/order` price parsing chưa implement
- Adapter chỉ gửi command (`/ah`, `/order`) khi có template đã xác nhận và lưu giá do người dùng
  báo cáo (`AuctionScanner.recordPrice`). **Không** đọc slot GUI/click auction (theo spec: không bịa
  slot ID). Giá rẻ nhất chỉ tối ưu được nếu có quan sát thực tế.
- Purchase chỉ gửi khi `server.buyTemplate` đã được người dùng xác nhận; template rỗng sẽ chặn
  purchase và không trừ ngân sách. Command được ghi nhận là "issued", không phải server đã xác
  nhận giao dịch.
- **Trạng thái:** 🟡 Command-only; cần screenshot/recording và buy template từ Commander để mở rộng.

## ISSUE-5 — Build origin chưa persist
- `WorldScanner` cần 1 origin (world pos ánh xạ schematic (0,0,0)). Hiện chưa có config origin;
  scan vật liệu dựa trên inventory (không phụ thuộc origin). Thêm `buildOrigin` vào config sau.
- **Trạng thái:** 🟡 Thiết kế; chưa có UI đặt origin.

## ISSUE-6 — Compliance / ToS
- Tự động hoá trên DonutSMP có thể vi phạm rule server. Module bị gate (`server.rulesConfirmed`
  + `server.enabled`), mọi purchase cần xác nhận. **Commander chịu trách nhiệm xác nhận rule.**
- **Trạng thái:** 🟡 Tuân thủ thiết kế; cần quyết định của Commander.

## ISSUE-7 — JUnit dependency chưa resolve được tại chỗ
- `build.gradle` khai báo `junit-bom` + `junit-jupiter`. Sẽ resolve khi build trên máy có network.
- **Trạng thái:** 🟡 Chờ build.

## ISSUE-8 — Client-thread dispatcher chưa được verify in-game
- Phase 7 đã thêm `ClientThreadDispatcher` và chuyển các Minecraft interaction sang client tick.
  Queue/timeout được thiết kế bounded, nhưng chưa có compile hoặc runtime test trong sandbox.
- **Cần verify:** scanner chạy nền, load schematic lớn, placement/pause/stop khi client tick đang
  bận, và shutdown không để task/kết nối treo.
- **Trạng thái:** 🟡 Code implemented; UNTESTED HERE.

## ISSUE-9 — Order/buy templates chưa được cung cấp
- Người dùng đã chọn sẽ cung cấp verified template, nhưng template thực tế chưa có trong
  cuộc hội thoại. `server.orderTemplate` và `server.buyTemplate` mặc định rỗng nên order/purchase
  đang bị chặn.
- **Cần từ Commander:** exact DonutSMP order/buy commands và placeholders. Order dùng
  `{item}`, `{qty}`; buy dùng `{item}`, `{qty}`, `{price}`. Cả hai template mặc định rỗng và
  bị chặn cho tới khi bạn cung cấp syntax đã xác nhận. Không tự suy đoán syntax.
- **Trạng thái:** ⛔ Chờ input; order/purchase disabled an toàn.
