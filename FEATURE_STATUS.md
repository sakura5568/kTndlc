# kTndlc 1.3.0 feature status

## Source implemented (not yet compile-tested)
- Purple GlassUI accent
- AutoTotem name-based swap to offhand, health threshold and absorption option
- AutoSwap four-mode key-triggered source/replacement matching, sphere/talisman display-name keywords, cooldown and SpookyTime address gate
- StaffList online roster HUD (not verified staff detection)
- Persistent config for the above settings

## Still to implement
- Recognition of private SpookyTime item IDs/components and server-side activation events
- Exact SpookyTime custom item identifiers/components
- Staff allowlist / trustworthy staff signals
- ViewModel transforms and render integration
- CustomSky / Atmosphere render integration
- Sword visual effects and swing animations
- HUD editor and settings widgets
- Full compile and in-game tests

## 1.3.0 development update — HUD Editor
- Added a dedicated draggable HUD editor, opened with `H`.
- The left HUD widget stack and right module-list anchor can be moved with the mouse.
- Anchor coordinates are persisted in `config/ktndlc.json` and restored on next launch.
- `Esc` saves and closes the editor.
- Scope note: this is a first HUD editor pass. Individual widget dragging, per-widget scaling/opacity, and automatic layout collision handling are not implemented yet.
- Build/runtime status remains unverified because Gradle and the required dependency cache are unavailable in this environment.

## ViewModel stage (source implementation)
- Added a `ViewModel` render module in the Render category.
- Added first-person held-item matrix transforms for X/Y/Z translation and uniform scale.
- Added `viewModel` values to `config/ktndlc.json`; values are clamped to safe ranges on load/set.
- Default values preserve vanilla appearance (X/Y/Z = 0, scale = 1.0). Enable the module in ClickGUI to activate transforms.
- Values can currently be changed in the JSON config; an in-GUI slider/settings panel is not implemented yet.
- The Minecraft/Fabric compile and in-game visual verification have not been run in this environment.

## CustomSky and Atmosphere stage

Added in this development source revision:
- `CustomSky` render module overrides the local ClientWorld sky RGB color.
- `Atmosphere` render module tints the returned fog color and scales fog distance (density 0.25–2.0).
- Both modules are registered in Render and enabled/disabled independently.
- RGB values and atmosphere controls persist in `config/ktndlc.json`.
- In ClickGUI, left-click toggles modules. Right-click on `CustomSky` cycles a small built-in color palette; right-click on `Atmosphere` cycles fog density presets.

Limitations: this is client-side visual rendering only. It does not change server weather, time, world data, clouds, or dimension effects. The custom sky currently uses a flat color override rather than a gradient/skybox. Fog tint may affect non-air fog too. Java compilation and in-game verification are still pending.

## Sword Visuals stage (source implementation)
- Added `SwordVisuals` in the Render category.
- First-person sword-only transform supports X/Y/Z rotation and scale, with independent main-hand/off-hand switches.
- Added three quick visual presets through right-clicking the module in ClickGUI; left-click toggles the module.
- Sword transform settings are persisted in `config/ktndlc.json` under `swordVisuals`.
- The transform is client-side and affects first-person rendering only; it does not change item attributes, hitboxes, attack reach, or server state.
- Java compilation and in-game verification are still pending.

## In-GUI module settings stage
- Right-clicking a module row now opens a dedicated settings panel; left-click remains the enable/disable action.
- Added drag sliders for ViewModel X/Y/Z/scale, SwordVisuals rotations/scale, AutoSwap delay, AutoTotem health threshold, and Atmosphere density.
- Added toggles for SwordVisuals hand selection, AutoSwap/AutoTotem SpookyTime-only gates, AutoTotem absorption, and Atmosphere fog tint/distance.
- Added in-panel cycling for AutoSwap mode, sphere/talisman keywords and CustomSky color presets.
- Settings persist to `config/ktndlc.json`, including SpookyTime-only flags for AutoSwap and AutoTotem.
- AutoSwap keyword choices are preset cycling plus direct JSON configuration; free-form text editing is not included.
- Java compile and runtime verification have not been performed.


## AutoSwap key-triggered modes
- Added a rebindable Minecraft key binding (default V; Options → Controls → kTndlc).
- Four swap directions are available: sphere→sphere, talisman→talisman, sphere→talisman, talisman→sphere.
- The action swaps the held item with a matching item found in the player's inventory/hotbar.
- Matching uses visible item names and configured keywords; server-specific identifiers are not known.
- Build and in-game verification are still pending.


## Combat additions — AimAssist and TriggerBot

- AimAssist: target selection for visible, non-spectator players; configurable range, FOV, smoothing strength, and attack-key gating.
- TriggerBot: crosshair-target attacks gated by range and vanilla attack cooldown; configurable delay, players-only filter, and optional attack-key gating.
- Both modules are registered in Combat and their settings persist in `config/ktndlc.json`.
- Build/runtime verification is pending. Server permission/rules may prohibit automated combat.


## Waypoints (expanded)
- Save the current block position with the M key while Waypoints is enabled.
- Open the waypoint manager with B; add and remove saved locations there.
- Waypoints are persisted in config/ktndlc.json and scoped to their dimension.
- The HUD shows the nearest waypoint in the current dimension and its distance.
- World-space beacon rendering and waypoint renaming are not implemented yet.

## Rebindable hotkeys for all modules
- Registered a dedicated Minecraft Controls key entry for every module and every individual HUD widget.
- Module toggle bindings start unassigned to avoid conflicts; users can assign keys in Options → Controls → Key Binds → kTndlc.
- Pressing a module binding toggles that module and saves its enabled state to `config/ktndlc.json`.
- Existing utility bindings remain separately configurable: ClickGUI, HUD Editor, AutoSwap action, Add Waypoint, and Waypoint Manager.
- AutoSwap's action key and its module enable/disable key are separate bindings.
- Key assignments use Minecraft's normal keybind options persistence. Compile/runtime testing remains pending.


## HitMarker (added in source update)
- Adds a brief fading crosshair hit marker after the local player attacks an entity.
- Configurable duration (100–1500 ms), marker size (2–14), and players-only filter.
- Toggleable through the normal kTndlc module keybind system.
- This is a screen-space hit effect; it does not recolor the target model.
- Compilation and in-game verification are pending.


## HitMarker effects (source-stage update)

HitMarker settings now include selectable modes (Crosshair, Outline, Full Fill, Glow, Pulse), a color preset selector, opacity, duration, marker size, and players-only filtering. Crosshair mode uses the selected RGB color and opacity. Entity modes currently use Minecraft's vanilla glowing outline as a compatibility fallback; custom full-model fill and custom per-entity outline colors still require a dedicated render-layer/shader implementation and have not been completed or runtime-tested.

## Account Manager (1.3.0)
- Added Account Manager entry to the vanilla Minecraft title screen.
- Added Account Manager entry in the kTndlc ClickGUI header.
- Displays the currently authenticated Minecraft Launcher username.
- Provides a link to the official Minecraft account profile page.
- Account switching is intentionally delegated to the official Minecraft Launcher; kTndlc does not collect, store, or manipulate Microsoft passwords, access tokens, or session keys.
- After switching profiles in the official launcher, restart Minecraft to use the selected session.
- Compilation and in-game UI verification are pending.


## InfoHUD dashboard (source implementation)
- Added a selectable dashboard module in the HUD category.
- Independently selectable fields: FPS, ping, local time, shortened player UID, coordinates, active status effects (level and remaining duration), and currently enabled non-HUD modules.
- Configurable warnings: low health, low food, armor/tool durability, and effects expiring within 30 seconds.
- All field and warning toggles persist in `config/ktndlc.json` under `infoHud`.
- `InfoHUD` receives its own unassigned-by-default keybind through the existing module keybind registration.
- Source implementation only; Gradle compilation and in-game layout/performance checks remain pending.

## Money farming modules (source update)
- **AutoSell**: sends a configurable sell command when inventory occupancy reaches the configured threshold. Default command is `sell all`; verify the command supported by your server before enabling. Command presets can be cycled in module settings.
- **FarmStats**: displays session duration, sale-confirmation count, and money amounts recognized in chat lines containing sale-related words. This is a best-effort parser, not an authoritative balance reader; server chat formats may require adjustment.
- **AutoReconnect**: attempts one reconnect after the configured delay when the multiplayer disconnect screen is shown and a last server entry is available.
- These source changes have not yet been compiled or tested in-game. AutoSell is disabled by default; enable it only after checking the server command.


## PvP visual trackers (1.3.2 source update)
- **ProjectileTracker**: HUD list of nearby projectile entities and distances.
- **PearlPredict**: approximate ballistic landing estimate for the nearest nearby ender pearl. It does not perform block-collision simulation and is not an exact landing guarantee.
- **PotionTracker**: displays status effects synchronized for nearby player entities within 24 blocks; server visibility/synchronization may limit results.
- **ProjectileESP**: screen-side directional text indicators for nearby projectile entities. This is a HUD indicator, not a world-space box renderer.
- **AttackCooldownHUD** was already present as the `Cooldowns` HUD widget; no duplicate module was added.
- Compilation and in-game verification remain pending.

## Movement additions (source implementation, not yet build-verified)
- **SafeWalk**: checks the next horizontal step for a supporting block and enables vanilla sneaking near unsupported edges.
- **InventoryMove**: mirrors physical movement keys while non-chat screens are open.
- **ElytraFly**: configurable horizontal steering and jump/sneak vertical control while gliding. Servers may correct or limit this movement.
- **Strafe**: configurable directional air-control acceleration while not grounded or gliding.
- All four modules are registered under Movement and have per-module toggle keybindings through the existing module keybinding registration.
- ElytraFly and Strafe expose their numeric controls in Module Settings. SafeWalk and InventoryMove have no extra settings yet.


## Killaura (1.3.4 source addition)
- Added configurable PvP target selection and automatic attacks.
- Settings: range, field of view, attack delay, players-only filter, rotation, and require attack key.
- Source addition only; compile and in-game behavior still require validation.


## 1.3.8 — Redline interface and Russian secondary labels

- Reworked ClickGUI colors to the graphite/black Redline palette with dark-red accents; removed the purple GlassUI accent from the main screens.
- Kept module and category names in English and added Russian descriptions directly beneath them.
- Changed module cards to a three-column layout so the HUD category fits more comfortably.
- Added Russian secondary labels to module settings while preserving the English setting names.
- Updated the Account Manager, Waypoint Manager, HUD Editor and in-game HUD labels to Russian where appropriate.
- ON/OFF states are displayed as ВКЛ/ВЫКЛ.
- This source update has not yet been compiled or tested in Minecraft. The GitHub Actions build must pass before replacing the installed JAR.

## Version 1.3.9 — per-module mouse-wheel keybinds
- Middle-click (mouse wheel button) on a module card starts key capture for that module.
- Press any keyboard key to assign it as the module toggle; the assigned key toggles the module when no screen is open.
- Escape cancels key capture; Backspace/Delete clears the module keybind.
- Per-module keybinds are stored in `config/ktndlc.json` under `moduleKeys` and restored on next launch.
- The assigned key is also registered in Minecraft Controls under the kTndlc category.
