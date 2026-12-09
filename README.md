# Black Souls — Android Port (by Gerceg)

Android port of **Black Souls** built on `mkxp-z` (`com.gerceg.blacksouls`).

## What's Included
- Custom launch hub (`BsHubActivity`), direct/launcher start mode, and in-game top menu (aspect ratio `4:3` / `16:10`, FPS toggle, touch control modes).
- All 65 achievements integration (`ach_meta.json` + `blacksouls_patch.rb`).
- RU / EN data switching (`Data_ru` / `Data_en`) and save file importer (`.rvdata2`).
- First-launch automatic extraction of bundled game archive (`assets/bs_game.zip`).

## Build Variants (GitHub Actions)
- **arm64-v8a**: lightweight build for modern 64-bit Android smartphones.
- **universal**: combined build containing native libraries for all supported ABIs (larger file size, maximum device compatibility).
