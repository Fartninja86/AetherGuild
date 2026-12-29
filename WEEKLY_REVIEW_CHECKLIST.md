# Riftborn Exile — Weekly QoL Review & Playtest Checklist

Since background cron scheduling isn't available inside AI Studio, send a single weekly message such as:

> **"Run weekly review"**

Each weekly pass executes the automated playtest suite (`WeeklyPlaytestSuiteTest.kt`), audits the areas below, lands high-impact QoL & content upgrades, and verifies compilation + tests.

## 1. Automated Playtest Suite Check
- Run `./gradlew :app:testDebugUnitTest` and verify all existing tests **plus** `WeeklyPlaytestSuiteTest` pass.
- Confirm:
  - All 17 `HeroClass` archetypes resolve valid DNA, stats, finisher titles, and seed codes.
  - `CharacterAppearanceStore` persists & restores all HD Studio fields (lighting mood, armor finish, hair style/color, eye glow, ornament, body build, stature, aura preset, voice archetype, HD toggle).
  - Fast travel strictly blocks unvisited nodes and charges scaled gold fees for visited destinations.
  - Strict quest rule holds: uncompleted quests stay hidden everywhere; **only completed quests** surface in the Live Quest Tracker.
  - All 3 walkable dungeon zones and all 9 random wild event types spawn cleanly without nulls or crashes.
  - All 10 `EventMusicGenre` tracks synthesize non-silent, finite, bounded PCM16 audio loops with non-empty synced lyrics.

## 2. Character Creation Studio (HD & Lite)
- Verify header alignment (`Random` button readable, never squeezed on narrow phones).
- Check HD backdrops (`Dawn Hearth`, `Moonlit Sanctum`, `Ember Forge`, `Obsidian Studio`) and armor texture overlay scale cleanly across compact phones, tablets, and desktop/landscape.
- Confirm Lite toggle and Android Lite mode (`lowGraphicsMode`) cleanly disable HD overlays and show the `LITE` badge.

## 3. Music, Genres & Live Bardic Lyrics
- Spot-check genre transitions:
  - Towns (`Acoustic Folk`), Guild (`Tavern Jig`), Dungeons (`Dungeon Synth`), Skirmish/Clash/Horde/Rescue (`Battle Rock`), Bad Weather (`Storm Strings`), Cultivation Fruit (`Mystical Lo-Fi`), Treasure/Convoy (`Heroic Fanfare`), Wellspring Guardian (`Sacred Choir`), Mini-Games (`Chiptune`), Rest (`Camp Lullaby`).
- Verify collapsible `NowPlayingLyricsBar` never collides with the top-right minimap, honors `animationsEnabled`/`lowGraphicsMode`, and gracefully handles offline AI ballad generation errors while keeping built-in lyrics visible.

## 4. World Feel, Balance & Performance
- Audit wild instance pacing, reward scaling, Wellspring Guardian difficulty, and severe weather readability.
- Confirm Android Lite 30fps loop throttling (`33L` ms frame delay) and remembered Canvas `Brush` allocations remain intact.
- Check accessibility: all interactive chips, swatches, switches, and icon buttons keep `>= 48.dp` touch targets and clear content descriptions.

## 5. Build, Security & Metadata
- Confirm `metadata.json` and `strings.xml` stay synced to **Riftborn Exile**.
- Confirm `firestore.rules` still matches all 17 `HeroClass` names and `HeroProfileTokenGuard.SAFE_MAX_TOKENS`.
- Do not change `applicationId` or `PREFS_NAME` keys to protect existing player saves and cloud bindings.
