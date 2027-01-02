# CONTEXT_CARD — AetherGuild: Rift-Scarred Frontier Remix

Target fantasy: A lean, atmospheric solo survival-action RPG across a **Rift-Scarred Frontier** where the same seeded geography mutates across Epochs under 2–3 written Survival Laws. Combat and traversal share **one zero-passive-regen AP currency** with deterministic 0-AP fail-safes and expedition-loss stakes (unbanked salvage drops on defeat; seed, epoch, laws, and Chronicle scars endure).

## Salvage (Active Core)
- Gradle / Compose / SDK config (`app/build.gradle.kts`, `gradle/libs.versions.toml`, `settings.gradle.kts`). Never alter `applicationId` or `namespace`.
- Fonts & theme (`cinzel.ttf`, `plus_jakarta_sans.ttf`, `jetbrains_mono.ttf`, `ui/theme/Color.kt`, `Theme.kt`, `Type.kt`).
- Mood anchors (single color-grade pass, scaled via `DevicePerformanceManager`): `img_scene_cosmic_rift_*`, `img_scene_rain_refuge_*`, `img_riftborn_logo_*`, `img_title_hero_vista_*`.
- Audio (`SoundEffectsPlayer.kt`, `AmbientMusicPlayer.kt`, `EventSoundtrackCatalog.kt`).
- Perf & Audit (`DevicePerformanceManager.kt`, `SystemHealthAuditManager.kt`).
- Local-first storage (`LocalGuestRpgRepository.kt`) & combat math (`FfActionCombatEngine.kt`).
- Playtest harnesses (`LiteModeFullPlaytestTest.kt`, `HighPerformanceFullPlaytestTest.kt`, `FullPlaythroughRobolectricTest.kt`).

## Quarantine / Frozen Reference
- **Do not edit monoliths**: `RpgViewModel.kt`, `ActionRpgWorldStage.kt`, `MainActivity.kt`, `CharacterHubSheet.kt`, `TownAndProfessionsScreen.kt`.
- **Cut from Frontier remix**: `RetroBattleSprites.kt`, `RetroBattleAnimations.kt` (still referenced only by frozen legacy screens; Frontier slice renders pure Canvas ground telegraphs & AP Arc).
- **Frozen until Phase 3+**: `MysteryDungeonScreen.kt`, `HiddenObjectSceneCanvas.kt`, `MasterMiniGamesDialog.kt`, `MountRaceMiniGameDialog.kt`, `TownBastionDefenseDialog.kt`, `TownSurgeDefenseBattleDialog.kt`, `TownNationalDefenceAndRescuePanel.kt`, `SphereGridCatalog.kt`, `SphereGridScreen.kt`.

## New Remix Packages
- `data/FrontierSyncBridge.kt` — `SyncStatus` (`LocalOnly`, `Syncing`, `Synced`, `Degraded`), local-first run authority wrapping `LocalGuestRpgRepository`, non-fatal cloud snapshot push hook.
- `model/survival/FrontierModels.kt` — `FrontierSnapshot`, `SectorFrontierState`, `EraCharterRule`, `SectorScar`, `OutpostStatus`, `ChronicleScarRecord`, `PendingSectorMutation`.
- `model/survival/EpochGenerator.kt` — deterministic `(baseMapSeed, epochNumber, escalationIndex)` + `pendingMutations` generator with 2–3 written laws.
- `model/survival/FrontierApTraversal.kt` — 5 verbs (`RUN`, `JUMP`, `CLIMB`, `SWIM`, `GLIDE`), Human `1.0x` baseline, zero passive out-of-combat regen, 0-AP fail-safes.
- `model/survival/FrontierCombatEngine.kt` — 3 actions (`STRIKE_FINISHER`, `GUARD_DODGE` with timed-guard AP refund, `CHARTER_SKILL`) + 4-state AI (`PATROL`, `TELEGRAPH`, `STRIKE_RECOVER`, `LEASH`).
- `model/survival/FrontierEventDeck.kt` — weighted event deck, `pressureScore`, cooldowns, deduplication.
- `model/survival/FrontierPersistenceStore.kt` — local JSON snapshot persistence, explicit AP recovery beats, unbanked salvage defeat rule.
- `ui/frontier/FrontierJuiceBus.kt` — unified hitstop, micro-shake, AP flash, SFX & music zone cues.
- `ui/frontier/FrontierDrawableScaler.kt` — Lite/High scaled bitmap loader + Rift color-grading pass.
- `ui/frontier/FrontierVerticalSliceScreen.kt` — minimal Frontier HUD (Epoch & Law pill, `SyncStatus.Degraded` banner, AP Arc, 3-action Canvas fight, 5-verb traversal, Hearth/Day/Epoch loop) wired to `FrontierRenderBridge`. Launched from `GameTitleScreen.kt`.
- `frontier/render/FrontierQualityBudget.kt` — 3-tier `FrontierQualityTier` (`LITE` ≤96MB, `STANDARD` ≤192MB, `HIGH` ≤320MB) mapped directly from `GraphicsPerformanceState` + feedback clamping.
- `frontier/render/Ktx2AssetPipeline.kt` — `<domain>_<asset>_<variant>_<map>.ktx2` naming, sRGB/Linear rules, UASTC/ETC1S encoding, binary KTX2 header validator, hot-path PNG/JPEG rejection, and base-set fallback resolver.
- `frontier/render/Frontier3DRenderer.kt` — thin `Frontier3DRenderer` / `FrontierRenderBridge` (deduplicated `syncFrame`, feedback forwarding, `Vulkan` primary spec + `OpenGL ES 3.0` shader fallback) + `assets/frontier_3d/sector_manifest.json`.
- `frontier/render/FrontierMaterialResolver.kt` — pure-Kotlin KTX2 bundle resolver with per-tier slot budgets and `base` variant/slot fallback.
- `frontier/render/FilamentFrontierRenderer.kt` & `Frontier3DStage.kt` — Filament `1.82.0` (`UiHelper` + `Choreographer`) renderer & Compose `SurfaceView` host (Vulkan primary with OpenGL ES 3.0 fallback).

## Build Status
- Phase 1 (1.1 Sync Isolation, 1.2 Seeded Epochs & Laws, 1.3 AP Traversal & 3-Action Combat): **Implemented & tested**.
- Phase 2 (2.1 Dynamic Event Deck, 2.2 Outposts/Salvage/AP Beats, 2.3 Juice Bus/Scaling/Minimal HUD): **Implemented & tested**.
- Render Bridge & KTX2 PBR Spec: **Implemented & tested** (`data/`, `model/`, frozen monoliths, and existing tests untouched).
- Working rule: keep future prompts to 50–150 line diffs/interfaces; never expand frozen monoliths.
