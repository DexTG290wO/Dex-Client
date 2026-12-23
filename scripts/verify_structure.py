#!/usr/bin/env python3
"""Small, dependency-free structural regression checks for Dex ATB.

This is NOT a Java compiler, JUnit runner, or in-game test. It catches repository
layout/import mistakes that can be checked without a JDK or network access.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "src/main/java"
TEST = ROOT / "src/test/java"
RESOURCES = ROOT / "src/main/resources"
errors: list[str] = []


def check(condition: bool, message: str) -> None:
    if not condition:
        errors.append(message)


# The official wrapper must be present for a machine with JDK 21.
for wrapper_file in ("gradlew", "gradlew.bat", "gradle/wrapper/gradle-wrapper.jar",
                     "gradle/wrapper/gradle-wrapper.properties"):
    check((ROOT / wrapper_file).is_file(), f"missing Gradle wrapper file: {wrapper_file}")

# Resource JSON and mod entrypoint must be in the resources/source tree Gradle packages.
mod_path = RESOURCES / "fabric.mod.json"
check(mod_path.is_file(), "missing src/main/resources/fabric.mod.json")
if mod_path.is_file():
    with mod_path.open(encoding="utf-8") as handle:
        mod = json.load(handle)
    for entrypoint in mod.get("entrypoints", {}).get("client", []):
        source = MAIN / (entrypoint.replace(".", "/") + ".java")
        check(source.is_file(), f"missing client entrypoint source: {entrypoint}")
    icon = RESOURCES / mod.get("icon", "")
    check(icon.is_file(), f"missing mod icon: {icon}")

lang_path = RESOURCES / "assets/dex_atb/lang/en_us.json"
check(lang_path.is_file(), "missing en_us.json")
if lang_path.is_file():
    with lang_path.open(encoding="utf-8") as handle:
        json.load(handle)

# Map top-level internal types, then allow nested-class imports by checking the
# longest existing outer type prefix.
source_files = list(MAIN.rglob("*.java"))
types: dict[str, Path] = {}
for path in source_files:
    text = path.read_text(encoding="utf-8")
    match = re.search(
        r"public\s+(?:final\s+|abstract\s+)?(?:class|record|interface|enum)\s+(\w+)",
        text,
    )
    if match:
        relative = path.relative_to(MAIN).with_suffix("")
        types[str(relative).replace("/", ".")] = path

for path in source_files:
    text = path.read_text(encoding="utf-8")
    for imported in re.findall(
        r"^\s*import\s+(?:static\s+)?(dev\.dex\.atb\.[\w.]+)\s*;", text, re.M
    ):
        parts = imported.split(".")
        found = any(".".join(parts[:n]) in types for n in range(len(parts), 3, -1))
        check(found, f"unresolved internal import in {path.relative_to(ROOT)}: {imported}")

# CommandSender is package-private so callers outside server/ must use ServerAdapter.
for path in source_files:
    if "server" in path.relative_to(MAIN).parts:
        continue
    text = path.read_text(encoding="utf-8")
    check(
        not re.search(r"\bCommandSender\s*\.\s*send\s*\(", text),
        f"direct CommandSender call outside server package: {path.relative_to(ROOT)}",
    )

# Phase 7: background scanner/controller/server code must use the client-thread dispatcher
# for Minecraft access, and the entrypoint must register/shut it down.
entrypoint = MAIN / "dev/dex/atb/DexAtbClient.java"
if entrypoint.is_file():
    entrypoint_text = entrypoint.read_text(encoding="utf-8")
    check("ClientThreadDispatcher.register()" in entrypoint_text,
          "DexAtbClient does not register ClientThreadDispatcher")
    check("ClientThreadDispatcher.shutdown()" in entrypoint_text,
          "DexAtbClient does not shut down ClientThreadDispatcher")

for path in source_files:
    relative = path.relative_to(MAIN)
    if relative.parts[0] not in {"scanner", "controller", "server"}:
        continue
    text = path.read_text(encoding="utf-8")
    if "MinecraftClient" in text:
        check("ClientThreadDispatcher" in text,
              f"Minecraft access without dispatcher in {relative}")

purchase = MAIN / "dev/dex/atb/server/PurchaseManager.java"
if purchase.is_file():
    purchase_text = purchase.read_text(encoding="utf-8")
    check('"/ah buy "' not in purchase_text,
          "PurchaseManager contains guessed /ah buy syntax")
    check("buyTemplate" in purchase_text,
          "PurchaseManager does not require a verified buyTemplate")

server_config = MAIN / "dev/dex/atb/config/ServerConfig.java"
if server_config.is_file():
    config_text = server_config.read_text(encoding="utf-8")
    check('orderTemplate = ""' in config_text,
          "Order template must default to blank until verified")
    check('buyTemplate = ""' in config_text,
          "Buy template must default to blank until verified")

order_manager = MAIN / "dev/dex/atb/server/OrderManager.java"
if order_manager.is_file():
    order_text = order_manager.read_text(encoding="utf-8")
    check("orderTemplate == null || s.orderTemplate.isBlank()" in order_text,
          "OrderManager does not block a blank order template")

# Mojmap migration regression: reject Yarn-only packages and old Screen input signatures.
for path in source_files:
    text = path.read_text(encoding="utf-8")
    relative = path.relative_to(ROOT)
    for forbidden in (
        "net.minecraft.client.MinecraftClient",
        "net.minecraft.client.gui.DrawContext",
        "net.minecraft.text.Text",
        "net.minecraft.client.option.KeyBinding",
        "net.minecraft.util.Identifier",
        "net.minecraft.registry.Registries",
        "net.minecraft.client.gui.screen.Screen",
    ):
        check(forbidden not in text, f"Yarn-only import {forbidden} in {relative}")

screen_source = MAIN / "dev/dex/atb/gui/screens/DexScreen.java"
if screen_source.is_file():
    screen_text = screen_source.read_text(encoding="utf-8")
    for required in (
        "mouseClicked(MouseButtonEvent event, boolean doubleClick)",
        "mouseDragged(MouseButtonEvent event, double dx, double dy)",
        "keyPressed(KeyEvent event)",
        "charTyped(CharacterEvent event)",
        "double horizontalAmount, double verticalAmount",
    ):
        check(required in screen_text, f"Missing Mojmap input signature: {required}")

build_source = ROOT / "build.gradle"
if build_source.is_file():
    build_text = build_source.read_text(encoding="utf-8")
    check("officialMojangMappings()" in build_text,
          "build.gradle does not use official Mojang mappings")
    check("net.fabricmc.fabric-loom-remap" in build_text,
          "build.gradle does not use the 1.21.11 Loom remap plugin")

# Guard against placeholder tests that would report success without exercising code.
for path in TEST.rglob("*.java"):
    text = path.read_text(encoding="utf-8")
    check(
        not re.search(r"assertTrue\s*\(\s*true\s*[,)]", text),
        f"placeholder assertion in {path.relative_to(ROOT)}",
    )

if errors:
    print("STATIC CHECKS FAILED:")
    for error in errors:
        print(" -", error)
    sys.exit(1)

print(f"STATIC CHECKS PASSED: {len(source_files)} main Java sources; wrapper/resources/entrypoints/imports/gate/dispatcher/Mojmap checks OK")
print("NOTE: This does not compile Java or run JUnit/in-game tests.")
