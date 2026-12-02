#!/usr/bin/env python3
"""Copy BitChord Kotlin with mechanical Music package/Android-resource changes.

No layout or playback logic is rewritten by this tool. Run from any directory:
  python3 mobile/tools/bitchord-port/port_kotlin.py SOURCE_FILE DEST_FILE
  python3 mobile/tools/bitchord-port/port_kotlin.py SOURCE_DIR DEST_DIR --tree
"""
from pathlib import Path
import argparse
import re

PACKAGE_MAP = {
    "com.music.bitchord.ui.components": "me.misa198.airmedy.bitchord.components",
    "com.music.bitchord.ui.graphics": "me.misa198.airmedy.bitchord.graphics",
    "com.music.bitchord.ui.haptics": "me.misa198.airmedy.bitchord.haptics",
    "com.music.bitchord.ui.icons": "me.misa198.airmedy.bitchord.icons",
    "com.music.bitchord.ui.player": "me.misa198.airmedy.bitchord.player",
    "com.music.bitchord.ui.screens": "me.misa198.airmedy.bitchord.screens",
    "com.music.bitchord.ui.theme": "me.misa198.airmedy.bitchord.theme",
    "com.music.bitchord.ui.utils": "me.misa198.airmedy.bitchord.utils",
    "com.music.bitchord.ui.replay": "me.misa198.airmedy.bitchord.replay",
    "com.music.bitchord.ui.navigation": "me.misa198.airmedy.bitchord.navigation",
    "com.music.bitchord.ui": "me.misa198.airmedy.bitchord",
    "com.music.bitchord.data.listentogether": "me.misa198.airmedy.bitchord.party",
    "com.music.bitchord.data.settings": "me.misa198.airmedy.bitchord.settings",
    "com.music.bitchord.data.canvas": "me.misa198.airmedy.bitchord.canvas",
    "com.music.bitchord.data.lyrics": "me.misa198.airmedy.bitchord.lyrics",
    "com.music.bitchord.data.model": "me.misa198.airmedy.bitchord.model",
    "com.music.bitchord.data": "me.misa198.airmedy.bitchord.data",
    "com.music.bitchord.playback": "me.misa198.airmedy.bitchord.playback",
    "com.music.bitchord.R": "me.misa198.airmedy.R",
}
RESOURCE_IMPORTS = {
    "org.jetbrains.compose.resources.painterResource": "androidx.compose.ui.res.painterResource",
    "org.jetbrains.compose.resources.vectorResource": "androidx.compose.ui.res.vectorResource",
    "org.jetbrains.compose.resources.stringResource": "androidx.compose.ui.res.stringResource",
    "org.jetbrains.compose.resources.stringArrayResource": "androidx.compose.ui.res.stringArrayResource",
    "org.jetbrains.compose.resources.pluralStringResource": "androidx.compose.ui.res.pluralStringResource",
    "org.jetbrains.compose.resources.Font": "androidx.compose.ui.text.font.Font",
}


def transform(text: str, android_r: bool = False) -> str:
    lines = text.splitlines()
    output = []
    has_res = "Res." in text
    for line in lines:
        if line.startswith("import com.music.bitchord.sharedui.resources"):
            continue
        if line == "import org.jetbrains.compose.resources.DrawableResource":
            continue
        replaced = False
        for old, new in RESOURCE_IMPORTS.items():
            if line == f"import {old}":
                output.append(f"import {new}")
                replaced = True
                break
        if replaced:
            continue
        output.append(line)
    text = "\n".join(output) + ("\n" if text.endswith("\n") else "")
    for old, new in PACKAGE_MAP.items():
        text = text.replace(old, new)
    text = text.replace("DrawableResource", "Int")
    if android_r:
        text = re.sub(r"\bR\.(string|plurals|array|drawable|font|color|dimen|raw)\.", r"R.\1.bitchord_android_", text)
    if has_res:
        marker = "package me.misa198.airmedy.bitchord"
        package_end = text.index("\n", text.index(marker))
        text = text[:package_end] + "\n\nimport me.misa198.airmedy.bitchord.resources.Res" + text[package_end:]
    return text


def port(source: Path, destination: Path, android_r: bool = False) -> None:
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(transform(source.read_text(), android_r))
    print(f"{source} -> {destination}")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path)
    parser.add_argument("destination", type=Path)
    parser.add_argument("--tree", action="store_true")
    parser.add_argument("--android-r", action="store_true")
    args = parser.parse_args()
    if args.tree:
        for source in sorted(args.source.glob("*.kt")):
            port(source, args.destination / source.name, args.android_r)
    else:
        port(args.source, args.destination, args.android_r)


if __name__ == "__main__":
    main()
