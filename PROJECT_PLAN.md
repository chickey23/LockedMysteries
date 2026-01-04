# LockedMysteries - System Testing Project Plan

**Version:** 1.0  
**Date:** 2025-01-XX  
**Repository:** https://github.com/chickey23/LockedMysteries.git  
**Status:** Planning Phase

---

## Executive Summary

This document outlines the systematic development plan for **LockedMysteries**, a Kotlin Android puzzle game/active wallpaper that explores historical time periods through astronomical simulation, location-based gameplay, and tilt-controlled time manipulation. The project emphasizes test-driven development with a comprehensive testing infrastructure that tracks component status and guides systematic integration.

**Key Principles:**
- Test-first development with isolated test screens
- Systematic status tracking (untested/pass/fail) for all components
- Predictable testing path with baked-in test plans
- Git-backed version control with commits after successful component tests
- Comprehensive documentation for future AI agents
- Best practices compliance throughout

---

## Project Overview

### Genre & Theme
- **Genre:** Puzzle game / Active wallpaper
- **Theme:** Historical time periods demonstrating ancient human ingenuity
- **Influences:** Lovecraft, mythology
- **No Combat:** Exploration and puzzle-solving only
- **Cultural Ambiguity:** References to year numbers (2025) in debugging only; gameplay avoids modern dating systems

### Core Concept
The app reveals mechanics sequentially, leading users to deeper thinking about real-life systems. Features unlock progressively based on time progression, discovery events, and player actions.

### Development Convention
Character location represented as a cursor during development to test movement parallel to character animation implementation.

---

## Testing Infrastructure

### Test Screen System

**Launch Behavior:**
- App launches into **Test Screen Hub** (not live view)
- Hub provides:
  - **Launch Button** (stays at top) - launches app in play mode
  - **Reset All Data Button** - clears all app data for debugging
  - **Test Screen Navigation** - buttons to each test screen
  - **Status Display** - shows status of each test screen (UNTESTED/PASS/FAIL)
  - **Organized Layout** - arranged for tester ease of access

**Test Screen Requirements:**
- Each test screen must have clear success/failure criteria
- Status tracked persistently (SharedPreferences or Room database)
- Test screens organized by system and dependency order
- Predictable testing path based on system dependencies

**Status Tracking:**
```kotlin
enum class TestStatus {
    UNTESTED,
    PASS,
    FAIL
}

data class TestScreenInfo(
    val route: String,
    val name: String,
    val category: TestCategory,
    val dependencies: List<String>, // Routes of prerequisite tests
    val status: TestStatus,
    val lastTested: Long?,
    val notes: String?
)
```

### Test Screen Categories

1. **Foundation Tests** - Core infrastructure (time, real-world location, game location, input)
2. **Astronomical Tests** - Sky, sun, moon, stars, calendar
3. **Map Tests** - Grid system, overhead maps, minimap
4. **Movement Tests** - Character movement, behaviors, tilt control
5. **View Tests** - Camera facing, view distance, perspective
6. **Location Tests** - Specific locations, interiors, secret entrances
7. **Item Tests** - Inventory, items, compendium
8. **NPC Tests** - Archaeologists, behaviors, schedules
9. **Epoch Tests** - Time period transitions, epoch-specific features
10. **Integration Tests** - Multi-system interactions

---

## System Architecture

### Important Distinction: Location Systems

**Two separate location systems exist:**

1. **Real-World Location System** (System #2)
   - GPS location (or Giza default)
   - Used ONLY for astronomical calculations and clock/time zone
   - Does NOT affect character position in game

2. **Game Location System** (System #3)
   - Character position on game map (grid-based)
   - Independent of real-world GPS
   - Used for all game mechanics (movement, locations, etc.)

**These systems are completely independent and serve different purposes.**

---

### Core Systems

#### 1. Time System
**Purpose:** Manages real-time and subjective time progression

**Components:**
- `TimeState.kt` - Time state management
- `TimeCalculator.kt` - Time calculations
- `TimeSimulationHandler.kt` - Time acceleration logic
- `LunisolarCalendar.kt` - Calendar tracking

**Key Features:**
- Real-time clock
- Subjective time (affected by speed multipliers)
- Speed multipliers: 1x, 20x, 60x, 1.2Kx, 3.6Kx, 72Kx, 216Kx, 432Kx, 8.6Mx, 25.9Mx
- Time cycles: DAWN, MORNING, NOON, AFTERNOON, DUSK, NIGHT
- Lunisolar calendar tracking (365 days = 1 year)

**Test Screen:** `TimeSystemTestScreen.kt`

**Dependencies:** None (foundation)

---

#### 2. Real-World Location System
**Purpose:** Manages GPS location for astronomical calculations and clock functions ONLY

**Components:**
- `RealWorldLocationState.kt` - Real-world location state
- `LocationTracker.kt` - GPS tracking
- `PermissionHandler.kt` - Location permissions

**Key Features:**
- GPS location (if permissions granted)
- Default: Giza Plateau (30.0444°N, 31.2357°E) if denied
- Used ONLY for:
  - Astronomical calculations (sun/moon positions)
  - Clock/time zone calculations
- **Does NOT affect character location in game**

**Test Screen:** `RealWorldLocationSystemTestScreen.kt`

**Dependencies:** None (foundation)

---

#### 3. Game Location System
**Purpose:** Manages character position on game map (grid-based)

**Components:**
- `GameLocationState.kt` - Game location state
- `GridPosition.kt` - Grid coordinate system
- `CellPosition.kt` - Position within cell (0.0-1.0)

**Key Features:**
- Grid system: 20x20 map (central 10x10 accessible)
- Grid coordinates: A-J columns, 1-10 rows
- Cell position: 0.0-1.0 within current cell
- Character position tracking
- **Independent of real-world GPS location**

**Test Screen:** `GameLocationSystemTestScreen.kt`

**Dependencies:** None (foundation)

---

#### 4. Astronomical System
**Purpose:** Accurate sky simulation with sun, moon, stars

**Components:**
- `AstronomicalCalculator.kt` - Main calculations
- `SunPositionCalculator.kt` - Sun elevation/azimuth
- `MoonPositionCalculator.kt` - Moon elevation/azimuth (accounts for ~13.176°/day)
- `MoonPhaseCalculator.kt` - Moon phase (advances with subjective time)
- `StarFieldRenderer.kt` - Star field (moonless nights only)
- `SkyRenderer.kt` - Sky gradients by time cycle
- `LunisolarCalendarRenderer.kt` - Calendar overlay

**Key Features:**
- Accurate sun/moon positions based on **real-world location** (GPS or Giza default)
- Moon phase changes with subjective time
- Star field (NIGHT + moonless)
- Sky conditions: MOONLESS, CLOUDY, CLEAR, SYZYGY, SELENELION
- Nebra sky disc reference (flat sky oriented north)
- Golden hats reference (lunisolar calendar visualization)

**Test Screen:** `AstronomicalSystemTestScreen.kt`

**Dependencies:** Time System, Real-World Location System

**References:**
- Nebra Sky Disc: https://en.wikipedia.org/wiki/Nebra_sky_disc
- Golden Hats: https://en.wikipedia.org/wiki/Golden_hat

---

#### 5. Input System (Tilt Sensor)
**Purpose:** Device tilt detection for time speed and movement control

**Components:**
- `TiltSensor.kt` - Accelerometer sensor management
- `InputNormalizer.kt` - Normalize sensor values (-1.0 to 1.0)
- `InputAccumulator.kt` - Gauge accumulation for speed control
- `TiltMovementHandler.kt` - Tilt-based movement influence

**Key Features:**
- Forward tilt (phone tipped forward): Time speed increases
- Return to upright: Speed returns to 1x
- Left/right tilt: Influences character movement
- **Tilt Range:** 45 degrees from upright to straight down = 135 degrees of action
  - 0° (upright) = 1x speed
  - 45° (forward) = maximum speed
  - Much larger effective range than previous versions (<90°)

**Test Screen:** `InputSystemTestScreen.kt`

**Dependencies:** None (foundation)

---

#### 6. Map System
**Purpose:** Overhead maps and grid management

**Components:**
- `OverheadMap.kt` - Map data structure
- `MapRenderer.kt` - Map rendering
- `MinimapRenderer.kt` - Minimap overlay
- `MapSquare.kt` - Individual map square data
- `LocationCompendium.kt` - Location data (views, descriptions, Wikipedia links)

**Key Features:**
- 20x20 map size (central 10x10 accessible)
- Multiple overhead maps per epoch
- Location placement (Pyramids, Sphinx, Camp, Airfield)
- Minimap: 11x11 grid (A-J, 1-10 + labels)
- Ground colors (sand on Giza map)
- Road network (preferred travel paths)
- **Uses Game Location System (not real-world GPS)**

**Test Screen:** `MapSystemTestScreen.kt`

**Dependencies:** Game Location System

---

#### 7. Character System
**Purpose:** Character representation and behaviors

**Components:**
- `CharacterState.kt` - Character state
- `CharacterRenderer.kt` - Character rendering (cursor during dev)
- `CharacterBehaviors.kt` - Behavior definitions
- `CharacterAnimator.kt` - Animation system (future)

**Key Features:**
- CAMERA_FACING: UP, DOWN, NORTH, SOUTH, EAST, WEST
- CHARACTER_DIRECTION: Distinct from camera facing
- Movement behaviors: STATIONARY, STUMBLING, FACEDOWN, STANDINGUP, WANDERING, PATROLLING, EXPLORING
- View distance: 0-5 (determines visibility and character drawing)
- Tarot system: 
  - **MAJOR_ARCANA:** FOOL (initial)
  - **DOMINANT_SUIT:** SWORDS (initial)
  - **CURRENT_TAROT:** FOOL (initial)
  - Rational assignment system to be designed later (never random)

**Test Screen:** `CharacterSystemTestScreen.kt`

**Dependencies:** Map System, Input System

---

#### 8. Movement System
**Purpose:** Character movement and navigation

**Components:**
- `MovementHandler.kt` - Movement logic
- `MovementBehaviors.kt` - Behavior state machine
- `CameraController.kt` - Camera panning
- `TransitionHandler.kt` - Map square transitions

**Key Features:**
- Side-scrolling view (3x screen width)
- Camera pans to follow character
- Character walks left/right, sometimes away from camera
- Transitions at game area edges
- Background rotation (90°) when character turns
- Forward movement (away from camera) when accessing locations

**Test Screen:** `MovementSystemTestScreen.kt`

**Dependencies:** Character System, Map System, Input System, Game Location System

---

#### 9. View System
**Purpose:** Camera facing, view distance, perspective rendering

**Components:**
- `ViewDistanceCalculator.kt` - View distance logic
- `PerspectiveRenderer.kt` - 3D-style ground rendering
- `HorizonRenderer.kt` - Horizon line rendering
- `GroundRenderer.kt` - Ground view (DOWN facing)

**Key Features:**
- VIEW_DISTANCE: 0-5 (number of map squares visible)
- VIEW_DISTANCE = 0: Character not drawn
- DOWN view: Always shows current MAP_SQUARE
- UP view: Sky overhead (if OUTSIDE)
- Cardinal views: Show 1-5 map squares below horizon
- Horizon visible when VIEW_DISTANCE > 0

**Test Screen:** `ViewSystemTestScreen.kt`

**Dependencies:** Character System, Map System, Astronomical System

---

#### 10. Epoch System
**Purpose:** Time period management and transitions

**Components:**
- `EpochState.kt` - Current epoch
- `EpochTransitionHandler.kt` - Epoch change logic
- `EpochSpecificData.kt` - Epoch-specific maps and features

**Epochs:**
- **PRESENT:** Initial state
- **FUTURE:** Time multiplier > 1.0
- **UNKNOWN:** 365 subjective days elapsed (character loses track of date)
- **SULTANATE_EGYPT:** Character awakens after motion detected
- **OLD_KINGDOM:** Pyramids not built, Nile canal at Sphinx
- **NEOLITHIC_EGYPT:** Field of Reeds location
- **DREAMLANDS:** Lovecraft's dreamworld (via cemetery)

**Test Screen:** `EpochSystemTestScreen.kt`

**Dependencies:** Time System, Character System

---

#### 11. Game Location System (Specific Locations)
**Purpose:** Individual game locations (on game map) with interiors and secret entrances

**Components:**
- `LocationManager.kt` - Game location state
- `InteriorSystem.kt` - Interior navigation (stacked galleries)
- `SecretEntranceSystem.kt` - Secret door visibility and access
- `LocationCompendium.kt` - Location data (views, descriptions, Wikipedia links)

**Key Locations (on game map):**
- **Great Pyramids:** Khufu, Khafre, Menkaure (each has secret door, above-ground level, underground sewer level)
- **Sphinx:** Secret door (visible when sun and moon both overhead - new moon)
- **Archaeologist Camp:** Starting location, contains shovel
- **Airfield:** Airplane landing location
- **Cemeteries:** Royal cemetery (OLD_KINGDOM), can release ghouls
- **Mithras Temple:** OLD_KINGDOM location matching SULTANATE_EGYPT underground level

**Note:** These are game map locations, not real-world GPS locations. Uses Game Location System for positioning.

**Secret Door Mechanics:**
- Pyramid doors: Visible at night, one per night in repeating sequence, only when no moon overhead
- Sphinx door: Visible when sun and moon both overhead (new moon selenelion)

**Test Screen:** `GameLocationSystemTestScreen.kt` (Specific Locations)

**Dependencies:** Map System, Game Location System, Astronomical System, Epoch System

---

#### 12. Item System
**Purpose:** Items, inventory, and compendium

**Components:**
- `ItemState.kt` - Inventory state
- `ItemManager.kt` - Item collection and management
- `ItemCompendium.kt` - Item data (descriptions, Wikipedia links)
- `ItemEffects.kt` - Item effects on gameplay

**Key Items:**
- **Brass Mirrors (3):** Found in newest pyramid treasure room
- **Papyrus Scrolls:** Found in pyramids (reveal as Book of the Dead)
- **Ancient Relics:** Found in pyramids
- **Shovel:** Found at Camp

**Item Mechanics:**
- Mirrors: Deliver one to each pyramid, then last to original pyramid
- Scrolls: Reveal Book of the Dead when trapped (fictional Nyarlathotep banishment info)
- Mirrors alignment: Required for correct aiming
- Mirrors can banish Nyarlathotep (reflect moon/sun light)

**Test Screen:** `ItemSystemTestScreen.kt`

**Dependencies:** Game Location System

---

#### 13. NPC System
**Purpose:** Non-player characters (Archaeologists, Nyarlathotep, MEDJED)

**Components:**
- `NPCState.kt` - NPC state
- `NPCScheduler.kt` - NPC schedules
- `NPCBehavior.kt` - Behavior routines
- `NPCManager.kt` - NPC management

**NPCs:**
- **Archaeologist #1:** Arrives by airplane, travels to Camp, wanders mornings to Pyramids/Sphinx, returns to Camp nights
- **Archaeologist #2:** Arrives by Jeep after subjective week, similar behavior to #1
- **Nyarlathotep:** 
  - Motionless in moonlight, banished by sunlight
  - Can be banished by aligned mirrors reflecting light
  - Equated with MEDJED and Grues (fatal encounters)
  - Appears in specific locations/conditions
- **MEDJED:**
  - Roams underground levels
  - Fatal encounter (equated with Nyarlathotep and Grues)
  - Movement patterns in dungeons

**NPC Behaviors:**
- **Archaeologists:**
  - Preferentially enter secret doors if visible
  - Follow player if player has Relics, Scrolls, or Mirrors
  - Override other behaviors to follow player
- **Nyarlathotep:**
  - Motionless in moonlight
  - Banished by sunlight (direct or reflected via mirrors)
  - Restricted movement when in light
- **MEDJED:**
  - Roaming behavior in underground levels
  - Fatal on encounter

**Test Screen:** `NPCSystemTestScreen.kt`

**Dependencies:** Game Location System, Item System, Time System, Dungeon System, Astronomical System

---

#### 14. Dungeon System
**Purpose:** Underground exploration (sewers, Duat)

**Components:**
- `DungeonState.kt` - Dungeon state
- `GallerySystem.kt` - Stacked gallery navigation
- `VerticalAccess.kt` - Pits, ladders, ropes
- `BarrierSystem.kt` - Walls, gates
- `DungeonRenderer.kt` - Dungeon rendering

**Key Features:**
- Gallery-based architecture (3 stacked galleries per screen)
- Horizontal scrolling (screen-by-screen)
- Vertical access: Pits (mandatory down), ladders/ropes (pattern-based)
- Sphinx: Single underground level → dry sewer level → other underground areas
- Pyramids: Above-ground level + underground sewer level
- Oldest Pyramid: Duat level (accessible during full moon, night or day)
- **Note:** MEDJED and Nyarlathotep are managed by NPC System (see System #13)

**Test Screen:** `DungeonSystemTestScreen.kt`

**Dependencies:** Game Location System, Character System, Movement System

---

#### 15. Death & Reset System
**Purpose:** Character death and app reset

**Components:**
- `DeathHandler.kt` - Death detection and scene
- `ResetHandler.kt` - App reset logic
- `StatePersistence.kt` - State save/load

**Key Features:**
- Death scene: Brief animation, character remains appropriately
- Phone set down + dead character: App resets to starting conditions
- Reset state: Clock and skyscape only
- Player can start again

**Test Screen:** `DeathResetSystemTestScreen.kt`

**Dependencies:** Character System, Time System, Astronomical System

---

#### 16. Wallpaper System
**Purpose:** Live wallpaper with background functionality

**Components:**
- `WallpaperService.kt` - Android WallpaperService
- `WallpaperRenderer.kt` - Optimized rendering
- `WallpaperManager.kt` - Wallpaper setup

**Key Features:**
- Set background and lock screen background
- Maintain functionality when app not in foreground
- Autonavigation, sky modeling, tilt detection accessible in background
- Performance optimized (30fps, cached calculations)

**Test Screen:** `WallpaperSystemTestScreen.kt`

**Dependencies:** Astronomical System, Time System, Input System

---

#### 17. Sound/Music System
**Purpose:** Audio playback (currently missing)

**Components:**
- `AudioManager.kt` - Audio management
- `SoundEffectPlayer.kt` - Sound effects
- `MusicPlayer.kt` - Background music

**Key Features:**
- Sound effects for events
- Background music (optional)
- Audio lifecycle management

**Test Screen:** `AudioSystemTestScreen.kt`

**Dependencies:** None (can be added independently)

**Status:** Missing - deferred until audio assets available (user confirmed nothing available yet)

---

#### 18. Quest Tracking System
**Purpose:** Track multiple concurrent goals and player progress

**Components:**
- `QuestState.kt` - Quest state management
- `QuestManager.kt` - Quest tracking and updates
- `QuestCompendium.kt` - Quest definitions and descriptions
- `QuestProgressTracker.kt` - Progress calculation

**Key Features:**
- Multiple active quests simultaneously
- Quest objectives and progress tracking
- Quest completion detection
- Quest dependencies (some quests unlock others)
- Quest visibility (hidden until discovered)
- Quest categories (main story, side quests, discovery)

**Potential Quests:**
- Collect Brass Mirrors
- Deliver Mirrors to Pyramids
- Collect Papyrus Scrolls
- Discover Book of the Dead
- Align Mirrors correctly
- Banish Nyarlathotep
- Find Field of Reeds
- Survive three nights after cemetery sleep
- Explore all dungeons
- Find all secret entrances

**Test Screen:** `QuestTrackingSystemTestScreen.kt`

**Dependencies:** Item System, Game Location System, Epoch System

**Status:** UNTESTED (New requirement - under consideration)

---

## Missing Elements from Previous Versions

Based on review of previous implementations, the following elements need to be recovered:

### From MysteryLock:
- ✅ CoordinateTransformer pattern (centralized coordinate conversion)
- ✅ State management with immutable copy() pattern
- ✅ Separation of concerns (handlers vs renderers)
- ✅ Memoization of astronomical calculations
- ✅ Frame-based animation with withFrameNanos

### From Locked:
- ✅ Time simulation vs animation time separation
- ✅ Progression system with component availability
- ✅ Event-driven state changes
- ✅ Road network graph system
- ✅ Pattern-based exploration (ALTERNATE, ALWAYS, NEVER, RANDOM, RIGHT)

### From LocksDevo:
- ✅ Movement model with patrol logic
- ✅ Vertical movement patterns
- ✅ Gallery-based dungeon architecture
- ✅ Barrier collision detection
- ✅ Character position state singleton

### New Requirements (Not in Previous Versions):
- ✅ Test screen infrastructure with status tracking
- ✅ 20x20 map with central 10x10 accessible
- ✅ Tarot system (rational assignment, not random)
- ✅ MEDJED roaming system
- ✅ Mirror alignment mechanics
- ✅ Nyarlathotep banishment mechanics
- ✅ Field of Reeds location
- ✅ Mithras Temple location
- ⚠️ Stress system (from PyramidLock - new requirement)
- ⚠️ Sleep system (from PyramidLock - new requirement)
- ⚠️ Ghoul system (from PyramidLock - new requirement)
- ⚠️ Dreamworld system (from PyramidLock - new requirement)
- ⚠️ Quest tracking system (for multiple concurrent goals)

---

## Implementation Phases

### Phase 1: Foundation & Testing Infrastructure (WEEK 1)

**Goal:** Set up project structure, git repository, and testing infrastructure

**Tasks:**
1. Initialize git repository and connect to remote
2. Set up project structure with modular packages
3. Create test screen infrastructure:
   - TestScreenHub.kt (main test screen)
   - TestStatusTracker.kt (status persistence)
   - TestScreenInfo data classes
   - Navigation system for test screens
4. Create base test screen template
5. Set up documentation structure

**Deliverables:**
- Git repository initialized
- Test screen hub functional
- Status tracking system working
- Base test screen template created

**Test Screens:**
- `TestScreenHub.kt` - Main hub (always accessible)

---

### Phase 2: Core Foundation Systems (WEEK 2-3)

**Priority Order:**

#### 2.1 Time System (HIGHEST PRIORITY)
**Test Screen:** `TimeSystemTestScreen.kt`
- Real-time clock
- Subjective time clock
- Speed multiplier controls
- Time progression visualization
- Lunisolar calendar display
- Time reset functionality

**Dependencies:** None

**Status:** UNTESTED

---

#### 2.2 Input System (HIGH PRIORITY)
**Test Screen:** `InputSystemTestScreen.kt`
- Tilt sensor registration
- Tilt value display (X, Y, Z)
- Tilt accumulation visualization
- Speed control via tilt
- Tilt percentage calibration

**Dependencies:** None

**Status:** UNTESTED

**Note:** Tilt range calibrated to 135 degrees (45° from upright to straight down)

---

#### 2.3 Real-World Location System (MEDIUM PRIORITY)
**Test Screen:** `RealWorldLocationSystemTestScreen.kt`
- GPS location display
- Permission handling
- Default location (Giza Plateau)
- Used for astronomical calculations only
- Does NOT affect game character position

**Dependencies:** None

**Status:** UNTESTED

---

#### 2.4 Game Location System (MEDIUM PRIORITY)
**Test Screen:** `GameLocationSystemTestScreen.kt`
- Grid position display (A-J, 1-10)
- Cell position display (0.0-1.0)
- Character position tracking
- Independent of real-world GPS

**Dependencies:** None

**Status:** UNTESTED

---

#### 2.5 Time + Input Integration (CRITICAL)
**Test Screen:** `TimeInputIntegrationTestScreen.kt`
- Tilt controls time speed
- Gauge accumulation
- Speed multiplier selection
- Return to 1x on upright
- Tilt range calibration

**Dependencies:** Time System, Input System

**Status:** UNTESTED

---

### Phase 3: Astronomical System (WEEK 4-5)

#### 3.1 Astronomical System (HIGHEST PRIORITY)
**Test Screen:** `AstronomicalSystemTestScreen.kt`
- Sun position (accurate to location)
- Moon position (accurate to location, accounts for orbital period)
- Moon phase (changes with subjective time)
- Star field (moonless nights only)
- Sky gradients (by time cycle)
- Sky conditions (MOONLESS, CLOUDY, CLEAR, SYZYGY, SELENELION)
- Lunisolar calendar overlay
- Nebra sky disc reference visualization

**Dependencies:** Time System, Real-World Location System

**Status:** UNTESTED

**References:**
- Nebra Sky Disc: https://en.wikipedia.org/wiki/Nebra_sky_disc
- Golden Hats: https://en.wikipedia.org/wiki/Golden_hat

---

#### 3.2 Time + Astronomical Integration
**Test Screen:** `TimeAstronomicalIntegrationTestScreen.kt`
- Sky changes with time
- Sun/moon positions update with time
- Star field appears/disappears
- Time cycle affects sky appearance
- Moon phase advances with subjective time

**Dependencies:** Astronomical System, Time System

**Status:** UNTESTED

---

### Phase 4: Map & View Systems (WEEK 6-7)

#### 4.1 Map System
**Test Screen:** `MapSystemTestScreen.kt`
- 20x20 map display
- Central 10x10 accessible area
- Grid coordinates (A-J, 1-10)
- Location markers (Pyramids, Sphinx, Camp, Airfield)
- Ground colors
- Road network visualization
- Multiple maps per epoch

**Dependencies:** Game Location System

**Status:** UNTESTED

---

#### 4.2 View System
**Test Screen:** `ViewSystemTestScreen.kt`
- CAMERA_FACING display (UP, DOWN, NORTH, SOUTH, EAST, WEST)
- VIEW_DISTANCE visualization (0-5)
- Horizon rendering
- Ground view (DOWN facing)
- Sky view (UP facing)
- Cardinal views (1-5 map squares visible)
- Character visibility (VIEW_DISTANCE = 0 hides character)

**Dependencies:** Map System, Astronomical System

**Status:** UNTESTED

---

#### 4.3 Minimap System
**Test Screen:** `MinimapSystemTestScreen.kt`
- 11x11 minimap overlay (A-J, 1-10 + labels)
- Accessible squares display
- Grid labels
- Ground colors
- Character position indicator
- Compass rosette (optional)

**Dependencies:** Map System, Character System

**Status:** UNTESTED

---

### Phase 5: Character & Movement Systems (WEEK 8-9)

#### 5.1 Character System
**Test Screen:** `CharacterSystemTestScreen.kt`
- Character state display
- CAMERA_FACING vs CHARACTER_DIRECTION
- Movement behaviors (STATIONARY, STUMBLING, FACEDOWN, STANDINGUP, WANDERING, PATROLLING, EXPLORING)
- View distance effects
- Tarot system display (MAJOR_ARCANA, DOMINANT_SUIT, CURRENT_TAROT)
- Character rendering (cursor during dev)

**Dependencies:** Map System, View System, Game Location System

**Status:** UNTESTED

---

#### 5.2 Movement System
**Test Screen:** `MovementSystemTestScreen.kt`
- Side-scrolling view (3x screen width)
- Character movement (left/right, forward)
- Camera panning
- Map square transitions
- Background rotation (90° on character turn)
- Tilt influence on movement
- Movement behaviors

**Dependencies:** Character System, Input System, Map System

**Status:** UNTESTED

---

#### 5.3 Epoch Transitions
**Test Screen:** `EpochTransitionTestScreen.kt`
- PRESENT → FUTURE (time multiplier > 1.0)
- FUTURE → UNKNOWN (365 days elapsed)
- UNKNOWN → SULTANATE_EGYPT (motion detected, character stands up)
- Character stumble sequence (FACEDOWN)
- Character stand up sequence (DOWN → SOUTH)
- View distance changes (0 → 1 on stand up)

**Dependencies:** Character System, Time System, Input System

**Status:** UNTESTED

---

### Phase 6: Location & Dungeon Systems (WEEK 10-11)

#### 6.1 Game Location System (Specific Locations)
**Test Screen:** `GameLocationSystemTestScreen.kt` (Specific Locations)
- Game location compendium display (Pyramids, Sphinx, Camp, etc.)
- Location views (NORTH, SOUTH, EAST, WEST, overhead)
- Location descriptions
- Wikipedia links
- Interior system (stacked galleries)
- Secret entrance visibility
- Secret entrance access
- **Note:** These are game map locations, not real-world GPS

**Dependencies:** Map System, Game Location System, Astronomical System, Epoch System

**Status:** UNTESTED

---

#### 6.2 Secret Entrance System
**Test Screen:** `SecretEntranceSystemTestScreen.kt`
- Pyramid door visibility (night, no moon, rotating sequence)
- Sphinx door visibility (sun and moon both overhead - new moon)
- Door appearance/disappearance
- Character approach behavior
- Door access mechanics

**Dependencies:** Game Location System, Astronomical System, Time System

**Status:** UNTESTED

---

#### 6.3 Dungeon System
**Test Screen:** `DungeonSystemTestScreen.kt`
- Gallery-based navigation (3 stacked galleries)
- Horizontal scrolling (screen-by-screen)
- Vertical access (pits, ladders, ropes)
- Barrier system (walls, gates)
- Sphinx underground level
- Pyramid above-ground and sewer levels
- Duat level (oldest pyramid, full moon access)

**Dependencies:** Game Location System, Character System, Movement System

**Status:** UNTESTED

---

### Phase 7: Item & NPC Systems (WEEK 12-13)

#### 7.1 Item System
**Test Screen:** `ItemSystemTestScreen.kt`
- Item compendium display
- Inventory management
- Item collection
- Item descriptions
- Wikipedia links
- Brass Mirrors (3)
- Papyrus Scrolls
- Ancient Relics
- Shovel

**Dependencies:** Game Location System

**Status:** UNTESTED

---

#### 7.2 Mirror Alignment System
**Test Screen:** `MirrorAlignmentSystemTestScreen.kt`
- Mirror placement in pyramids
- Mirror alignment mechanics
- Light reflection (moon/sun)
- Nyarlathotep banishment
- Alignment verification

**Dependencies:** Item System, Game Location System (Specific Locations), Astronomical System

**Status:** UNTESTED

---

#### 7.3 NPC System
**Test Screen:** `NPCSystemTestScreen.kt`
- Archaeologist #1 (airplane arrival)
- Archaeologist #2 (Jeep arrival after week)
- NPC schedules (morning wandering, night return to Camp)
- NPC secret door entry behavior
- NPC following behavior (when player has items)
- NPC state management
- Nyarlathotep behavior (motionless in moonlight, banished by sunlight)
- MEDJED roaming and fatal encounters
- Mirror reflection mechanics for Nyarlathotep banishment

**Dependencies:** Game Location System, Item System, Time System, Dungeon System, Astronomical System

**Status:** UNTESTED

---

### Phase 8: Advanced Systems (WEEK 14-15)

#### 8.1 NPC System (Nyarlathotep & MEDJED)
**Test Screen:** `NPCSystemTestScreen.kt` (Nyarlathotep & MEDJED)
- Nyarlathotep behavior (motionless in moonlight, banished by sunlight)
- MEDJED roaming (underground levels)
- Fatal encounter detection
- MEDJED = Nyarlathotep = Grues equivalence
- Movement patterns
- Mirror reflection mechanics for Nyarlathotep banishment

**Dependencies:** NPC System, Dungeon System, Character System, Astronomical System, Item System

**Status:** UNTESTED

**Note:** Nyarlathotep and MEDJED are part of NPC System (System #13), tested here as advanced NPC behaviors

---

#### 8.2 Death & Reset System
**Test Screen:** `DeathResetSystemTestScreen.kt`
- Death scene animation
- Character remains appropriately
- Phone set down detection
- App reset to starting conditions
- State persistence/clearing

**Dependencies:** Character System, Time System, Astronomical System

**Status:** UNTESTED

---

#### 8.3 Field of Reeds System
**Test Screen:** `FieldOfReedsSystemTestScreen.kt`
- ANUBIS encounter (oldest pyramid, Duat level)
- Field of Reeds location (NEOLITHIC_EGYPT)
- Epoch transition (SULTANATE_EGYPT → OLD_KINGDOM or death via AMNIT)
- OLD_KINGDOM features (Nile canal, no pyramids)

**Dependencies:** Dungeon System, Epoch System, Location System

**Status:** UNTESTED

---

#### 8.4 Cemetery & Dreamlands System
**Test Screen:** `CemeteryDreamlandsSystemTestScreen.kt`
- Cemetery locations
- Sleeping in cemetery (ghoul release)
- Three nights survival requirement
- Dreamlands transition (Lovecraft's DREAMLANDS)
- Ghoul mechanics

**Dependencies:** Game Location System, Time System, Epoch System

**Status:** UNTESTED

---

#### 8.5 Mithras Temple System
**Test Screen:** `MithrasTempleSystemTestScreen.kt`
- Mithras Temple location (OLD_KINGDOM)
- Structure matching SULTANATE_EGYPT underground level
- Cross-epoch location connection

**Dependencies:** Game Location System, Epoch System

**Status:** UNTESTED

---

### Phase 9: Wallpaper & Polish (WEEK 16)

#### 9.1 Wallpaper System
**Test Screen:** `WallpaperSystemTestScreen.kt`
- Wallpaper service setup
- Background functionality
- Lock screen background
- Performance optimization (30fps)
- Astronomical display in wallpaper
- Tilt detection in background

**Dependencies:** Astronomical System, Time System, Input System

**Status:** UNTESTED

---

#### 9.2 Audio System (MISSING)
**Test Screen:** `AudioSystemTestScreen.kt`
- Audio manager setup
- Sound effects playback
- Background music (optional)
- Audio lifecycle management

**Dependencies:** None (independent)

**Status:** UNTESTED (MISSING - deferred until audio assets available)

---

### Phase 10: Integration & Play Mode (WEEK 17+)

#### 10.1 Unified Play Mode
**Test Screen:** `PlayModeTestScreen.kt`
- All systems integrated
- Full gameplay flow
- Progressive feature unlocking
- Epoch transitions
- Location exploration
- Item collection
- NPC interactions
- Dungeon exploration
- Death and reset

**Dependencies:** All previous systems

**Status:** UNTESTED

---

## Task Division

### AI Agent Tasks (Coding & Implementation):
- ✅ System architecture design
- ✅ Code implementation
- ✅ Test screen creation
- ✅ Integration of previous version components
- ✅ Documentation writing
- ✅ Git commits after successful tests
- ✅ Code review and best practices compliance

### User Tasks (Testing & Assets):
- ✅ Component testing (on emulator and physical device)
- ✅ Test screen validation
- ✅ Status updates (PASS/FAIL)
- ✅ Clarification requests
- ✅ Fact checking and source verification
- ✅ Artwork references and specifications
- ✅ Audio asset specifications (for external AI tools)
- ✅ Wikipedia link verification
- ✅ Historical accuracy verification

---

## Documentation Requirements

### For Future AI Agents:

1. **AI_CONTEXT.md** - Quick start guide for AI agents
2. **ARCHITECTURE.md** - Design patterns and principles
3. **CODE_INDEX.md** - File lookup reference
4. **GLOSSARY.md** - Terminology and concepts
5. **TEST_PLAN.md** - Complete test screen inventory and dependencies
6. **IMPLEMENTATION_NOTES.md** - Implementation decisions and rationale
7. **KNOWN_ISSUES.md** - Known problems and workarounds

### For Users:

1. **README.md** - Project overview
2. **TESTING_GUIDE.md** - How to use test screens
3. **FEATURES.md** - Feature descriptions
4. **CHANGELOG.md** - Version history

---

## Git Workflow

### Branch Strategy:
- `main` - Stable, tested code
- `develop` - Integration branch
- `feature/system-name` - Individual system development
- `test/screen-name` - Test screen development

### Commit Strategy:
- Clear, descriptive commit messages
- One feature per commit
- Test screens committed separately from implementations
- Commit after successful component test (user approval)

### Version Tags:
- Tag each phase completion
- Tag major milestones
- Tag releases

---

## Clarifying Questions - ANSWERS

**Status:** Answered - Ready for Implementation

1. **Tarot System:** 
   - **DOMINANT_SUIT:** SWORDS (initial assignment)
   - **CURRENT_TAROT:** FOOL (initial assignment)
   - Rational assignment system to be designed later (never random)

2. **Tilt Calibration:** 
   - **Range:** 45 degrees from upright to straight down = 135 degrees of action
   - This provides much larger effective range than previous versions (<90°)
   - Forward tilt (phone tipped forward): 0° (upright) to 45° (forward) = speed increase
   - Return to upright: Speed returns to 1x

3. **Sound/Music:** 
   - **Status:** Nothing available yet
   - **Decision:** Proceed without audio initially
   - Audio system can be added later when assets are available

4. **Artwork:** 
   - **Status:** Very little ready
   - **Decision:** Proceed with programmatic rendering initially
   - Artwork can be integrated later when references are available

5. **Testing Priority:** 
   - **Decision:** Use suggested order (Time → Input → Astronomical)
   - Priority: Time System → Input System → Time+Input Integration → Astronomical System

6. **Missing Features:** 
   - **Status:** Not sure at this time
   - Will identify additional features as development progresses

---

## Elements Intentionally Ignored (For Now)

The following elements are noted but deferred:

1. **Character Animation:** Using cursor representation during development
2. **Advanced Tarot System:** Rational assignment system to be designed later (initial: DOMINANT_SUIT=SWORDS, CURRENT_TAROT=FOOL)
3. **Stress/Sleep/Ghoul Systems:** New requirements (from PyramidLock concepts) - can be added later if needed
4. **Dreamworld System:** New requirement (from PyramidLock concepts) - can be added after core systems are stable
5. **Quest Tracking System:** Under consideration for multiple concurrent goals - may be added if needed
6. **Vehicle System:** Deferred until overland travel is needed
7. **Combat System:** Explicitly not included (no combat in game)

---

## Next Steps

1. **User Review:** Review this plan and answer clarifying questions
2. **Git Setup:** Initialize repository and connect to remote
3. **Project Structure:** Create modular package structure
4. **Test Infrastructure:** Implement test screen hub and status tracking
5. **Phase 1 Start:** Begin foundation systems implementation

---

**Document Status:** Ready for Implementation  
**Last Updated:** 2025-01-XX  
**Clarifying Questions:** Answered
