# REGRESSION_TESTS.md — Dex ATB

Lịch sử bug **vĩnh viễn**. Mỗi entry: Error ID, Date, Module, Mô tả, Root cause, Fix, Test case,
Test result. Không xoá entry cũ khi đã fix.

---

## ERR-001 — Litematica BlockStates bit-unpacking straddles long boundary

- **Date:** 2026-12-22
- **Affected module:** `scanner.LitematicaParser` (decodeRegion)
- **Error description:** Khi `bitsPerEntry` không chia hết cho 64, chỉ mục palette có thể nằm
  giữa hai phần tử `long` trong mảng `BlockStates`. Đọc sai sẽ sinh chỉ mục âm / ngoài palette
  → bỏ sót block hoặc `ArrayIndexOutOfBounds`.
- **Root cause:** Cần ghép 2 word (`low` bits từ word hiện tại + `high` bits từ word kế) khi
  `off + bits > 64`. Quên xử lý trường hợp straddle.
- **Fix applied:** Triển khai ghép 2 word với mask `(1L << (bits-low)) - 1`, plus guard
  `if (val < 0 || val >= palette.size()) continue;` để bỏ qua index không hợp lệ.
- **Test case:** `LitematicaParserTest.unpacksEntriesAcrossLongBoundary` — 22 block, palette
  size 5 (3 bits/entry), entry thứ 21 bắt đầu tại bit 63 và straddle giữa `long[0]`/`long[1]`.
  `LitematicaParserTest.parsesBlocksAndPositions` kiểm tra round-trip cơ bản.
- **Test result:** ⛔ CHƯA CHẠY — sandbox không có JDK/Gradle. Test case đã được thêm để chạy bằng `./gradlew test` trên máy có môi trường build; chưa có kết quả VERIFIED.

---

## ERR-002 — Missing imports and incorrectly packaged mod metadata

- **Date:** 2026-12-22
- **Affected modules:** `gui.screens.GeneralScreen`, `scanner.LitematicaParser`, Gradle resources
- **Error description:** `GeneralScreen` dùng `Button` nhưng thiếu import; `LitematicaParser` dùng
  nested `PlaceableBlock` nhưng thiếu import. Ngoài ra `fabric.mod.json` nằm ở project root nên
  Gradle không package metadata vào JAR.
- **Root cause:** Kiểm tra source thủ công chưa đủ; resource layout chưa đúng với Gradle convention.
- **Fix applied:** Thêm hai import và chuyển metadata vào `src/main/resources/fabric.mod.json`.
- **Test case:** `scripts/verify_structure.py` kiểm tra internal imports, entrypoint và resource;
  `./gradlew build` vẫn cần chạy để xác nhận compile/package.
- **Test result:** ✅ STATIC CHECKS PASSED (đã chạy thực tế); ⛔ Java compile/JUnit chưa chạy.

---

## ERR-003 — Command gate bypass and guessed purchase syntax

- **Date:** 2026-12-22
- **Affected modules:** `server.CommandSender`, `server.ServerAdapter`, `scanner.AuctionScanner`,
  `server.PurchaseManager`
- **Error description:** `CommandSender.send` public cho phép gọi bypass gate; purchase có lệnh
  `/ah buy ...` được dựng sẵn dù syntax chưa được xác nhận.
- **Root cause:** Gate chỉ ở adapter nhưng không enforced ở command sender; server behavior bị suy
  đoán thay vì yêu cầu cấu hình do người dùng xác nhận.
- **Fix applied:** `CommandSender.send` package-private; các caller dùng `ServerAdapter`; order và
  purchase yêu cầu confirmation mỗi lần và chỉ gửi khi có verified template (blank = disabled).
- **Test case:** Static gate check trong `scripts/verify_structure.py`; manual in-game purchase
  checklist trong `TESTING.md`.
- **Test result:** ✅ Static gate check đã chạy; ⛔ in-game purchase chưa chạy/VERIFIED.

---

## ERR-004 — Placeholder assertion in parser test

- **Date:** 2026-12-22
- **Affected module:** `LitematicaParserTest`
- **Error description:** Test `rejectsNonCompoundRoot` trước đây chỉ `assertTrue(true)`, không kiểm
  tra hành vi và có thể tạo cảm giác test đã cover lỗi.
- **Root cause:** Fixture test chưa được viết thật.
- **Fix applied:** Thay bằng `assertThrows(IOException.class, ...)` cho root tag không phải compound.
- **Test case:** `LitematicaParserTest.rejectsNonCompoundRoot`.
- **Test result:** ⛔ CHƯA CHẠY — cần JDK/Gradle; không ghi nhận là passed.

---

---

## ERR-005 — Minecraft API calls could run on scheduler threads

- **Date:** 2026-12-22
- **Affected modules:** `scanner.*`, `controller.*`, `server.CommandSender`, Phase 7 threading
- **Error description:** Code review found inventory/world/placement/command calls could execute
  directly on scanner/controller scheduler threads. Minecraft client state is not safe to mutate
  from those threads.
- **Root cause:** Runtime modules used background scheduling without a client-thread boundary.
- **Fix applied:** Added bounded `ClientThreadDispatcher`, registered at client initialization and
  drained by `END_CLIENT_TICK`; routed Minecraft interactions through it. Controller ticks do not
  hold its monitor while waiting for dispatch.
- **Test case:** Static dispatcher coverage check in `scripts/verify_structure.py`; manual in-game
  scanner/controller/pause/stop/shutdown checklist in `TESTING.md`.
- **Test result:** ✅ Static checks passed; ⛔ compile and in-game thread-safety verification not run.

---

## ERR-006 — Scheduled tasks could stall or die silently

- **Date:** 2026-12-22
- **Affected modules:** `BuildScanner`, `BuildController`, `ThreadPools`
- **Error description:** A scheduled task throwing an uncaught exception can suppress later runs;
  synchronous schematic file loading and overlapping scans could also block or duplicate work.
- **Root cause:** No tick exception boundary, asynchronous load generation, or scan-in-progress guard.
- **Fix applied:** Contain controller tick exceptions, bound retries, make schematic loading
  asynchronous with stale-load discard, skip overlapping scans, and cap scan threads at four.
- **Test case:** Static source checks plus manual in-game load/scan/controller checklist. JUnit
  coverage for these Minecraft runtime paths is not claimed.
- **Test result:** ⛔ CHƯA CHẠY compile/JUnit/in-game; code implemented only.

---

---

## ERR-007 — Null sub-config could crash sanitization

- **Date:** 2026-12-22
- **Affected module:** `config.ModConfig`
- **Error description:** A hand-edited/corrupt JSON containing `null` for a sub-config could cause
  null dereferences during sanitize/load.
- **Root cause:** Sanitize assumed every nested config object was non-null and some clamp paths did
  not report a correction.
- **Fix applied:** Restore default sub-configs, report clamp corrections, and bound retry/scan
  settings. Added `ConfigAndMathTest.sanitizeRestoresNullSubconfigsAndBoundsRetries`.
- **Test result:** ⛔ CHƯA CHẠY — JUnit needs JDK/Gradle; no passed claim.

---

---

## ERR-008 — Invalid switch label in DexGui

- **Date:** 2026-12-22
- **Affected module:** `gui.DexGui.openPage`
- **Error description:** `case PAGE_DASHBOARD, default -> ...` là cú pháp Java không hợp lệ.
- **Root cause:** Trộn case label với `default` trong một switch rule.
- **Fix applied:** Tách `case PAGE_DASHBOARD` và `default` thành hai nhánh riêng.
- **Test case:** `java-parser@3.0.1` parse toàn bộ 67 Java source/test files.
- **Test result:** ✅ Java syntax parse passed (67/67); ⛔ Java compile/type-check chưa chạy.

---

---

## ERR-009 — Litematica region key, bit width, cell order and negative sizes

- **Date:** 2026-12-22
- **Affected module:** `scanner.LitematicaParser`
- **Error description:** Parser dùng `Sub Regions`, cho phép 1 bit/entry, đọc cell order sai và
  đặt block theo `Position` thay vì minimum corner khi `Size` âm.
- **Root cause:** Format được triển khai từ giả định thay vì đối chiếu implementation Litematica.
- **Fix applied:** Đọc `Regions` (fallback legacy `Sub Regions`), dùng tối thiểu 2 bit, cell index
  `x + z*sx + y*sx*sz`, normalize signed size về minimum corner, và validate volume/palette/data.
- **Reference:** Litematica `LitematicaSchematic` / `LitematicaBlockStateContainer` trên nhánh
  `pre-rewrite/fabric/1.21.1-masa` của `maruohon/litematica`.
- **Test case:** `LitematicaParserTest.usesLitematicaCellOrderAndMinimumTwoBits`,
  `normalizesNegativeSizeToMinimumCorner`, cùng test straddle long hiện có.
- **Test result:** ⛔ CHƯA CHẠY JUnit — cần JDK/Gradle; Java syntax parse đã pass nhưng không phải
  kết quả parser runtime.

---

---

## ERR-010 — Yarn build/API incompatible with Minecraft 1.21.11

- **Date:** 2026-12-22
- **Affected modules:** Gradle build, GUI/HUD/input, scanner/controller/server Minecraft APIs
- **Error description:** Source ban đầu dùng Yarn names và old Screen/HUD signatures trong khi
  Fabric 1.21.11 dùng official Mojang mappings và event-based input/render APIs.
- **Root cause:** Version/mapping được giả định thay vì đối chiếu Fabric example mod và source
  Fabric API `1.21.11`.
- **Fix applied:** Chuyển sang official Mojang mappings/Loom remap, cập nhật versions và wrapper;
  migrate imports, HUD `GuiGraphics + DeltaTracker`, Screen `KeyEvent`/`MouseButtonEvent`/
  `CharacterEvent`, inventory/network/placement APIs.
- **Test case:** `scripts/verify_structure.py` reject Yarn packages/old input signatures;
  `java-parser` syntax check; manual in-game checklist in `TESTING.md`.
- **Test result:** ✅ Static checks and 67/67 Java syntax parse passed; ⛔ compile/type-check,
  JUnit, JAR and in-game verification remain unrun.

---

---

## ERR-011 — Air blocks included in layer planning

- **Date:** 2026-12-22
- **Affected modules:** `scanner.LayerPlanner`, `scanner.Schematic`
- **Error description:** `LayerPlanner.plan` và `layerCount` đếm `minecraft:air`, trong khi
  parser/material optimizer loại air; schematic có air ở lớp riêng sẽ tạo layer giả.
- **Root cause:** Hai class không dùng cùng rule lọc block.
- **Fix applied:** Bỏ qua `PlaceableBlock.isAir()` trong cả hai chỗ; thêm assertion `layerCount`
  vào `ScannerLogicTest.plansLayersBottomToTop`.
- **Test result:** ⛔ CHƯA CHẠY JUnit — cần JDK/Gradle; không ghi nhận là passed.

---

---

## ERR-012 — Checkpoint retry counter never advanced

- **Date:** 2026-12-22
- **Affected module:** `server.HomeManager`
- **Error description:** `sendWithRetry` nhận `attempt` nhưng không tăng và không kiểm tra kết quả
  gửi, nên logic bounded retry không hoạt động như mô tả.
- **Root cause:** Callback chỉ log và gọi `onDone`; kết quả `ServerAdapter.sendCommand` bị bỏ qua.
- **Fix applied:** Retry có giới hạn chỉ khi command chưa gửi được; command đã gửi không bị retry
  mù vì chưa parse phản hồi server. Thêm xử lý reject scheduler khi shutdown.
- **Test case:** Manual in-game checkpoint workflow trong `TESTING.md`; không có JUnit claim cho
  Minecraft command path.
- **Test result:** ⛔ CHƯA CHẠY in-game/compile; code implemented only.

---

> Ghi chú: Repo được phát triển trong sandbox không có JDK/Maven, nên chưa có regression động
> nào được phát hiện lúc build. Các entry sẽ được bổ sung khi Commander build & test in-game.
