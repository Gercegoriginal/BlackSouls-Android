# Black Souls — Android Port (by Gerceg)

Android port of **Black Souls** (`v1.0.1`, `com.gerceg.blacksouls`) by **Gerceg**.

## Features
- Custom hub (`BsHubActivity`), direct/launcher start mode, and in-game top menu (`4:3` / `16:10` aspect ratio, FPS counter, touch control modes).
- All 65 achievements (`ach_meta.json` + `blacksouls_patch.rb`).
- Game language switching (`Data_ru` / `Data_en`) and `.rvdata2` save file importer.
- Automatic extraction of bundled `assets/bs_game.zip` on first launch.

## Build
- Target ABI in GitHub Actions: `arm64-v8a` (64-bit Android).
