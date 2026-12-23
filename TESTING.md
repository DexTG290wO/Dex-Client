# TESTING.md — Dex ATB

## 0. Trạng thái test (honest status)

Repo này được phát triển trong sandbox **không có JDK** và không thể resolve Maven. Wrapper
Gradle đã được thêm từ Fabric example mod, nhưng **chưa compile / build JAR / chạy JUnit tại chỗ**.

- ✅ Source, Gradle config, wrapper, test source và docs đã được viết.
- ✅ Static structural checks đã chạy thành công.
- ✅ `java-parser@3.0.1` đã parse 67/67 Java source/test files (syntax only).
- ⛔ Chưa có Java compile/type-check, JUnit result, JAR hoặc in-game verification.
- ⚠️ Không feature nào được đánh dấu `VERIFIED` chỉ dựa trên static checks.

| Module | Loại test | Trạng thái |
|--------|-----------|------------|
| NBT codec + Litematica parser (Regions, bit packing, cell order, signed size) | Unit (`LitematicaParserTest`) | ✅ Có test source; ⛔ chưa chạy tại đây |
| Missing-material / LayerPlanner / Optimizer / Substitution | Unit (`ScannerLogicTest`) | ✅ Có test source; ⛔ chưa chạy tại đây |
| MathUtils + config sanitize (hard limits/null sub-configs) | Unit (`ConfigAndMathTest`) | ✅ Có test source; ⛔ chưa chạy tại đây |
| Resource JSON / entrypoint / imports / command gate / dispatcher / Mojmap structure | Static (`scripts/verify_structure.py`) | ✅ Đã chạy thành công; chỉ kiểm tra cấu trúc |
| Config load/save JSON | Cần FabricLoader | 🟡 Manual |
| GUI render/input event API, animation, navigation, widgets | In-game | 🟡 Manual (UNTESTED HERE) |
| HUD `GuiGraphics + DeltaTracker`, anchor/scale/transparency | In-game | 🟡 Manual (UNTESTED HERE) |
| Build Controller placement and client-thread dispatch | In-game | 🟡 Manual (UNTESTED HERE) |
| DonutSMP adapters (`/order`,`/ah`,`/home`) | In-game + gated | 🟡 Manual (UNTESTED HERE) |

## 1. Prerequisites (trên máy bạn)

- JDK 21 (`java -version` → 21.x)
- Network tới `maven.fabricmc.net`, `repo1.maven.org` và Gradle distribution
- Minecraft 1.21.11 + Fabric Loader + Fabric API
- Repo đã có `gradlew`, `gradlew.bat` và `gradle/wrapper/gradle-wrapper.jar`; không cần cài Gradle
  hệ thống. Có thể chạy `./gradlew --version` để kiểm tra wrapper.

## 2. Mapping và versions

Build dùng **official Mojang mappings**, đúng hướng Fabric example mod branch `1.21.11`:

- `minecraft_version = 1.21.11`
- `loader_version = 0.20.1`
- `fabric_api_version = 0.141.7+1.21.11`
- `loom_version = 1.20-SNAPSHOT`
- Gradle wrapper `9.9.4`
- `mappings loom.officialMojangMappings()` trong `build.gradle`

Các giá trị này được đối chiếu qua GitHub Fabric ngày 2026-12-22; artifact resolution vẫn chưa
được thử trong sandbox. Nếu build báo `Could not resolve ...`, kiểm tra lại version đã publish
trên Fabric Maven/example mod — **không quay lại Yarn hoặc các placeholder cũ**.

## 3. Static structural checks (sandbox-safe)

```bash
python3 scripts/verify_structure.py
```

Script kiểm tra resource JSON, client entrypoint, internal imports, command gate, dispatcher
coverage và các dấu hiệu Yarn/old input signatures. Kết quả **STATIC CHECKS PASSED** chỉ xác nhận
cấu trúc, không phải compile Java, JUnit hay in-game test.

## 4. Build & unit test

```bash
./gradlew build      # sinh build/libs/dex-atb-<ver>.jar
./gradlew test       # chạy JUnit (logic thuần: parser, scanner, config)
./gradlew runClient  # launch client để test tay
```

## 5. Manual in-game verification checklist

1. Launch Minecraft 1.21.11 với Fabric + Dex ATB + Fabric API.
2. Nhấn **Right Shift** → GUI mở với animation, theme neon purple/silver; thử click, scroll,
   gõ text và điều hướng sidebar bằng input event API mới.
3. General → bật/tắt animation, đổi scale/transparency → lưu, đóng/mở lại → settings giữ nguyên.
4. Build Scanner → Load một `.litematic` lớn → GUI không bị kẹt khi parse; inventory scan chạy
   nền và cập nhật Dashboard.
5. Build Controller → Start → (nếu có schematic + vật liệu) blocks được đặt lớp theo lớp. Thử
   Pause/Stop khi scanner/controller đang bận; không được deadlock hoặc gửi task sau shutdown.
6. Nhấn **H** → HUD hiện/tắt; đổi anchor/layout/element trong HUD page.
7. DonutSMP: để module OFF. Chỉ sau khi xác nhận rule server và bật `server.rulesConfirmed` +
   `server.enabled`, commands mới được gửi. Order/purchase còn cần `server.orderTemplate` /
   `server.buyTemplate` đã xác nhận và confirmation từng lần; template rỗng sẽ chặn.

Ghi kết quả vào `REGRESSION_TESTS.md` nếu phát hiện lỗi.

## 6. Quy trình regression (bắt buộc mỗi session)

1. Đọc `REGRESSION_TESTS.md`.
2. Chạy `python3 scripts/verify_structure.py` nếu có thay đổi cấu trúc.
3. Chạy `./gradlew test`.
4. Chạy `./gradlew build`.
5. Verify từng feature theo checklist.
6. Ghi bug mới (ERR-xxx) kèm root cause + test case.

> Không đánh dấu `VERIFIED` bất kỳ feature nào chưa thực sự chạy qua test/in-game.
