# Dex ATB

**Dex ATB** — client-side Minecraft mod (Fabric, Java 21, Minecraft 1.21.11, official Mojang mappings).

Build-automation toolkit: Litematica schematic scanner, layer-by-layer build controller,
configurable real-time HUD, neon-purple/silver animated GUI, and gated DonutSMP command adapters.

> ⚠️ **Trạng thái build**
> Sandbox này không có JDK và chưa chạy được Gradle/Maven. Wrapper đã có, nhưng source vẫn
> **chưa được compile / build JAR / chạy JUnit tại chỗ**. Bạn phải build & verify trên máy có
> JDK 21 và network. Xem `TESTING.md`.

## Tính năng chính

- **Build Scanner** (Phase 4.A): đọc `.litematic` độc lập (không phụ thuộc mod Litematica).
  Load bất đồng bộ trên scan pool; tính vật liệu thiếu, tối ưu vật liệu, substitution an toàn
  (mặc định không substitution).
- **Build Controller** (Phase 4.B): xây từng lớp Y từ dưới lên, verify placement, sneak placement,
  pathfinding, checkpoint/recovery và retry giới hạn.
- **HUD** (Phase 3): tuỳ chỉnh vị trí/scale/transparency/compact-expanded, bật/tắt từng element,
  toggle bằng `H`.
- **GUI** (Phase 2): dashboard + 6 trang cài đặt, theme neon purple/silver, animation mở/đóng.
- **DonutSMP adapter** (Phase 6): `/order`, `/ah`, `/sethome|/delhome|/home ab_checkpoint`.
  **Mặc định TẮT**; chỉ bật sau khi xác nhận rule server. Order/purchase cần template đã xác nhận
  và confirmation từng lần; template rỗng sẽ chặn. Không có anti-cheat bypass / packet spoof /
  exploit.
- **Phase 7 reliability:** bounded client-thread dispatcher cho mọi Minecraft interaction,
  asynchronous schematic loading, bounded scan/controller work và shutdown handling.

## Điều khiển

| Phím | Tác vụ |
|------|--------|
| **Right Shift** | Mở / đóng GUI Dex ATB |
| **H** | Toggle HUD |

## Build nhanh

```bash
# Versions/mapping xem TESTING.md; build dùng official Mojang mappings.
./gradlew build
./gradlew test
# JAR: build/libs/dex-atb-<version>.jar
```

Repo đã có `gradlew`, `gradlew.bat` và wrapper JAR (Gradle `9.9.4`). Copy JAR vào
`.minecraft/mods` cùng Fabric Loader + Fabric API phù hợp 1.21.11.

## Cấu trúc

```
src/main/java/dev/dex/atb/
  config/      # persistent settings (JSON)
  gui/         # theme, animation, widgets, screens, DexGui
  hud/         # HUD renderer (GuiGraphics + DeltaTracker)
  keybinding/  # Right Shift / H toggle (KeyMapping)
  logging/     # structured logger + in-memory activity log
  nbt/         # dependency-free NBT codec
  scanner/     # Litematica parser + scanner + missing-material + planner
  controller/  # build controller + planner/verifier/inventory/pathfinder/checkpoint
  server/      # gated DonutSMP command adapters
  state/       # shared BuildState (HUD + dashboard)
  util/        # math + bounded thread pools + client-thread dispatcher
src/test/      # JUnit tests cho logic thuần
```

## Tuân thủ (compliance)

Module DonutSMP automation bị **gate** sau `server.enabled && server.rulesConfirmed`.
Không có code path nào bỏ qua cờ này. Tự động hoá trên server công cộng có thể vi phạm rule
của server đó — bạn chịu trách nhiệm xác nhận trước khi bật. Xem `KNOWN_ISSUES.md`.

## Tài liệu

- `TESTING.md` — chiến lược test + hướng dẫn build/verify (Mojmap + wrapper).
- `scripts/verify_structure.py` — kiểm tra cấu trúc tĩnh, không thay thế compile/JUnit.
- `REGRESSION_TESTS.md` — lịch sử bug và regression cases (vĩnh viễn).
- `CHANGELOG.md` — log triển khai.
- `KNOWN_ISSUES.md` — các vấn đề chưa giải quyết / chưa test được in-game.

---
License: MIT
