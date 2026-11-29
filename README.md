# kTndlc Client 1.3.8 — Redline RU (development source)

Minecraft 1.21.4 / Fabric / Java 21. This is a client-side mod source project. It is not a compiled or runtime-verified JAR.

## Approved project choices
- Combat scope: full configurable module set (subject to server rules)
- Visual scope: all planned visual groups
- Interface theme: graphite-black Redline with dark-red accents
- Server profile: SpookyTime (modules that automate inventory actions are gated by a server-address check)

## Implemented in this source revision
- Redline ClickGUI with English module/category names and Russian subtitles
- Existing movement/player/render/HUD modules from 1.2.0
- AutoTotem: configurable health threshold, absorption option, name-based Totem match, attempts to swap a matching item into offhand; SpookyTime address gate enabled by default
- AutoSwap: four key-triggered source/replacement modes; swaps the selected main-hand sphere/talisman with a matching inventory item; configurable sphere/talisman display-name keywords, cooldown and SpookyTime address gate
- StaffList: displays the online player roster. It does **not** claim to identify staff accounts; reliable staff detection requires verified server-side signals or a user-maintained list
- Config persistence for enabled modules, AutoSwap keywords/mode/delay, AutoTotem threshold/absorption and SpookyTime profile label
- GitHub Actions workflow for a later cloud build

## Not yet implemented / not verified
- ViewModel X/Y/Z transforms and first-person render mixin
- Custom sky presets, cloud/fog/weather rendering
- Sword trails, glow, hit particles and custom swing animations
- Draggable/resizable HUD editor
- Robust recognition of SpookyTime custom sphere/talisman item components and exact item identifiers
- Robust recognition of SpookyTime custom sphere/talisman item components and exact item names
- Reliable staff identification (the current StaffList is an online roster only)
- Compile, launch and multiplayer verification

## Important behavior notes
- AutoSwap currently uses item display-name keywords, not server-specific item IDs or NBT/component fingerprints. Default keywords are generic (`сфера` and `талисман`). Change them in the AutoSwap settings panel by cycling common Russian/English labels, or edit `sphereKeyword` and `talismanKeyword` in `config/ktndlc.json`.
- AutoSwap is manually triggered by its configurable key binding (default V); it does not automatically infer item activation.
- AutoTotem uses vanilla inventory slot swapping and a display-name match (`тотем` / `totem`). Server plugins/resource packs can use other names or mechanics.
- Automated inventory actions may violate SpookyTime rules and can result in penalties. Use only where permitted.
- No anti-cheat bypass or staff-detection evasion is included.

## Build
Requires Gradle 8.11 and Java 21. Run `gradle --no-daemon clean build` from this folder, or push to GitHub and run the included Actions workflow. The output JAR has not been produced or tested in this environment.

### HUD Editor update
Press `H` in-game to open the HUD Editor. Drag the left HUD widget stack or the right module-list panel to reposition it. Positions are saved to `config/ktndlc.json` when the editor closes. This first pass moves the two HUD groups as a whole; individual widget positioning, scaling, and opacity controls remain future work.

### ViewModel (new source stage)
The Render category now includes `ViewModel`. When enabled, it applies configurable first-person item translation (X/Y/Z) and uniform scale. Values are stored under `viewModel` in `.minecraft/config/ktndlc.json` and default to vanilla transforms. Current supported ranges are X/Y/Z `-2.0..2.0` and scale `0.25..2.0`. There is not yet an in-GUI slider editor for these values. This source change has not been compiled or verified in-game.

### CustomSky and Atmosphere (development stage)

- `CustomSky`: client-side sky RGB override. Enable it in Render; right-click its ClickGUI row to cycle the built-in color palette.
- `Atmosphere`: client-side fog tint and fog distance control. Enable it in Render; right-click its row to cycle density presets (0.5x–2.0x).
- Advanced values are persisted in `.minecraft/config/ktndlc.json` under `customSky` and `atmosphere` (`color`, `fogColor`, `density`, `tintFog`, `changeDistance`). RGB values are decimal integers representing `0xRRGGBB`.
- These are local visual overrides only; they do not modify server weather or world state. Sky gradients, custom clouds, and dimension-specific handling are not included yet.
- Java compilation and in-game verification are pending.

### Sword Visuals (new source stage)
The Render category now includes `SwordVisuals`. When enabled, it applies configurable first-person rotations (X/Y/Z) and scale to sword items only. Main-hand and off-hand application can be controlled independently in `config/ktndlc.json` under `swordVisuals`. Right-clicking the module in ClickGUI cycles through visual presets; left-click toggles it. This is a cosmetic client-side transform only and does not alter combat mechanics or server state. Build and in-game verification are pending.

### In-GUI module settings (new development stage)
Right-click a module row in ClickGUI to open its settings panel; left-click still toggles the module. The panel exposes ViewModel position/scale sliders, SwordVisuals rotation/scale and hand toggles, AutoSwap mode/keywords/cooldown/server gate, AutoTotem health/absorption/server gate, Atmosphere density/tint/distance toggles, and CustomSky color presets. Slider changes and button choices are saved to `config/ktndlc.json`. Modules without dedicated controls show an informational panel. Compilation and in-game verification are still pending.


### AutoSwap key controls (1.3.0 update)

AutoSwap now swaps the selected main-hand item when its key binding is pressed (default: V). Rebind it to any keyboard key or mouse button supported by Minecraft in Options → Controls → Key Binds → kTndlc. The AutoSwap module must be enabled. Its mode selector has four directions: sphere→sphere, talisman→talisman, sphere→talisman, and talisman→sphere. Matching is based on the visible item name and configured keywords; server-specific hidden item IDs/components are not assumed.


## Combat modules (1.3.0)

- **AimAssist**: gently adjusts the view toward the closest visible player within the configured range and field of view while the attack key is held (by default). Configure range, FOV, strength, and attack-key requirement in the module settings.
- **TriggerBot**: attacks the entity currently under the crosshair when the vanilla attack cooldown is ready. Configure range, delay, player-only filtering, and whether the attack key must be held.

These modules are optional and disabled by default. Server rules and anti-cheat systems may prohibit automated combat; use only where permitted. The source has not yet been compiled or tested in-game.


### Waypoints
Enable the Waypoints module, press **M** to save your current position, and press **B** to open the waypoint manager. Click a saved entry to remove it. Saved waypoints persist in `config/ktndlc.json`; the HUD displays the nearest waypoint in the current dimension.

### Rebindable hotkeys for every module (new)
Open **Options → Controls → Key Binds → kTndlc**. Every registered module now has its own `Toggle <module>` key entry, including Combat, Render, World, Movement, Player, Misc and individual HUD widgets. Entries start unbound so you can choose any free keyboard key in Controls. Pressing the assigned key toggles that module and immediately saves its enabled state to `config/ktndlc.json`.

The utility actions also have independent rebindable entries: Open ClickGUI (default Right Shift), Open HUD Editor (H), AutoSwap action (V), Add Waypoint (M), and Open Waypoint Manager (B). AutoSwap's V action performs the swap; its separate module toggle binding enables/disables the module. Waypoint adding requires the Waypoints module to be enabled. Minecraft's Controls screen stores key assignments in the normal options file.


### HitMarker
A configurable fading crosshair hit marker appears briefly after an entity attack. Duration, size, and players-only filtering are available in the module settings. This is a screen-space effect, not a full-body entity recolor. Compilation and in-game verification are pending.


## HitMarker effects (source-stage update)

HitMarker settings now include selectable modes (Crosshair, Outline, Full Fill, Glow, Pulse), a color preset selector, opacity, duration, marker size, and players-only filtering. Crosshair mode uses the selected RGB color and opacity. Entity modes currently use Minecraft's vanilla glowing outline as a compatibility fallback; custom full-model fill and custom per-entity outline colors still require a dedicated render-layer/shader implementation and have not been completed or runtime-tested.

### Account Manager
The Account Manager can be opened from the vanilla title screen using **kTndlc Accounts** or from the **ACCOUNTS** entry in the ClickGUI header. It displays the username of the session supplied by the official Minecraft Launcher and links to the official Microsoft/Minecraft account profile page. For security, kTndlc does not collect or store Microsoft credentials or session tokens. To switch accounts, use the official Minecraft Launcher and restart the game with the desired profile.


### InfoHUD dashboard (new source stage)

The HUD category now includes an independently toggleable `InfoHUD` dashboard. Right-click it in ClickGUI to choose which information to show: FPS, ping, local clock, shortened player UUID (UID), coordinates, active potion/status effects with amplifier and remaining time, enabled non-HUD modules, and warnings. Warning filters include low health, low hunger, low armor/tool durability, and status effects expiring within 30 seconds. Each display item and warning type has its own ON/OFF setting. Preferences persist under `infoHud` in `config/ktndlc.json`. The module has its own rebindable toggle key in Options → Controls → kTndlc. The HUD is client-side; ping is only shown when connected to a multiplayer server. Compile and in-game layout verification are still pending.


### 1.3.8 interface update

The ClickGUI and module settings use a graphite/black Redline palette with dark-red accents. Module and category names remain in English; Russian descriptions appear directly below them. Settings retain their English identifiers with Russian explanations. The Account Manager, Waypoint Manager, HUD Editor and in-game HUD have Russian labels where applicable. This update is source-only until the GitHub Actions build succeeds and the resulting JAR is tested in Minecraft.
