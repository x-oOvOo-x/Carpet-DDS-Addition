# Rules

[中文](rules-zh_cn.md) | **English**

This document lists the Carpet rules currently provided by Carpet DDS Addition and explains their behavior in detail.

CDA rules are managed independently through `/cda` (short alias) or
`/carpet-dds-addition`. Existing `/carpet <rule> <value>` commands shown
below remain supported for compatibility. Persistent CDA rule overrides are
stored in the world's `carpet-dds-addition.conf`; when upgrading, CDA
migrates its existing entries from `carpet.conf`, preserving overrides
already present in the new file. Other Carpet rules continue to use their
respective managers and configuration files.

CDA runs on the server; DDS Tweak (DT) provides optional client UI and interactions on supported versions. Installing CDA on the client is not required.

---

## Place Water with Ice (icePlaceWater)

When holding normal ice and right-clicking without sneaking, performs a water-bucket-like placement action and consumes one ice block.

When used on a cauldron, the cauldron is filled directly to the maximum water level.

Sneak-right-clicking does not trigger this rule and keeps the vanilla ice placement behavior.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Candle Free Placement (candleFreePlacement)

Treats candles like ordinary blocks for placement and survival, so they no longer require a valid supporting block below.

Clicking the top, side, or bottom face of a block continues to use vanilla block-placement targeting and places the candle into the corresponding adjacent valid space.

Candles keep their normal upright form, stacking, lighting, extinguishing, and other vanilla behavior.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.17+`
- Categories: `feature`, `survival`

---

## Sniffer Egg Hatching Restriction (snifferEggHatchingRestriction)

When enabled, sniffer eggs only hatch when the block directly below is in `#carpetddsaddition:sniffer_egg_hatchable`. The tag contains `minecraft:moss_block` and `minecraft:pale_moss_block` by default; datapacks can add or replace allowed blocks.

Eggs on other blocks remain placeable and retain their current crack stage without progressing. When the base becomes valid again, hatching resumes automatically after a short scheduled recheck (approximately 5–7 seconds at 20 TPS). This freezes **hatch stages**, not the exact remaining time until the next stage. The vanilla moss speed bonus is unchanged: ordinary moss takes about 10 minutes, pale moss about 20 minutes. Disabling the rule restores vanilla behavior.

The block tag is under `data/carpetddsaddition/tags/blocks/` in 1.20.x and `data/carpetddsaddition/tags/block/` in 1.21+; reload datapacks with `/reload`. The feature runs on the server without a DDS client mod.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.20.1+`
- Categories: `feature`, `survival`

---

## No Normal Campfire Damage (noCampfireDamage)

Prevents lit normal campfires from damaging living entities.

Soul campfires are not affected by this rule and continue to deal damage as in vanilla.

Other campfire behavior, including lighting, extinguishing, cooking, and smoke, remains vanilla.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## No Sweet Berry Bush Damage or Slowdown (noSweetBerryBushEffects)

Prevents sweet berry bushes from damaging or slowing living entities.

Growth, harvesting, and other vanilla sweet berry bush behavior remain unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Baby Piglins Do Not Pick Up Items (noBabyPiglinItemPickup)

Prevents baby piglins from targeting dropped items and from picking them up.

Adult piglin item pickup behavior is unaffected, and vanilla bartering remains unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.16.4+`
- Categories: `feature`, `survival`

---

## Sneak Toggle Iron Trapdoors (sneakToggleIronTrapdoor)

Allows players to manually open or close an iron trapdoor by sneak-right-clicking it with an empty main hand.

Redstone-powered state handling and all other vanilla behavior remain unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Natural Passive Spawning Control (naturalPassiveSpawning)

Prevents selected groups of passive mobs from spawning naturally. The rule is a blacklist: every group added to the String value is blocked, while groups not listed keep vanilla spawning behavior.

Available groups:

- `land`: land passive mobs
- `fish`: fish
- `squid`: squid and glow squid where applicable
- `axolotl`: axolotls
- `bat`: bats
- `dolphin`: dolphins
- `nautilus`: regular nautiluses (Minecraft 1.21.11+; excludes zombie nautiluses)

`none` disables no groups and therefore keeps vanilla passive spawning. `all` blocks every group listed above where applicable to the Minecraft version. Multiple groups can be combined with commas.

Selecting `land` also blocks the initial creature spawning pass in newly generated chunks.

Examples:

```text
/carpet naturalPassiveSpawning none
```

Keeps all controlled passive spawning vanilla.

```text
/carpet naturalPassiveSpawning all
```

Blocks all controlled passive mob natural spawning.

```text
/carpet naturalPassiveSpawning land,fish
```

Blocks land passive mobs and fish while leaving the other controlled groups unchanged.

```text
/carpet naturalPassiveSpawning squid,dolphin
```

Blocks squid and dolphins while leaving other controlled groups, including nautiluses in 1.21.11+, unchanged.

- Type: `String`
- Default: `none`
- Suggested options: `none`, `all`, `land`, `fish`, `squid`, `axolotl`, `bat`, `dolphin`, `nautilus`
- Categories: `optimization`, `survival`

---

## Pet Regeneration (petRegeneration)

Allows owned tamed pets that do not normally regenerate health passively to recover health slowly.

The regeneration rate matches the vanilla passive regeneration rate used by horse-type mobs.

Only tamed pets with an owner are affected.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Enhanced Name Tags (enhancedNameTag)

Enhances vanilla name tags with formatted entity names and persistent floating labels for blocks.

### Entity Naming

When using a renamed name tag on an entity, extended formatting can be used.

Legacy color codes are supported:

```text
&0 &1 &2 &3 &4 &5 &6 &7
&8 &9 &a &b &c &d &e &f
```

Text styles are supported:

```text
&l  Bold
&o  Italic
&n  Underline
&m  Strikethrough
&r  Reset formatting
```

RGB hexadecimal colors are supported:

```text
&#RRGGBB
```

Example:

```text
&#FF5555Red Text
```

Line breaks are supported:

```text
\n
```

Several symbol aliases are supported:

```text
:warning:  → ⚠
:check:    → ✓
:cross:    → ✕
:star:     → ★
:gear:     → ⚙
:right:    → →
:left:     → ←
:up:       → ↑
:down:     → ↓
:heart:    → ❤
```

To insert a literal `&`, use:

```text
&&
```

### Block Naming

Sneak-right-click a block with a renamed name tag to add a floating label to that block.

Block labels have the following behavior:

- Label data is saved persistently with the world.
- Labels remain after a server restart.
- A label is shown only while a player is looking at the corresponding block.
- The floating text disappears automatically when the player looks away.
- No persistent real Text Display entity is kept in the server world.
- When a player destroys the block, its label is removed.
- If the block is replaced with a different block type, the stale label is cleaned up during later validation.

When the rule is disabled:

- New labels cannot be added.
- Existing labels cannot be modified.
- Existing labels cannot be deleted through the rule.
- Existing entity names and block labels remain stored and continue to display normally.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.19.4+`
- Categories: `feature`, `survival`

---

## Right-Click Crop Harvesting (rightClickHarvest)

Right-click a fully mature crop to harvest it and automatically replant it using one suitable seed or crop item from the generated drops.

Currently supported:

- Wheat
- Carrots
- Potatoes
- Beetroot
- Nether wart
- Cocoa

Harvest drops are still generated using the vanilla loot logic.

If the generated drops contain the appropriate replanting item, one item is consumed and the crop is replanted.

For example:

- Wheat consumes one wheat seed.
- Carrots consume one carrot.
- Potatoes consume one potato.
- Beetroot consumes one beetroot seed.
- Nether wart consumes one nether wart.
- Cocoa consumes one cocoa bean.

If the generated drops do not contain the required replanting item, the harvest still succeeds, but no free replanting item is created and the crop position becomes air.

This rule does not generate additional experience.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Renewable Calcite (renewableCalcite)

Adds a renewable calcite mechanic modeled after vanilla basalt generation.

Lava turns into calcite when both of the following conditions are met:

1. Smooth basalt is directly below the lava.
2. An amethyst block exists above the lava or on one of its four horizontal sides.

Example layout:

```text
     Amethyst Block
           │
Amethyst ─ Lava ─ Amethyst
           │
     Amethyst Block

       Smooth Basalt
```

Only one amethyst block is required among the five valid catalyst directions.

The block below the lava is reserved for smooth basalt and is not checked as an amethyst catalyst position.

The generation behavior is designed to mirror vanilla basalt-style conversion.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.17+`
- Categories: `feature`, `survival`

---

## Renewable Tuff (renewableTuff)

Adds a renewable tuff mechanic modeled after vanilla basalt generation.

Lava turns into tuff when both of the following conditions are met:

1. Smooth basalt is directly below the lava.
2. A magma block exists above the lava or on one of its four horizontal sides.

Example layout:

```text
       Magma Block
           │
Magma ─── Lava ─── Magma
           │
       Magma Block

       Smooth Basalt
```

Only one magma block is required among the five valid catalyst directions.

The block below the lava is reserved for smooth basalt and is not checked as a magma catalyst position.

The generation behavior is designed to mirror vanilla basalt-style conversion.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.17+`
- Categories: `feature`, `survival`

---

## No Bee Anger (noBeeAnger)

Prevents bees from entering an angry state and attacking entities.

When enabled, newly triggered bee anger is suppressed.

Other vanilla bee behavior remains intact, including:

- Collecting nectar
- Pollinating
- Returning to a bee nest or beehive
- Flying
- Searching for flowers
- Other non-anger-related behavior

This rule does not merely cancel bee damage; it suppresses the anger state itself.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.15+`
- Categories: `feature`, `survival`

---

## Infinite Vault Opening (infiniteVaultOpening)

Allows the same player to use keys to repeatedly open the same vault.

While the rule is enabled, vault eligibility checks temporarily treat the player as if they have not previously received a reward.

The rule does not delete or clear the vault's original rewarded-player records.

Therefore:

```text
Rule disabled
    ↓
Player opens the vault for the first time
    ↓
Player UUID is recorded normally

Rule enabled
    ↓
Reward history is ignored for eligibility checks
    ↓
The same player can open the vault repeatedly

Rule disabled again
    ↓
The original reward record still exists
    ↓
Vanilla one-time reward restriction is restored
```

The following vault mechanics remain vanilla:

- Key type validation
- Key consumption
- Loot tables
- Reward generation
- Reward ejection
- Vault animations
- Other normal and ominous vault mechanics

The vault must still satisfy its normal vanilla activation conditions.

Players must be close enough for the vault to become active before inserting a key.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.21+`
- Categories: `feature`, `survival`

---

## Crafter Recipe Lock (crafterRecipeLock)

Allows individual Crafters to preserve a physical recipe template while automated crafting consumes only surplus ingredients.

Use honeycomb on a Crafter containing a valid recipe to lock it. One honeycomb is consumed unless the player is in Creative mode. Locking plays the vanilla wax-on feedback and, on Minecraft 1.21+, the Vault shutter-closing sound.

While locked, each recipe slot present when the lock was applied reserves its final item. If any reserved slot has only one item remaining, that crafting attempt is blocked. The Crafter otherwise uses vanilla crafting logic, including recipe remainders and output behavior.

Use an axe on a locked Crafter to remove the lock. The axe loses one durability unless the player is in Creative mode and vanilla wax-off feedback is played.

Unlocked Crafters remain completely vanilla, so universal crafting machines that feed exactly one recipe at a time are unaffected.

Hoppers and manual inventory operations remain vanilla and may remove reserved items.

Comparator output keeps the Crafter's vanilla 0–9 slot-count semantics. On a locked Crafter, a reserved template slot containing only its final item is treated as empty for comparator output; disabled slots continue to count normally.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.20.4+`
- Categories: `feature`, `survival`

---

## DDS Network Protocol (ddsNetworkProtocol)

Controls the optional DDS client-server network protocol.

This protocol provides a dedicated communication channel for compatible DDS Tweak clients and negotiated feature enhancements.

DDS Tweak is not required to connect to a server running CDA.

Players without DT installed can still connect normally and use functionality implemented entirely on the CDA server.

For example, most `quickContainerAccess` item operations are server-authoritative. On supported versions, a compatible DT client can also reduce vanilla prediction flicker and enable negotiated QCA interactions on the Creative survival-inventory tab.

It is generally recommended to keep this rule enabled.

- Type: `boolean`
- Default: `true`
- Suggested options: `true`, `false`
- Supported versions: `1.14.4–26.3`
- Categories: `feature`

---

## Undo and Redo (undoRedo)

Allows Creative-mode players to undo or redo their own recorded world changes.

When enabled, the following commands are available:

```text
/undo
/redo
```

`/undo` reverts the current player's most recent undoable action, while `/redo` reapplies the most recently undone action.

The feature is restricted to Creative-mode players. Survival-mode and other non-Creative players cannot perform Undo or Redo.

Neither CDA nor DT is required on the client. Installing CDA on the server and enabling this rule provides `/undo` and `/redo` commands.

With a compatible DDS Tweak client and the server's `ddsNetworkProtocol` enabled, the following shortcuts are also available:

```text
Ctrl+Z       Undo
Ctrl+Alt+Z   Redo
```

Undo/Redo tracks not only immediate block changes caused by a player action, but also delayed consequences that can still be attributed to that action, including block entities, entity changes, container interactions, Scheduled Ticks, Block Events, delayed redstone chains, Sculk Sensor vibration propagation, and TNT or other consequences triggered by those chains.

For example:

```text
Sculk Sensor A
→ Sculk Sensor B
→ Repeater
→ TNT
→ /undo
→ /redo
→ TNT is activated again
→ /undo
```

Delayed propagation recreated by Redo remains associated with the original action and can therefore be undone again.

Before applying Undo or Redo, DDS checks whether the affected world state has been changed by later operations so that old history does not forcibly overwrite unrelated subsequent changes.

Undo/Redo history is stored only in server runtime memory and is not persisted into the world save. Each player has a bounded history budget, and older records are automatically evicted when the limit is reached.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.21.9+`
- Categories: `feature`, `creative`

---

## Quick Container Access (quickContainerAccess)

Adds portable access for vanilla shulker boxes, Ender Chests and several workstation menus, together with quick storage interactions for shulker boxes and Ender Chests.

Portable targets include:

- Shulker boxes (all colors)
- Ender Chest
- Crafting Table
- Stonecutter
- Anvil, Chipped Anvil and Damaged Anvil
- Loom
- Cartography Table
- Grindstone
- Smithing Table
- Enchanting Table

Main interactions:

- Right-click the air while holding a supported item to open its menu; shulker boxes and anvils must be single items.
- With an empty cursor, right-click a single supported item in a validated container slot to open it directly.
- Stacked inventory targets keep vanilla right-click splitting behavior.
- Carry an ordinary item on the cursor and right-click a single shulker box or Ender Chest to insert it quickly.
- Carry a single shulker box or Ender Chest and right-click an ordinary stack to absorb it, or right-click an empty compatible slot to extract the last non-empty internal stack.
- While a shulker box is open through QCA, carry another single shulker box and right-click the opened shulker's protected source slot to merge the carried shulker's contents into the currently open shulker. Compatible stacks are merged first, then empty slots are filled, and any remainder stays in the carried shulker.

In Creative mode, QCA operates on real player-inventory slots only while the survival-inventory tab is selected. Creative item-picker tabs, including the player hotbar row rendered at the bottom of those tabs, are intentionally left entirely to vanilla: QCA does not perform portable opening, quick storage, right-drag storage, or local prediction suppression there. QCA slot interactions on the Creative survival-inventory tab require a compatible DT client and an available DDS network protocol.

Nested opening is supported from validated slots in persistent vanilla container menus and from the GCA/DDS fake-player interfaces when GCA grants access. This allows chains such as:

```text
Player inventory → Shulker Box → Workstation
Chest → Shulker Box → Workstation
Ender Chest → Shulker Box → Workstation
Fake-player inventory → Shulker Box → Workstation
```

Ender Chests always resolve to the current inventory owner's canonical Ender Chest. Re-entering an Ender Chest already present in the active path navigates back to that existing node instead of recursively nesting another copy. GCA control slots, invalid/result-only slots, and slots that do not permit normal pickup or placement are excluded from direct QCA mutation.

Mutable shulker access always requires a stack count of exactly `1`. Invalid sessions are terminated rather than repaired by splitting stacked shulkers or giving replacement items. Active item-backed sources are identity-leased so another QCA writer cannot mutate the same source concurrently. The server remains authoritative for all item changes. Quick transfers respect the destination slot's actual capacity. Remote Ender Chest operations must preserve the authorized owner's identity, live session and 27/54-slot capacity rather than silently falling back to the viewer's Ender Chest.

DT is not required for the main server-recognizable QCA gameplay paths. On supported versions, a compatible DT client adds Creative survival-inventory slot interactions and suppresses incorrect vanilla prediction for quick right-clicks, reducing item and shulker-tooltip flicker.

Soft compatibility is provided for Carpet AMS Addition `largeShulkerBox` and `largeEnderChest`. AMS `largeEnderChest` requires the player to rejoin after enabling the rule before an already-online player's Ender Chest is actually resized to 54 slots.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Note: Available portable workstation targets depend on which blocks and menus exist in the corresponding vanilla Minecraft version.
- Supported versions: `1.14.4–26.3`
- Categories: `feature`, `survival`

---

## Disable QCA Shulker Sounds (disableQuickContainerAccessSounds)

When enabled, Quick Container Access does not play the shulker-box open or close sounds generated by QCA shulker interactions.

Ender Chest, anvil, and other QCA sounds and behavior remain unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.14.4–26.3`
- Categories: `feature`, `survival`

---

## Player Inventory Extension (playerInventoryExtension)

Adds negotiated server-side Session, Context and authoritative state metadata to player inventory menus that the viewer has already been allowed to open through GCA or Carpet Org Addition.

This rule does **not** grant access to another player's inventory or Ender Chest, does not replace Provider permission checks, and does not make DDS Tweak mandatory. For compatible DT clients, GCA sneak-right-click is treated strictly as an Ender request: when GCA does not authorize that Ender access, DDS consumes the interaction instead of allowing GCA to fall through to its 9x3 controller menu. Ordinary non-sneak inventory access is unchanged. When disabled, Provider menus and the basic DT Provider UI continue to work without this extension metadata.

On 1.19.4–26.3, the extension provides session metadata, authoritative fake-player state, strict canonical Ender reopening and parent-return structural operations when the Provider has already authorized the exact target and slots and the client has negotiated structural capabilities. The Provider's native permissions remain authoritative; no new access is granted by this rule. Independently of Extension, QCA can capture authorized Org/GCA inventory roots for nested shulker navigation; Provider menu validity and offline Org restrictions are retained.

The extension binds authority to the current viewer connection, exact Menu object, container id, target UUID/live instance and canonical container size. Strict-capability clients additionally receive a session generation, state revision and explicit clear events so stale packets cannot revive an old menu session.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.19.4–26.3`
- Categories: `feature`, `survival`

---

## Direct Block Drops (directBlockDrops)

Sends item drops produced by player block breaking and DDS right-click harvesting directly into the player's inventory whenever space is available.

The rule handles drops that belong to the same synchronous drop chain as the current player action, including:

- Drops produced directly by player block breaking;
- Synchronous chain drops caused by bamboo, cactus, sugar cane, scaffolding, and similar blocks breaking or losing support;
- Items released from broken container blocks;
- Synchronous harvest drops produced by `rightClickHarvest`;
- Vanilla interaction drops from ripe sweet berries, cave-vine glow berries, shearing beehives or pumpkins, and brushing suspicious sand/gravel when directly attributable to the player.

Items are still generated according to vanilla drop and loot logic. This rule only changes where the resulting item entities are delivered.

When the player's inventory has enough space, the items are inserted directly into the inventory.

When the inventory is full or cannot accept all items, the remaining items continue to drop normally into the world.

Scaffolding cascades may retain bounded attribution across game ticks when an accepted scheduled tick and its immediate scaffolding successors belong to the same player-triggered chain. Falling scaffolding entities keep only runtime session-local attribution. Unrelated scheduled ticks or item drops are never collected.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Safe Spectator Camera (commandCamera)

Allows eligible Survival or Creative players to temporarily enter a protected spectator Camera mode. Survival entry retains the existing safety checks.

### Basic Commands

```text
/c
```

Enters Camera mode.

When already in Camera mode, executing `/c` again exits Camera mode.

Using /c to exit returns to the saved position and original mode (Survival or Creative). A normal Creative Camera may also end **in place**, without returning to its origin, when a player with existing permission selects a non-Spectator mode using F3+F4 or its equivalent mode command. Selecting Spectator or cancelling does not exit.

```text
/c back
```

Returns the player to the position originally saved when Camera mode was entered while keeping the player in spectator mode.

This is useful for quickly returning to the original location after flying away without immediately leaving Camera mode.

```text
/c follow <player>
```

Spectates the specified player.

If Camera mode is not currently active, Camera mode is entered first and the specified player is then spectated.

If Camera mode is already active, the current spectating target is switched directly.

Camera also provides position, player, and dimension teleports:

```text
/c tp <x> <y> <z>
/c tp <player>
/c tp dimension <dimension>
/c tp dimension <dimension> <x> <y> <z>
```

`/c tp <x> <y> <z>` teleports within the current dimension. Coordinates use vanilla command parsing, including absolute, relative, and local coordinates.

`/c tp <player>` teleports to the specified online player's dimension, position, and rotation without entering follow mode.

When only a destination dimension is supplied, DDS uses the vanilla command-source dimension conversion to calculate the corresponding position. Overworld and Nether coordinates therefore use the vanilla 8:1 scale, while custom dimensions follow their own vanilla coordinate-scale values.

When both a dimension and coordinates are supplied, the coordinates are resolved in the destination dimension's command context. Absolute coordinates are used directly; relative and local coordinates are based on the automatically converted corresponding position.

All Camera teleport paths share one chunk policy. Already-loaded destination chunks are always allowed. For an unloaded destination, DDS reads the server's current vanilla spectator chunk-generation gamerule; the destination is loaded/generated only when that rule permits spectator chunk loading. DDS never changes the global gamerule itself.

### Entry Requirements

The player's state is checked before Camera mode can be entered.

By default the player must:

- Be alive;
- Be in Survival or Creative mode;
- Be on the ground when in Survival;
- Have normal air when in Survival;
- Not be on fire when in Survival;
- Not be riding a vehicle or mount.

Enabling `noCameraSurvivalRestrictions` removes only the Survival-specific ground, full-air and not-on-fire requirements. The player must still be alive, in Survival or Creative, and not mounted. Creative players already bypass these three environmental requirements.

### State Protection

Entering Camera immediately writes an immutable world-owned Session v3 snapshot containing the original game mode, dimension, position, view, motion, fall distance, Elytra flight state and flight ticks, air supply (including negative drowning counters), remaining fire ticks, powder-snow frozen ticks, and the Creative flying flag, and the local/restricted-cross-server origin marker. Legacy v1/v2 sessions remain readable. Restricted sessions require a separate authorized exit, which is not yet exposed.

Potion/status effects, health, hunger, experience, inventory, pose, item-use progress, and vehicle state are not snapshotted or rolled back. Status effects continue ticking normally while Camera is active.

`/c back` and void auto-return are Camera-only recovery paths: they stop follow, keep Spectator, clear current spectator velocity, and never restore or rewrite the Survival snapshot. If the saved Y is below the dimension floor, only this Camera return uses `minBuildHeight + 1`; the immutable original Y is unchanged.

`/c follow` preserves its target across supported dimension transitions and retries camera attachment after teleports. The End exit/credits transition may temporarily suspend following while the target entity is rebuilt, then resume by UUID instead of treating the target as offline.

Only an explicit `/c` exit restores the exact original dimension, position, view, motion, and saved Survival state. Minecraft playerdata is force-saved before the DDS Session is deleted. Any failed restore or commit keeps the Session retryable and reasserts Spectator state on a later tick/login.

Disconnecting, stopping the server, exiting or crashing the client, switching servers, death/respawn, and external game-mode changes do not delete the Session. This prevents spectator movement from permanently relocating a Survival player while preserving recovery after abnormal exits.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.16.5–26.3`
- Categories: `feature`, `survival`

---

## No Camera Survival Restrictions (noCameraSurvivalRestrictions)

Keeps `commandCamera` itself unchanged while optionally removing its environmental entry restrictions.

When this rule is `false`, Camera entry keeps the existing safety checks: the Survival player must be on the ground, have full air, and not be on fire.

When this rule is `true`, a living Survival player may enter `/c` while airborne, flying or falling, underwater, on fire, or falling into the void before death. The alive, Survival-mode, and not-mounted checks still apply.

This rule does not alter Camera session persistence, the immutable saved origin, `/c back`, follow state, disconnect/server-restart behavior, or the explicit `/c` exit flow. Existing Camera sessions continue to persist exactly as before.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.16.5–26.3`
- Categories: `feature`, `survival`

---

## No Villager Witch Conversion (noVillagerWitchConversion)

Prevents villagers from transforming into witches when struck by lightning.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Explosion No Block Damage (explosionNoBlockDamage)

Controls whether selected explosion types can destroy blocks.

When an explosion type is enabled in this rule, the explosion still occurs normally but no longer destroys blocks in the world.

Supported explosion types:

- `creeper`: Creeper explosions;
- `tnt`: TNT explosions;
- `tnt_minecart`: TNT Minecart explosions;
- `end_crystal`: End Crystal explosions;
- `ghast`: Ghast fireball explosions;
- `wither`: Wither-related explosions;
- `wither_skull`: Wither Skull explosions;
- `bed`: beds exploding in dimensions where beds cannot be used for sleep;
- `respawn_anchor`: respawn anchors exploding in dimensions where they cannot set spawn;
- `sulfur_cube`: Sulfur Cubes exploding with absorbed TNT (26.2+ only).

The rule can be set to:

```text
none
```

All explosions retain vanilla block-destruction behavior.

```text
all
```

Prevents the listed explosion types supported by the current Minecraft version from destroying blocks. `sulfur_cube` has no effect before 26.2.

Multiple types can also be combined using commas, for example:

```text
tnt,creeper
```

Only TNT and Creeper explosions are prevented from destroying blocks.

```text
tnt,tnt_minecart,end_crystal
```

Only TNT, TNT Minecart, and End Crystal explosions are prevented from destroying blocks.

Beds and respawn anchors still consume their source block, but their explosions do not destroy surrounding blocks; damage, knockback, sounds, and particles remain vanilla. When `noRespawnBlockExplosion` is also enabled, it takes precedence and prevents the explosion itself.

Explosion sources not listed by this rule retain their vanilla behavior.

- Type: `String`
- Default: `none`
- Suggested options: `none`, `all`, `creeper`, `tnt`, `tnt_minecart`, `end_crystal`, `ghast`, `wither`, `wither_skull`, `bed`, `respawn_anchor`, `sulfur_cube`
- Categories: `feature`, `survival`

---

## Explosion-Protected Decorations (explosionProtectDecorations)

Prevents direct explosion damage from destroying item frames, glow item frames, paintings, armor stands, and cushions (Minecraft 26.3+).

Explosion damage is ignored on supported versions. In Minecraft 1.21.2+, attached decorations skip the complete direct explosion interaction through `BlockAttachedEntity.ignoreExplosion`, while armor stands use their own `ArmorStand.ignoreExplosion` override. Both skip explosion callbacks and knockback. Other damage sources (player attacks, projectiles, fire) remain vanilla.

Support and attachment checks are unchanged: item frames, paintings and cushions may still detach if their supporting blocks are destroyed or removed. Boats, rafts, minecarts, leash knots, mobs, drops and other functional entities remain unprotected.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## No Respawn Block Explosion (noRespawnBlockExplosion)

Prevents beds and respawn anchors from exploding in dimensions where they would normally explode.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Disable Zombie Sieges (disableZombieSieges)

Prevents village zombie sieges from spawning.

Normal mob spawning, zombie reinforcements, raids, and other spawning mechanics remain vanilla.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## No Airborne Mining Penalty (noAirborneMiningPenalty)

Removes the mining-speed penalty applied while the player is not on the ground.

Underwater mining and all other mining-speed modifiers remain vanilla.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Stonecut Deepslate (stonecutterCutsDeepslate)

Allows deepslate to use every stonecutting recipe available to cobbled deepslate.

The rule only expands valid stonecutter inputs for deepslate and does not change the vanilla output counts of those recipes. Minecraft 26.1 and later already provide this conversion in vanilla, so CDA no longer registers this rule or duplicates those recipes.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.17–1.21.11`
- Categories: `feature`, `survival`

---

## Stonecut Wood (stonecutterCutsWood)

Adds DDS-generated stonecutter recipes for supported vanilla wood families.

These recipes exist only while the rule is enabled. When the rule is disabled, DDS removes its generated wood stonecutting recipes from the server recipe manager.

Standard wood families support logs, wood, stripped logs and stripped wood. Nether wood families use stems, hyphae and their stripped variants. Bamboo uses bamboo blocks and stripped bamboo blocks.

For example, oak supports:

```text
1 Oak Log -> 4 Oak Planks
1 Oak Log -> 4 Oak Buttons
1 Oak Log -> 4 Oak Stairs
1 Oak Log -> 8 Oak Slabs
1 Oak Log -> 2 Oak Doors
1 Oak Log -> 4 Oak Fences
1 Oak Log -> 1 Oak Fence Gate
1 Oak Log -> 2 Oak Pressure Plates
1 Oak Log -> 1 Oak Shelf
1 Oak Log -> 2 Oak Signs
1 Oak Log -> 4 Oak Trapdoors
1 Oak Log -> 1 Stripped Oak Log

1 Oak Plank -> 1 Oak Button
1 Oak Plank -> 1 Oak Fence
1 Oak Plank -> 2 Oak Slabs
1 Oak Plank -> 1 Oak Stair
1 Oak Plank -> 1 Oak Trapdoor

1 Oak Stair -> 1 Oak Slab
```

Wood, stripped logs and stripped wood use the same direct-processing outputs as their corresponding log family.

Equivalent recipes are generated for other supported vanilla wood families when the corresponding vanilla items exist. The poplar wood family is supported starting in Minecraft 26.3; older versions do not generate poplar recipes.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.21.3–26.3`
- Categories: `feature`, `survival`

---

## Smelt Concrete Powder to Glass (smeltConcretePowderToGlass)

Allows all 16 colors of concrete powder to be smelted in a normal furnace into the corresponding stained glass.

Only the normal furnace is affected; blast furnaces and smokers remain vanilla.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## No Bee Water Damage (noBeeWaterDamage)

Prevents bees from taking drowning damage from water.

Water physics, bee AI, and all other vanilla behavior remain unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.15+`
- Categories: `feature`, `survival`

---

## Mending Absorbs Stored XP (mendingAbsorbXp)

When a Survival player holds a damaged Mending item in the offhand, the item consumes stored player experience to repair itself.

During normal repair, XP is deducted smoothly each game tick while durability is settled once every 10 ticks. At 20 TPS, the maximum repair rate is 100 durability per second, with each XP repairing up to 2 durability.

While sneaking, available XP is consumed immediately to repair the current offhand item as much as possible in a single operation.

Experience-orb pickup sounds play periodically during continuous repair, and the player level-up sound plays when the item becomes fully repaired.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

### Crafter Recipe Lock

`crafterRecipeLock`

Allows an individual Crafter with a valid recipe to be locked using honeycomb. Locked recipe slots preserve their final template item, and the lock can be removed with an axe.

While locked:
- the Crafter cannot consume the final reserved item in each template slot;
- hopper extraction and manual inventory interaction remain vanilla;
- comparator output ignores template slots containing only their reserved item;
- a lock indicator is displayed on both side faces of the Crafter;
- unlock the Crafter before changing its recipe.

Default: `false`

---

## Easy Mining (easyMining)

Multiplies selected blocks' vanilla mining progress by **20** while preserving block hardness, tool requirements, drops, enchantments, status effects and the block-breaking flow. Unbreakable blocks remain unbreakable.

- Type: `String`
- Default: `false`
- Suggested options: `false`, `obsidian`, `crying_obsidian`, `deepslate`, `ores`, `all`
- Categories: `feature`, `survival`

| Mode | Affected blocks |
| --- | --- |
| `false` | Disabled; use alone |
| `obsidian` | Obsidian only |
| `crying_obsidian` | Crying obsidian (1.16+) |
| `deepslate` | Deepslate and the eight deepslate ore blocks (1.17+) |
| `ores` | Vanilla coal, iron, copper, gold, redstone, emerald, lapis and diamond ores, their deepslate variants, nether gold ore and nether quartz ore, where available |
| `all` | All blocks with positive vanilla mining progress |

Combine modes with commas, for example:

```mcfunction
/carpet easyMining obsidian,crying_obsidian,deepslate,ores
/carpet easyMining false
```

Modes take effect immediately. Unavailable blocks on older versions are ignored. Duplicate modes are harmless; surrounding whitespace is ignored. Use lowercase names. Unknown names, empty entries (including a trailing comma), and combinations containing `false` disable acceleration for the entire value.

`deepslate` does not include cobbled/polished deepslate or deepslate building blocks. `ores` does not include ancient debris, raw ore blocks or modded ores. Those blocks can still be affected by `all`.
---

## Auto Restock (autoRestock)

After a real Survival player **actually consumes** an item through ordinary use or completed eating, the server can refill only that consumed main-hand or offhand slot when the remaining count meets the threshold. Merely moving items or having a low stack count never triggers restocking.

The server searches for an identical item ID and item data (legacy NBT or modern data components), in this order:

1. Loose stacks in the player's inventory (main inventory before other hotbar slots);
2. Bundles in the player's inventory (where supported by Minecraft 1.20.5+);
3. Shulker boxes carried in the player's inventory;
4. Bundles stored directly inside those shulker boxes (where supported);
5. Loose stacks in the player's own Ender Chest;
6. Bundles in the player's own Ender Chest (where supported);
7. Shulker boxes in the player's own Ender Chest;
8. Bundles stored directly inside those Ender Chest shulker boxes (where supported).

Bundles support bounded nested-bundle extraction, but shulker boxes are inspected only one level deep. One consumption event draws from **at most one source stack**, never merges multiple sources, and transfers no more than the hand slot can hold. Partial refills are allowed. QCA source leases, AMS 27/54-slot capacity/overflow rules, and item-quantity conservation remain enforced.

The Ender Chest need not be open, and QCA need not be enabled. This feature does **not** access other players', fake players' or nearby containers, and does not trigger DT Auto Eat without accessible food.

- Type: `String`
- Default: `off`
- Suggested options: `off`, `always`, `client`
- Supported versions: `1.14.4–26.3`
- Categories: `feature`, `survival`

Only items with a **maximum stack size greater than 1** can be restocked; non-stackable tools are not replaced.

`always` works without DT and refills on depletion. `client` requires a compatible DT client, connection-scoped opt-in, item filters and threshold support for that Minecraft version. The former `shulkerRestock` setting was renamed `autoRestock`; rename legacy `carpet.conf` entries before migration if necessary.

---

## Better Totem of Undying (betterTotemOfUndying)

When enabled, a vanilla Totem of Undying can also activate from head equipment, loose inventory, bundles, shulker boxes and their bundles, and the player's Ender Chest and its nested supported storage. Vanilla hand priority and bypass-damage rules are preserved. Stored totems are consumed exactly once on activation.

- Type: `boolean`
- Default: `false`
- Supported versions: `1.14.4–26.3`
- Categories: `feature`, `survival`

---

## Independent Fake-Player Chunk Distance (fakePlayerChunkDistanceControl)

Allows a Carpet fake player's loading and simulation distances to be configured independently and retained by UUID. The effective value is capped by the current server setting; `server` inherits that setting dynamically. The rule defaults to `false`. Real players' settings must remain unaffected.

- Type: `boolean`
- Default: `false`
- Supported versions: `1.21.11–26.3`
- Categories: `feature`, `optimization`
- Native server Loading/Simulation hooks: MC 1.21.11, 26.1.2, 26.2 and 26.3 passed user native runtime acceptance. Earlier adapters are deferred and disabled for this release.

On a recoverable runtime fault, CDA disables independent control for the current server instance and attempts one Vanilla rollback, preserving saved profiles. Inspect `/player <fake> distance capabilities` and server logs; `ATTEMPTED` is not proof that all native shared tickets have converged. An optional DT protocol and initial editor have been implemented in the feature branches; 26.2/26.3 paired runtime testing passed; 26.1.2 editor regression also passed; 1.21.11 paired editor regression also passed. The editor is available only when the server advertises verified native control and DT negotiates the feature.

---

## Hat (hat)

Enables three ways to equip exactly one eligible item in the player's head slot: the `/hat` command, direct insertion into the player's own survival inventory head slot, and ordinary main-hand right-click in air. No DDS client mod is required for the command or right-click behavior.

- **Command and right-click:** Survival and Adventure consume one held item; Creative copies one without consuming the held stack. Return the entire previous head-slot stack to inventory and drop only the uninserted remainder.
- **Direct insertion:** preserve vanilla slot capacity, cursor handling, swapping and removal. Do not add shift-click auto-equip or access to other players' equipment. Dragging into the remote Creative inventory with an unmodified client is limited by client-side validation.
- **Right-click:** only after vanilla returns PASS, with an empty offhand and any non-food item. Vanilla successful uses retain priority; food remains excluded even when it cannot currently be eaten. QCA-supported types never fall back to hat equipment while QCA is enabled, even if opening fails. Server-side target checks reject block/entity hits; debounce reduces repeated requests, but vanilla packets do not encode exact client crosshair or physical key release.
- **Restrictions:** reject non-empty shulker boxes, empty source stacks and spectators. Binding Curse on the current head item blocks replacement outside Creative.

Turning the rule off disables all three extra equipment entry points without removing existing equipment or interfering with vanilla use and QCA.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`

---

## Beacon Chunk Range (beaconChunkRange)

Changes an active beacon's effect area from the vanilla distance-based box to a chunk-aligned horizontal area centered on the chunk containing the beacon.

The base horizontal area grows with beacon level and extends 8 additional blocks beyond every side:

| Beacon level | Base chunk area | Final horizontal area |
| --- | --- | --- |
| 1 | `1×1` chunks | `32×32` blocks |
| 2 | `3×3` chunks | `64×64` blocks |
| 3 | `5×5` chunks | `96×96` blocks |
| 4 | `7×7` chunks | `128×128` blocks |

The effect area covers the full world height. Its horizontal bounds depend on the beacon's chunk, not its position within that chunk.

Beacon pyramid validation, activation, selected effects, effect strength, effect duration, and all other vanilla beacon behavior remain unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`
