# CHANGELOG.md — Dex ATB

## [0.1.0] — 2026-12-22 — Phase 0 → Phase 3 + pure-logic core (IMPLEMENTED, UNTESTED HERE)

### Foundation (Phase 0/1)
- Inspect repo: greenfield (chỉ có README). Thiết lập baseline sạch.
- Gradle/Fabric project structure (`build.gradle`, `settings.gradle`, `gradle.properties`,
  `gradle/wrapper/`, `src/main/resources/fabric.mod.json`).
- Mod init (`DexAtbClient`), constants & neon/silver palette (`DexAtb`).
- Persistent config: `ModConfig` + sub-configs + `ConfigManager` (JSON, atomic save, sanitize
  hard limits: budget 500k, threshold 1M, server gating).
- Keybindings: **Right Shift** (GUI), **H** (HUD toggle).
- Logging: `DexLogger` + in-memory `ActivityLog` ring buffer.
- Thread pools (`ThreadPools`) cho scan off render thread.

### GUI (Phase 2)
- Theme + easing + animation helpers.
- Widget set: Button, Toggle, Slider, ProgressBar, TextField, Label, DynamicLabel, LogView.
- `DexScreen` base (animated fade, sidebar nav, save-on-close) + `DexGui` manager.
- 7 screens: Dashboard, Build Scanner, Build Controller, Material & Purchase, HUD, General,
  Activity Log.

### HUD (Phase 3)
- `HudRenderer` trên `HudRenderCallback`: anchor/scale/transparency/compact-expanded, bật/tắt
  từng element, error/warning line.

### Pure-logic core (Phase 4.A, testable)
- Dependency-free `Nbt` codec (read/write, gzip).
- `LitematicaParser` (đọc `.litematic`, bit-unpack BlockStates; hỗ trợ `Regions`, minimum 2 bit,
  đúng cell order và signed size).
- `Schematic` model, `MissingMaterialCalculator`, `LayerPlanner`, `MaterialOptimizer`,
  `SafeSubstitution` (mặc định không substitution).

### Runtime modules (Phase 4.B/5/6, UNTESTED HERE)
- `scanner.BuildScanner` + `WorldScanner` + `InventoryScanner` + `AuctionScanner`.
- `controller.BuildController` + `PlacementPlanner` + `BlockStateVerifier` +
  `InventoryManager` + `ProgressTracker` + `Pathfinder` + `SneakPlacement` +
  `CheckpointManager`.
- `server.*`: `ServerAdapter` (gate), `CommandSender`, `OrderManager`, `PurchaseManager`
  (budget/threshold/confirm), `HomeManager` (checkpoint workflow), `AuctionPriceIndex`.

### Tests & docs
- JUnit: `LitematicaParserTest`, `ScannerLogicTest`, `ConfigAndMathTest`.
- `TESTING.md`, `REGRESSION_TESTS.md`, `KNOWN_ISSUES.md`, `README.md`, `LICENSE`, icon.
- Structural regression script `scripts/verify_structure.py`; resource `fabric.mod.json` đặt đúng
  trong `src/main/resources` để Gradle package.
- Server command paths đi qua `ServerAdapter`; order/purchase yêu cầu confirmation từng lần và chỉ
  gửi khi có verified template do người dùng cung cấp (mặc định rỗng, không suy đoán syntax).

## Known limitations
- Chưa compile/JAR/test trong sandbox (xem KNOWN_ISSUES.md).
- Build đã align với Fabric 1.21.11 official Mojang mappings; artifact resolution vẫn chưa chạy.
- In-game behaviors (placement, HUD, server adapters) cần verify thủ công.

## Phase 7 reliability update — 2026-12-22 (IMPLEMENTED, UNTESTED HERE)

- Thêm `util.ClientThreadDispatcher`: bounded queue, client-tick drain, timeout và shutdown.
- Đưa inventory/world/placement/sneak/command access qua dispatcher; scan pool chỉ làm file I/O
  và pure logic. Scheduler không giữ controller monitor khi chờ client thread.
- `BuildScanner` load schematic bất đồng bộ, bỏ load stale và chống scan chồng chéo.
- `BuildController` contain tick exceptions, giới hạn retry theo `maxRetries`, guard start khi
  đang chạy; `ThreadPools` giới hạn scan threads tối đa 4.
- Static regression checks bổ sung cho dispatcher registration, Minecraft dispatch coverage và
  verified order/buy-template gate. Sửa cú pháp switch invalid trong `DexGui`; `java-parser`
  parse 67/67 files. Kết quả static đã chạy; compile/JUnit/in-game vẫn UNTESTED HERE.

## Mojmap migration — 2026-12-22 (IMPLEMENTED, UNTESTED HERE)

- Chuyển build sang `net.fabricmc.fabric-loom-remap`, `officialMojangMappings()` và wrapper
  Gradle `9.9.4` từ Fabric example mod `1.21.11`; Loader `0.20.1`, Fabric API `0.141.7+1.21.11`.
- Migrate Minecraft/Fabric imports và API sang Mojmap: `Minecraft`, `GuiGraphics`, `Component`,
  `Identifier`, `BuiltInRegistries`, `KeyMapping`, `Level`, inventory/network/placement methods.
- Migrate HUD sang `GuiGraphics + DeltaTracker` và Screen input sang `KeyEvent`,
  `MouseButtonEvent`, `CharacterEvent`; thêm static regression chống Yarn/old signatures.
- Thêm official `gradlew`, `gradlew.bat` và wrapper JAR. Compile/JUnit/in-game vẫn chưa chạy.
