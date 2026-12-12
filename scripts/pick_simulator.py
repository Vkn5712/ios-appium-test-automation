#!/usr/bin/env python3
"""Pick an iOS simulator that the installed Xcode can build for.

Usage: pick_simulator.py iPhone|iPad
Prints udid=..., name=... and os=... lines, ready to append to $GITHUB_OUTPUT.

Asks xcodebuild which destinations the scheme supports (instead of guessing a device name),
so CI keeps working when GitHub updates Xcode or the simulators on its macOS images.
"""
import re
import subprocess
import sys

kind = sys.argv[1] if len(sys.argv) > 1 else "iPhone"

out = subprocess.run(
    ["xcodebuild", "-project", "ios/PocketStore.xcodeproj", "-scheme", "PocketStore", "-showdestinations"],
    capture_output=True, text=True, check=True,
).stdout

candidates = []
for line in out.split("Ineligible destinations")[0].splitlines():
    if "platform:iOS Simulator" not in line:
        continue
    fields = dict(re.findall(r"(\w+):([^,}]+)", line))
    name, os_version, udid = fields.get("name", "").strip(), fields.get("OS", "").strip(), fields.get("id", "").strip()
    if not name.startswith(kind) or not udid or "placeholder" in udid or not re.fullmatch(r"[\d.]+", os_version):
        continue
    version = tuple(int(part) for part in os_version.split("."))
    # Newest iOS first, then the plainest model name (e.g. "iPhone 17" before "iPhone 17 Pro Max").
    candidates.append((version, -len(name), name, os_version, udid))

if not candidates:
    sys.exit(f"No {kind} simulator found. Destinations were:\n{out}")

_, _, name, os_version, udid = max(candidates)
print(f"udid={udid}")
print(f"name={name}")
print(f"os={os_version}")
