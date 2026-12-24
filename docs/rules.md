# Rules

[中文](rules-zh_cn.md) | **English**

This document describes the effects, usage and supported versions of Carpet DDS Addition (CDA) rules.

Use `/cda` or `/carpet-dds-addition` to view and change rules. The `/carpet <rule> <value>` examples below also work. Persistent settings are stored in the world's `carpet-dds-addition.conf`.

CDA is only required on the server. Some client interfaces and interactions require a compatible DDS Tweak (DT) client.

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

Eggs on other blocks can still be placed and retain their current crack stage without progressing. Hatching resumes automatically when the base becomes valid again (approximately 5–7 seconds at 20 TPS). This pauses hatch stages, not the exact remaining time. Vanilla hatching speeds are unchanged: ordinary moss takes about 10 minutes and pale moss about 20 minutes. Disabling the rule restores vanilla behavior.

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
/cda naturalPassiveSpawning none
```

Keeps all controlled passive spawning vanilla.

```text
/cda naturalPassiveSpawning all
```

Blocks all controlled passive mob natural spawning.

```text
/cda naturalPassiveSpawning land,fish
```

Blocks land passive mobs and fish while leaving the other controlled groups unchanged.

```text
/cda naturalPassiveSpawning squid,dolphin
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

When using a renamed name tag on an entity, extended formatting can be used. Vanilla naming restrictions, item consumption, and protection against normal mob despawning are preserved.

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
- When a player destroys the block, its label is removed.
- If the block is replaced with a different block type, the stale label is cleaned up during later validation.

When the rule is disabled:

- Entity naming follows vanilla behavior without extended formatting.
- New block labels cannot be added or existing block labels edited through the rule.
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

Allows the same player to use keys to repeatedly open the same vault. Disabling the rule preserves the original reward records and restores the vanilla one-time reward restriction.

Normal and ominous vaults retain vanilla key requirements, key consumption, loot, reward ejection, animation and activation conditions. Players must still approach an active vault and insert the appropriate key.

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

Comparator output retains vanilla 0–9 slot counting. A locked template slot containing only its final item counts as empty; disabled slots count normally.

A lock indicator appears on both side faces of the Crafter. Unlock the Crafter before changing the recipe.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.20.4+`
- Categories: `feature`, `survival`

---

## DDS Network Protocol (ddsNetworkProtocol)

Enables features that work with compatible DDS Tweak clients, such as Quick Container Access in the Creative survival-inventory tab, improved item previews and other DT-assisted interactions.

Players without DT can still connect normally and use CDA features that do not require the client mod. It is recommended to keep this rule enabled.

- Type: `boolean`
- Default: `true`
- Suggested options: `true`, `false`
- Supported versions: `1.14.4–26.4.1`
- Categories: `feature`

---

## Schematic Inventory Query (schematicInventoryQuery)

Allows operators using a compatible DDS Tweak client to query item quantities in loaded storage (including supported shulker box and bundle contents) and locate eligible material containers. No items are moved or chunks loaded.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.21.11–26.4.1`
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

In addition to directly changed blocks, Undo/Redo supports related block entities, entities, container changes and delayed effects traceable to the original action, such as delayed redstone chains, Sculk Sensor vibrations and TNT explosions triggered by them.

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

Delayed effects triggered again after Redo can also be undone.

Before applying Undo or Redo, DDS checks whether the affected world state has been changed by later operations so that old history does not forcibly overwrite unrelated subsequent changes.

Undo/Redo history is not saved with the world and is lost when the server restarts. Each player's history has a memory limit; older records are removed when it is exceeded.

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
- With an empty cursor, right-click a single supported item in a slot that permits normal interaction to open it directly.
- Stacked inventory targets keep vanilla right-click splitting behavior.
- Carry an ordinary item on the cursor and right-click a single shulker box or Ender Chest to insert it quickly.
- Carry a single shulker box or Ender Chest and right-click an ordinary stack to absorb it, or right-click an empty compatible slot to extract the last non-empty internal stack.
- While a shulker box is open through QCA, carry another single shulker box and right-click the slot containing the currently open shulker to merge the carried shulker's contents into the currently open shulker. Compatible stacks are merged first, then empty slots are filled, and any remainder stays in the carried shulker.

In Creative mode, QCA supports real inventory slots only on the survival-inventory tab, with compatible DT and `ddsNetworkProtocol` enabled. Other Creative item-picker tabs and their bottom hotbar retain vanilla behavior.

Nested opening is supported in vanilla container menus and in GCA/DDS fake-player interfaces where GCA grants access. For example:

```text
Player inventory → Shulker Box → Workstation
Chest → Shulker Box → Workstation
Ender Chest → Shulker Box → Workstation
Fake-player inventory → Shulker Box → Workstation
```

An Ender Chest opened from another player's or fake player's inventory belongs to that inventory's owner. Reopening the same Ender Chest in the current navigation path returns to its existing menu instead of nesting indefinitely. GCA control slots, invalid slots, result-only slots and slots that disallow normal pickup or placement cannot be modified through QCA.

Quick storage requires a single shulker box and respects destination slot capacity. Other QCA operations cannot simultaneously modify the same open container; access stops when it becomes invalid. Remote Ender Chest access is limited to the authorized 27/54 slots and will not switch to the viewer's own Ender Chest if the target becomes invalid.

The main QCA features do not require DT. A compatible DT client adds Creative survival-inventory interactions and reduces item and shulker-preview flicker.

Soft compatibility is provided for Carpet AMS Addition `largeShulkerBox` and `largeEnderChest`. AMS `largeEnderChest` requires the player to rejoin after enabling the rule before an already-online player's Ender Chest is actually resized to 54 slots.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Note: Available portable workstation targets depend on which blocks and menus exist in the corresponding vanilla Minecraft version.
- Supported versions: `1.14.4–26.4.1`
- Categories: `feature`, `survival`

---

## Disable QCA Shulker Sounds (disableQuickContainerAccessSounds)

When enabled, Quick Container Access does not play the shulker-box open or close sounds generated by QCA shulker interactions.

Ender Chest, anvil, and other QCA sounds and behavior remain unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.14.4–26.4.1`
- Categories: `feature`, `survival`

---

## Player Inventory Extension (playerInventoryExtension)

Extends player inventory menus already authorized by GCA or Carpet Org Addition. A compatible DDS Tweak client can display fake-player status, open the corresponding authorized Ender Chest and return to the parent inventory menu.

- GCA sneak-right-click requests Ender Chest access. If that access is denied, the additional controller menu does not open instead. Ordinary non-sneak inventory access is unchanged.
- This rule grants no new access to other players' inventories or Ender Chests. GCA and Carpet Org Addition permissions and offline-inventory restrictions still apply.
- DT is not mandatory. Disabling this rule leaves the original mod menus and basic DT interfaces available. QCA can still open nested shulker boxes in authorized inventories.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.19.4–26.4.1`
- Categories: `feature`, `survival`

---

## Direct Block Drops (directBlockDrops)

Sends item drops produced by player block breaking and DDS right-click harvesting directly into the player's inventory whenever space is available.

Supported drops include:

- Player block breaking and immediate chain drops from bamboo, cactus, sugar cane, scaffolding and similar blocks losing support;
- Items released from broken containers;
- Crop drops from `rightClickHarvest`;
- Direct player interactions such as harvesting ripe sweet berries and glow berries, shearing beehives or pumpkins, and brushing suspicious sand or gravel.

Items are still generated according to vanilla drop and loot logic. This rule only changes where the resulting item entities are delivered.

When the player's inventory has enough space, the items are inserted directly into the inventory.

When the inventory is full or cannot accept all items, the remaining items continue to drop normally into the world.

Player-triggered scaffolding collapses can also collect drops from neighboring scaffolding across game ticks. Collection stops when the player disconnects, and unrelated drops are unaffected.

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

Entering Camera saves the original game mode, dimension, position, view, motion, fall distance, Elytra flight state, air supply, remaining fire time, freezing progress and Creative flying state. Restricted cross-server Camera sessions cannot return to a non-Spectator mode through normal exits.

Potion/status effects, health, hunger, experience, inventory, pose, item-use progress and vehicle state are not rolled back. Status effects continue ticking normally.

`/c back` and automatic void return stop following, clear current spectator velocity and keep Spectator mode. If the original position is below the world floor, this return places the player one block above the floor without changing the originally saved position.

`/c follow` supports following across dimensions. Following may pause briefly while the target passes through the End exit or credits, then resume automatically.

Exiting with `/c` restores the original dimension, position, view, motion and saved mode state. Ordinary Creative Camera can also end in place through an authorized game-mode change. If restoration fails, the player remains in or returns to Spectator and can retry exiting.

Disconnecting, stopping the server, a client crash, switching servers, death and respawn do not clear the saved Camera state. Ordinary Survival Camera cannot bypass the return restriction through external game-mode changes.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.16.5–26.4.1`
- Categories: `feature`, `survival`

---

## No Camera Survival Restrictions (noCameraSurvivalRestrictions)

Allows Survival players to enter Camera without meeting certain environmental safety requirements.

When this rule is `false`, Camera entry keeps the existing safety checks: the Survival player must be on the ground, have full air, and not be on fire.

When this rule is `true`, a living Survival player may enter `/c` while airborne, flying or falling, underwater, on fire, or falling into the void before death. The alive, Survival-mode, and not-mounted checks still apply.

Other Camera features and exit restoration remain unchanged.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.16.5–26.4.1`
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

Protected entities are not destroyed by direct explosion damage. On Minecraft 1.21.2+, they also ignore the corresponding explosion knockback. Player attacks, projectiles, fire and other damage sources retain vanilla behavior.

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

Vanilla recipe output counts are unchanged. This feature is already available in vanilla Minecraft 26.1 and later, where the rule is not available.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Supported versions: `1.17–1.21.11`
- Categories: `feature`, `survival`

---

## Stonecut Wood (stonecutterCutsWood)

Allows supported vanilla wood families to be processed in a stonecutter.

The additional stonecutting recipes are unavailable when the rule is disabled.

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
- Supported versions: `1.21.3–26.4.1`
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

During normal repair, XP is consumed continuously and durability is restored every 10 ticks. At 20 TPS, the maximum rate is 100 durability per second, with each XP restoring up to 2 durability.

While sneaking, available XP is consumed immediately to repair the current offhand item as much as possible in a single operation.

Experience-orb pickup sounds play periodically during continuous repair, and the player level-up sound plays when the item becomes fully repaired.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`


---

## Easy Mining (easyMining)

With a correct harvesting tool, selected blocks are mined using a lower effective hardness: 3 for obsidian and crying obsidian (end stone), 1.5 for deepslate and overworld ores (stone), and 0.4 for nether ores (netherrack). Bare hands, incorrect tools and insufficient tool tiers retain their normal mining speed. The actual block hardness, drops, enchantments, status effects and block-breaking flow are unchanged by this rule. Unbreakable blocks remain unbreakable.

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
| `all` | All four listed block categories |

Combine modes with commas, for example:

```mcfunction
/cda easyMining obsidian,crying_obsidian,deepslate,ores
/cda easyMining false
```

Modes take effect immediately. Unavailable blocks on older versions are ignored. Duplicate modes are harmless; surrounding whitespace is ignored. Use lowercase names. Unknown names, empty entries (including a trailing comma), and combinations containing `false` disable acceleration for the entire value.

`deepslate` does not include cobbled/polished deepslate or deepslate building blocks. `ores` does not include ancient debris, raw ore blocks or modded ores. Those blocks are not affected by `all`. If another rule changes the effective hardness, the lower positive hardness is used; a deliberate hardness increase by another rule may therefore be reduced for selected blocks.
---

## Auto Restock (autoRestock)

After a real Survival player **actually consumes** an item through ordinary use or completed eating, the server can refill only that consumed main-hand or offhand slot when the remaining count meets the threshold. Merely moving items or having a low stack count never triggers restocking.

Restocking looks for the same item type and matching item data, such as enchantments and custom names, in this order:

1. Loose stacks in the player's inventory (main inventory before other hotbar slots);
2. Bundles in the player's inventory (where supported by Minecraft 1.20.5+);
3. Shulker boxes in the player's inventory;
4. Bundles stored directly inside those shulker boxes (where supported);
5. Loose stacks in the player's own Ender Chest;
6. Bundles in the player's own Ender Chest (where supported);
7. Shulker boxes in the player's own Ender Chest;
8. Bundles stored directly inside those Ender Chest shulker boxes (where supported).

Bundles support limited nesting, while shulker boxes are searched only one level deep. Each consumption draws from at most one source stack, never combines multiple sources and never exceeds the hand slot's capacity. Partial refills are allowed. Sources currently in use by QCA are excluded; AMS 27/54-slot containers are supported.

Personal restocking does not require an open Ender Chest or QCA. It does not access other players' or fake players' personal inventories, and does not trigger DT Auto Eat without accessible food.

On supported Minecraft versions from 1.21.11 onward, with a compatible DDS Tweak client and explicit remote warehouse restocking consent, loaded and accessible containers in enabled material regions may serve as a fallback when personal sources fail, including other dimensions on the same server. No chunks are force-loaded; configuring a material region alone does not authorize withdrawals. Smart Material Supply (SMS) uses a separate client toggle and request and remains subject to this server rule.

- Type: `String`
- Default: `off`
- Suggested options: `off`, `always`, `client`
- Supported versions: `1.14.4–26.4.1`
- Categories: `feature`, `survival`

Only items with a **maximum stack size greater than 1** can be restocked; non-stackable tools are not replaced.

`off` disables restocking; `always` refills on depletion without DT; `client` requires a compatible DT client with restocking enabled and item filters and thresholds configured where supported.

---

## Better Totem of Undying (betterTotemOfUndying)

When enabled, a vanilla Totem of Undying can also activate from head equipment, loose inventory, bundles, shulker boxes and their bundles, and the player's Ender Chest and its nested supported storage. Vanilla hand priority and bypass-damage rules are preserved. Stored totems are consumed exactly once on activation. After a real player successfully consumes a totem, an ActionBar warning appears if three or fewer usable totems remain: yellow for two or three, gold for one, and red for none. Ordinary inventory changes and joining the game do not trigger warnings.

- Type: `boolean`
- Default: `false`
- Supported versions: `1.14.4–26.4.1`
- Categories: `feature`, `survival`

---

## Independent Fake-Player Chunk Distance (fakePlayerChunkDistanceControl)

Allows each Carpet fake player's chunk loading and simulation distances to be configured and saved independently. Values are capped by the corresponding server settings; `server` follows the server setting automatically. Real players' distances are unaffected.

- Type: `boolean`
- Default: `false`
- Supported versions: `1.21.11–26.4.1`
- Categories: `feature`, `optimization`

A compatible DDS Tweak client can edit distances and preview chunk ranges. Server `/player` distance commands are also available. If a runtime fault occurs, independent distance control is disabled and vanilla distances are restored where possible; saved settings are retained. Use `/player <fake> distance capabilities` to view the current feature status.

---

## Hat (hat)

Allows equipping exactly one eligible item using `/hat` or direct insertion into the player's own survival inventory head slot. No DDS client mod is required for the command.

- **Command:** Survival and Adventure consume one held item; Creative copies one without consuming the held stack. Return the entire previous head-slot stack to inventory and drop only the uninserted remainder.
- **Direct insertion:** preserves vanilla slot capacity, swapping and removal. This does not add shift-click auto-equipping or access to other players' equipment. Creative inventory dragging remains limited by vanilla client checks without a compatible client mod.
- **Restrictions:** reject non-empty shulker boxes, empty source stacks and spectators. Binding Curse on the current head item blocks replacement outside Creative.

Turning the rule off disables both extra equipment entry points without removing existing equipment or interfering with vanilla use and QCA.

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

---

## Disable Movement Speed Limit (disableMovementSpeedLimit)

Removes the server's player and controlled-vehicle movement speed and movement discrepancy thresholds, including ordinary movement and elytra flight. It does not change movement attributes, explicitly disable collision handling, or alter invalid-packet checks, floating kicks, interaction reach or ordinary teleports. Relaxing discrepancy checks can permit unintended movement, including possible collision bypass; other position corrections and unloaded-chunk effects remain possible.

Server-only, applies to all players, and switches immediately with `/cda disableMovementSpeedLimit true` or `false`. No Carpet anti-cheat rule or vanilla game-rule change is required. The rule is available on every CDA build node; high-speed behavior depends on the Minecraft version.

- Type: `boolean`
- Default: `false`
- Suggested options: `true`, `false`
- Categories: `feature`, `survival`
