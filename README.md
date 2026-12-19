# Pulse Reborn

Client-side Fabric mod project targeting Minecraft 1.21.11 and Java 21.

## Build

GitHub Actions runs `gradle build` on pushes and pull requests. A successful build uploads JAR files as the `pulse-reborn-build` artifact.

## Current project status

The current development branch includes the Fabric client core, module registry, ClickGUI, persistent module configuration, independent HUD widget positions, HUD editor, animated module notifications, optional HUD background panels and health, hunger and experience bars, compass direction with yaw degrees, biome, dimension, local light level, in-game day, chunk and Nether portal coordinate conversion, corrected in-game world time, and main-hand and offhand item name/count/durability displays, arrow and firework rocket counters, inventory totem counter, critical-health Totem Warning, low-armor Durability Warning, health and absorption display, food and saturation display, experience level and progress display, Toggle Sprint, high-gamma FullBright with setting restoration, Armor Status with per-piece durability bars, a Speedometer with optional progress bar, conditional Low Health and Food warnings, an Elytra durability alert at 25% or less, a held-item durability alert at 15% or less, a live left/right CPS counter, an attack-cooldown indicator with an optional progress bar, and an elapsed client-session timer. The Health widget shows current health and absorption, with a warning color at low health. The Armor Warning HUD widget lists any missing helmet, chestplate, leggings or boots and can be moved, recolored and scaled in the HUD editor.

HUD widget colors can be changed from the HUD editor. Only implemented modules are listed in the ClickGUI; unfinished placeholder toggles have been removed. Combat currently includes Auto Totem, Auto Armor and Auto Shield. This is a development build, not a finished 1.0.0 release.

## Controls

- Right Shift: open the ClickGUI
- H: open the HUD editor (scroll the module list to reach every HUD widget)
- G: place a temporary 30-second quick marker
- Enable Zoom in Visuals and hold C to zoom the local camera; adjust its FOV with −/+ in ClickGUI or +/= and − while zooming; the 10–70 value is saved and the previous FOV is restored on release or when disabled
- Enable FullBright in Visuals to increase local gamma; adjust Gamma with −/+ in ClickGUI (10–100%, saved in config). Enable No View Bobbing, No Hurt Camera in Visuals to disable camera movement bobbing; the original setting is restored when disabled or on client shutdown. Enable Crosshair Dot in Visuals to draw a small purple accent dot at screen center
- Enable Speedometer in the HUD category to display horizontal movement speed in km/h; HUD Bars adds a scale bar (0–36 km/h). Low Health Alert appears at 6 effective HP or less, and Food Warning appears at 6 hunger points or less. Crosshair Dot changes to a warning red when the crosshair is over a living entity.
- Enable Attack Indicator in the HUD category to display attack cooldown percentage or READY when fully charged; HUD Bars adds a cooldown progress bar. Enable CPS Counter to estimate left and right mouse clicks per second from client-tick mouse state while in-world; clicks in menus are excluded, but very fast clicks between ticks may be missed. Session Timer displays elapsed time since client initialization. Both are movable and recolorable HUD widgets.\n- Enable Elytra Warning to show a warning when equipped elytra reaches 25% durability or less (red at 10% or less). Held Item Warning alerts when the main-hand damageable item reaches 15% durability or less (red at 5% or less).
- Enable Target HUD in the HUD category to show the living entity under your crosshair, its health and distance; its position can be moved in the HUD editor
- Enable Keystrokes in the HUD category to display live WASD, Space and Shift states; move and recolor it in the HUD editor. Enable Status Effects to show up to three active potion effects with amplifier and remaining time, plus a count of additional effects. Entity Counter displays nearby players, hostile mobs and other mobs within a configurable 8–64 block spherical radius; spectator players are excluded (default 32); use its −/+ ClickGUI controls in 4-block steps. Counts refresh every ten ticks
- In ClickGUI, use the Enabled filter to show only active modules; switch it off to browse the full category
- Click the Search modules field in ClickGUI and type part of a module name or description; Backspace edits the query and Escape leaves search focus
- Right-click a module row to assign a keyboard shortcut; press Backspace while assigning to clear it. Assigned shortcuts toggle modules during gameplay
- Built-in controls (Right Shift, H, G, M, N, F6–F8, B and C) are reserved and cannot be assigned to modules
- ClickGUI category labels show active-module counts; filtered module rows always toggle the correct entry
- Enable Copy Coordinates in Misc and press B to copy your current XYZ coordinates
- Enable Auto Tool in Misc to select the fastest usable tool in your hotbar while mining; empty and broken items are ignored, items with no mining-speed advantage are skipped, the current slot wins exact ties to avoid flicker, and equal mining speeds prefer the tool with more remaining durability. The previous slot is restored when mining stops. Manual hotbar changes are respected.
- Enable Auto Eat in Misc to automatically eat from the hotbar when food level reaches the configured threshold (1–20; default 18), adjustable with the −/+ controls on its ClickGUI row. It prefers the food with the highest nutrition value (then saturation), skips placeable block items such as cake, and restores the previous selected slot when finished, preserves a physically held right-click, and cancels safely if you change slots manually. Enable Auto Refill in Misc to replace stackable hotbar stacks at or below the configurable threshold (1–63; default 8), adjustable with the −/+ controls on its ClickGUI row, with a matching stack from the main inventory (for empty slots, any positive matching stack qualifies); it remembers the previous stack in each hotbar slot so it can also refill a stack after it reaches zero, requires matching item components, prefers the smallest suitable replacement stack to preserve larger reserves, and only sources replacements from the main inventory without opening the inventory screen; it clears remembered hotbar snapshots while any screen is open so manual inventory edits are respected, and resets its snapshot state when disabled, dead, disconnected or in spectator mode.
- Enable Durability Warning in the HUD category to show a red alert for the weakest equipped damageable armor piece when it reaches the configured durability threshold (1–100%, default 20%); adjust it with the −/+ controls on its ClickGUI row. Enable Armor Warning to list empty armor slots so you can quickly see missing equipment. Enable Totem Warning in the HUD category to display a warning at the configured Auto Totem health threshold when no totem is equipped; it distinguishes a carried totem from having none. Enable Auto Totem in Combat to move a vanilla totem from the hotbar first, then the main inventory, into the offhand at the configured health threshold (2–20 HP); use the −/+ controls on its ClickGUI row to adjust the trigger. The threshold is saved in the client config and also controls Totem Warning and Auto Shield priority. Auto Totem runs before queued manual Auto Swap requests, and Auto Swap cancels a queued request rather than removing an emergency totem while health remains critical. Auto Totem, Auto Armor and Auto Shield reset their action cooldowns when the player or world changes; Auto Armor and Auto Shield also clear stale cooldowns on disable, disconnect and death/spectator transitions. If another inventory action owns the current tick, Auto Totem retries on the next tick and starts its 40-tick retry cooldown only after the swap is permitted. If no totem is currently carried, it keeps checking each tick for a newly acquired totem while throttling the missing-totem message. Its 40-tick retry cooldown resets when health recovers above the configured threshold, so a new critical-health episode is not delayed by the previous one. If the client confirms that the totem reached the offhand and it is then consumed or removed while health is still critical, it reopens the emergency window after a ten-tick confirmation window. If the swap is not confirmed, it keeps the normal retry cooldown instead of spamming inventory clicks. The cooldown also resets on death, spectator transitions, disconnects and module disable, including respawns that keep the same player UUID.
- Enable Auto Armor in Combat to equip armor into empty armor slots from the main inventory or hotbar, preferring the matching non-broken piece with the highest remaining durability (ties prefer the hotbar); it never replaces armor already equipped. Enable Auto Shield in Combat to move the most durable non-broken shield from your inventory or hotbar into an empty offhand (ties prefer the hotbar); it never replaces a totem, sphere, talisman or other offhand item, and yields to Auto Totem at critical health when a totem is carried. Automated inventory clicks are serialized to one action per game tick across Auto Totem, Auto Armor, Auto Refill, Auto Shield and Auto Swap; a manual Auto Swap request waits until the next available tick rather than colliding with another module. The shared inventory-action gate rejects clicks while a screen is open, the player is dead or the player is in spectator mode, and clears its tick ownership across invalid player sessions.
- Enable Auto Swap in Misc, then right-click its module row in ClickGUI to assign a key. Press that key to swap an offhand totem with the first inventory item whose custom name contains sphere/orb or талисман; press again to swap back when the offhand holds the sphere/talisman. The feature matches item display names, so server-specific naming matters. A queued swap is cancelled if the module is disabled, a screen opens, the player dies or enters spectator mode, or the player/world changes. It prioritizes the main-inventory slot directly below the offhand slot in the player inventory screen; if that slot has no match, it checks the rest of the main inventory and then the hotbar.
- B: copy current XYZ coordinates to the clipboard with an on-screen confirmation
- M: save a permanent waypoint at your current position
- F6: add the player currently targeted by your crosshair to Friends
- F7: remove the targeted player from Friends
- N: delete the most recently saved permanent waypoint
- HUD editor, left-drag a preview: move that widget (the quick marker preview starts at its bottom-left HUD location)
- HUD editor, right-click a preview: cycle its accent color
- HUD editor, middle-click a text-widget preview: cycle its text and panel scale (75–150%); non-text widgets do not offer scale controls
- HUD editor, click “Reset positions”: restore automatic widget placement
- HUD category, enable “HUD Backgrounds”: show subtle panels behind HUD widgets
- Escape: close the current screen

HUD positions and custom colors are stored in `config/pulse-reborn.properties`. Automatic HUD anchors remain automatic after saving; legacy default-position entries are migrated so right-aligned widgets stay right-aligned.

## Friends and waypoints

- F6 adds the player under your crosshair to the local friend list by UUID; F7 removes them.
- Enable Friends HUD to display an online friend.
- M saves a waypoint at your current position (up to 20); N removes the most recently saved waypoint.
- Enable Waypoint HUD to show the nearest saved waypoint in the same dimension.
- Friend entries and waypoints are stored in the client config. The local friend list is capped at 100 entries; waypoint storage is capped at 20.
- Waypoint names are normalized and must be unique; malformed saved coordinates are ignored when loading the config.

## Quick markers

- Press G during gameplay to place a local marker at your current position.
- The marker shows distance, coordinates and remaining time in the HUD.
- It expires automatically after 30 seconds; placing another marker replaces it.

## Notifications

When the Notifications module is enabled, Pulse Reborn displays a short animated on-screen message whenever a module is enabled or disabled. Armor Status displays the remaining durability percentage and a colored bar for each equipped armor piece.


### Friends & Waypoints manager

- `F8` — open the in-game Friends & Waypoints manager.
- Click a friend to remove it, or select a waypoint to rename it.
- Type a waypoint name and press Enter to save; Backspace edits; Delete removes the selected waypoint.
- Friends HUD lists up to four online friends at once.
- The F8 manager marks saved friends as ONLINE or OFFLINE; status is based on the current world player list. Online display names update from the current world while saved names remain as fallback.
- Waypoint rows show whether the marker belongs to the current dimension and its distance when nearby in that dimension.
- Duplicate or empty waypoint names are rejected with an on-screen message.
- Client settings are written through a temporary file and replaced atomically when the filesystem supports it.


## Movement

Enable Auto Walk in Movement to keep moving forward without holding the forward key. Physical W input remains supported. Enable Auto Jump to repeatedly jump while moving forward; physical Space input is preserved.
