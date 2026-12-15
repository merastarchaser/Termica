#!/usr/bin/env python3
"""Check local Markdown links and the complete documentation screenshot set."""
from pathlib import Path
from urllib.parse import unquote
import re
import struct
import sys
import zlib

root = Path(__file__).resolve().parents[1]
failures = []
for file in [root / "README.md", root / "CONTRIBUTING.md", *sorted((root / "docs").glob("*.md"))]:
    content = file.read_text(encoding="utf-8")
    links = re.findall(r"\]\(([^)]+)\)", content)
    links += re.findall(r'<img\s+[^>]*src="([^"]+)"', content)
    for link in links:
        target = link.split("#", 1)[0]
        if target and not re.match(r"^[a-zA-Z]+:", target):
            if not (file.parent / unquote(target)).is_file():
                failures.append(f"{file.relative_to(root)} references missing file {target}")

expected = {
    "01-inicio-sin-lecturas", "02-inicio", "03-preparacion", "04-medicion",
    "05-resultado", "06-historial", "07-detalle", "08-acerca-de",
}
folder = root / "docs/screenshots"
if {file.stem for file in folder.glob("*.png")} != expected:
    failures.append("Missing or unexpected screenshots for the documented app flows")

for file in folder.glob("*.png"):
    data = file.read_bytes()
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        failures.append(f"Invalid PNG signature in {file.name}")
        continue
    offset = 8
    try:
        while offset < len(data):
            size = struct.unpack(">I", data[offset:offset + 4])[0]
            chunk = data[offset + 4:offset + 8 + size]
            checksum = struct.unpack(">I", data[offset + 8 + size:offset + 12 + size])[0]
            if zlib.crc32(chunk) & 0xffffffff != checksum:
                raise ValueError("PNG chunk checksum mismatch")
            offset += 12 + size
        if offset != len(data) or struct.unpack(">II", data[16:24]) != (466, 466):
            raise ValueError("Expected a complete 466 × 466 watch screenshot")
    except (ValueError, struct.error) as error:
        failures.append(f"{file.name}: {error}")

if failures:
    print("\n".join(failures), file=sys.stderr)
    sys.exit(1)
print(f"Documentation links and {len(expected)} watch screenshots verified.")
