# Rift-Scarred Frontier — LITE-Tier 3D Verification Checklist

Target package: `com.aistudio.aetherguild.vrkmtp`

Note: No emulator or `adb` is available in the cloud build container; run the on-device `adb` steps below on a physical low-RAM Android device.

## 1. Confirm APK Asset Packaging & Zero Raw PNG Leaks (Before Install)
Inspect the built APK/AAB asset list to verify `assets/frontier_3d/textures/` contains only budgeted `.ktx2` (or `.ktx` if using `KTX1Loader`) files and no leftover `art_source/` PNG/TGA textures:

```bash
unzip -l app-debug.apk | grep -E "assets/frontier_3d/|art_source/"
unzip -l app-debug.apk | grep -iE "assets/.*\.(png|jpg|jpeg|tga|bmp)$"
```

- **Pass**: Only `sector_manifest.json` and budgeted `.ktx2` sets appear (`alb` + `nrm` required for `LITE`; `orm`/`emi` optional/unloaded on `LITE`), with zero raw image leaks under `assets/`.

## 2. Capture Baseline Memory Before 3D Mount
Launch into **FLAT FALLBACK** mode (via the debug `STAGE:` chip enabled when `BuildConfig.DEBUG == true`) and capture baseline heap/graphics usage:

```bash
adb shell dumpsys meminfo com.aistudio.aetherguild.vrkmtp
adb logcat -s KtxTextureLoader Filament FilamentFrontier
```

- **Pass**: Baseline Graphics / GL / Native heap recorded with zero missing-asset crashes or decode errors.

## 3. Switch to `3D (FILAMENT)` on `LITE` Tier
Toggle the debug chip to **3D (FILAMENT)** under `LITE` mode (`FrontierQualityTier.LITE`), cycle through `CLEAR`, `RIFT_VEINS`, `FLOODED`, `ASHFALL`, and `SIEGED`, and trigger Hearth / Defeat transitions.

- **Pass**: `activeTextures?.destroy(eng)` frees previous `LoadedMaterialTextures` on swap; Graphics / Native memory plateaus rather than climbing across scar changes.

## 4. Verify Shadow, IBL & HUD Frame Pacing
Confirm `castShadows(qualityTier != FrontierQualityTier.LITE)` stays off in `LITE` mode, then capture frame stats during combat, traversal, and HUD scrolling bursts:

```bash
adb shell dumpsys gfxinfo com.aistudio.aetherguild.vrkmtp reset
# Play combat + traversal + scroll burst, then:
adb shell dumpsys gfxinfo com.aistudio.aetherguild.vrkmtp framestats
```

- **Pass**: 95th/99th percentile frame times remain steady with no `SurfaceView` recreation thrash while scrolling the HUD column.

## 5. Test Background, Rotation & Return
Background the app, trigger rotation or low-memory trim, and resume:

```bash
adb shell am send-trim-memory com.aistudio.aetherguild.vrkmtp RUNNING_LOW
```

- **Pass**: `FilamentFrontierRenderer` pauses/resumes/reattaches cleanly with no native crash, black `SwapChain`, or leaked `Engine`/`Texture` handles in `logcat`.
