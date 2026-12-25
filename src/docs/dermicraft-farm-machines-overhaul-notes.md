# Farm machines overhaul (Mr. Farmer, Mr. Shepherd, Mr. Logger, Mr. Hunter)

Started 2026-11-14. This is the planning doc for the overhaul of the farming automation family. Only the goal list is
settled so far; goals 1 and 2 get detailed in later sessions (the user is going into them next). Nothing here is built.

The older design material for the family is in `dermicraft-machine-notes.md` under "Farming automation concepts (early
planning)" (shared mechanics, Mr. Farmer, Mr. Shepherd, Mr. Logger, Mr. Hunter). Where this doc and that section disagree,
this doc is newer. Mr. Farmer and Mr. Shepherd are built in code today; Mr. Logger and Mr. Hunter are not.

## Goals (user, 2026-11-14)

1. **GUI work.** Details to come from the user.
2. **Redo the fuel mechanic.** Details to come from the user. What exists today, and what the user already decided for it
   (backlog item 3, 2026-10-25), is under "Fuel mechanic: starting point" below.
3. **Model redo.** New models for the machines. (The early-planning note was a shared body model with per-block textures
   to begin with, individual models later.)
4. **Add Mr. Logger and Mr. Hunter.** Both exist only as early-planning concepts in the machine notes. They join the
   family in this overhaul.

## Fuel mechanic: starting point

Today (machine notes, "Shared mechanics"): fuel decides the machine's range. Unfueled, the range is the single block the
machine sits on or above. Each fuel tier (the `BiofuelProperties.tier` field) adds one ring: tier 1 is 3x3, tier 2 is 5x5,
tier 3 is 7x7, tier 4 is 9x9, capped at 9x9.

Decided 2026-10-25 (backlog item 3), and the reason this is goal 2: the user wants to move away from fuel deciding the
field size.
- The player sets the field size in the machine GUI.
- Cap is 9 blocks each way. The field need not be square: width and length are set independently.
- Fuel cost then adapts to the chosen size.
- The fuel cost formula is deliberately deferred until the overhaul starts (that is now; it comes with goal 2).

Whether the same field-size control applies to Mr. Logger and Mr. Hunter is not decided. Mr. Hunter in particular may not
fit a ring or row pattern at all (see its open questions in the machine notes).

## Mr. Logger and Mr. Hunter: what is already written down

From the machine notes, as the starting point for goal 4:
- **Mr. Logger** (formerly "Lumbering Jack"): automates tree farming. Auto-plants saplings and auto-harvests grown trees
  in range, with the ring-by-ring wave behavior for both passes. Harvest is triggered by a tree-growth event, likely
  NeoForge's `BlockGrowFeatureEvent`, not yet checked against this project's NeoForge version. Open: visual design,
  whether it clears leaves, whether it handles several wood types at once.
- **Mr. Hunter:** automates mob grinding. A bare concept pitch with everything open: valid targets, how it kills, whether it
  needs a spawning platform, targeting model, loot handling.

## Open (to fill in as the user goes through goals 1 and 2)

- GUI: layout, field-size controls, how it fits the composited machine screen template
  (`feedback_machine_gui_composited_layout` in memory).
- Fuel: the cost formula, what fuel tier means once it no longer sets the range, and whether the fuel-optional/HP pattern
  applies to this family (the machine notes say this family's fuel-driven range "replaces" it).
- Models: what the new models should look like, one shared body or one per machine.
- Naming: renamed from "Mr. Shepard" to "Mr. Shepherd" on 2026-11-14 (code, registry ids, files, lang and docs); the user confirmed the correct spelling.
- Where Mr. Logger and Mr. Hunter sit in the stage and tier timeline (undecided for all four).

## GUI design (decided with the user, 2026-11-14)

- **Two tabs, Home and Field**, using the shared tab bar (`AbstractModScreen` tabs, `AbstractModMenu` tab state; tab clicks
  use button ids 200 and up, so every other button id in these menus must stay below 200).
- **Home:** the fuel slot and gauge, the output buffer row, and a readout at the top that now says "Field" and shows the
  field size (for example "Field: 5 x 7"), replacing the old "Range: NxN". The preview dots leave Home.
- **Field:** the field-size steppers (Width and Length, 1 to 9 each, plus/minus with the hold-to-repeat the Shepherd's cap
  buttons already use) and the preview dots, now drawn width by length, larger than today's 3 pixel cells, with a faint
  outline of the 9 x 9 cap. The fuel-cost readout also lives here once the formula exists. The player inventory can be
  dropped on this tab for room; slots on the other tab are hidden while it is active (the existing tabbed menus already
  do this).
- **Mr. Shepherd:** the XP side strip is removed. The XP tank and its slot become a horizontal row above the fuel row,
  identical in style (the horizontal gauge renderer already exists). The population cap moves off Home. Either onto the
  Field tab or onto a tab of its own: the user has not chosen between the two yet.
- The server owns the values. The block entity stores the width and length, the buttons send a packet and the server
  clamps, and the menu syncs the result back. The close-GUI particle preview uses the same two numbers.

## Shared code (decided direction, 2026-11-14)

Goal: as much shared as possible, so Mr. Logger and Mr. Hunter are cheap to add. Planned layers:
- An **abstract farm block entity** over `MachineBaseBlockEntity`: fuel tank and fuel-slot handling, the buffer row and its
  insertion, field width and length, the wave timer and pacing, the range preview, the facing and ACTIVE blockstate
  handling, the automation handler, the Gate channels and the save and load of all of it.
- An **abstract farm menu** (fuel slot, buffer row, tabs, field buttons) and an **abstract farm screen** (the Home and
  Field layouts, the field-size control), so each machine only adds its own slots and extras (Farmer: seed reserve and
  crop logic; Shepherd: food slots, XP row, population cap; later Logger and Hunter).
- A shared farm **block** base for the facing and ACTIVE properties.

### Overlap found when reading the code (2026-11-14)

Mr. Farmer's block entity is about 990 lines and Mr. Shepherd's about 780. Both extend `MachineBaseBlockEntity` directly and
repeat the same machinery, much of it line for line:
- `getRange()` is identical in both (fuel tier to 1, 3, 5, 7 or 9, capped at tier 4), plus `getFacing`, `setActive`,
  `pacingSpeed`, `currentWaveStepTicks` and `fuelPerStep`, and the same "stop without enough fuel" gate at the top of the tick.
- The fuel tank factory and the item handler factory with the fluid-transfer-from-container logic (about 90 lines each)
  are the same code. The two copies have **drifted**: the Shepherd's is the newer one, generalized to take any tank (so it also
  serves the XP tank), while the Farmer's keeps a defensive multi-container fallback that the Shepherd's lacks. Merging them
  resolves that drift (the unified version should keep the fallback).
- The automation item handler (extract-only buffer, player-only fuel slot), `describeFace`, `describeFluidFace`,
  `getChannels` (fuel first, buffer last), `drops`, display name and `createMenu` are the same shape; only the slot ranges and
  channel names differ.
- The range preview (`startRangePreview`, the preview timer, particle count) exists in both, with different footprints.
- The two block classes (`MrFarmerBlock` 123 lines, `MrShepherdBlock` 146) differ by about 47 diff lines once the names are
  normalized.

What genuinely differs: the Farmer's wave-by-wave crop work, seed reserve and lights; the Shepherd's box scan of animals, item and
XP pickup, shearing, breeding, food slots, the XP tank and the population cap and cull.

Also noted: the Farmer walks the field in ring-by-ring or row-by-row waves from a single `range`, and the Shepherd scans a box
from the same `range`. Both have to be converted to a width and a length. See the open geometry questions below.

## Decisions (user, 2026-11-14)

- **Odd field sizes only**, 1 to 9 each way (a stepper step is 2 blocks), so a field can always be centered on the machine.
- **An unfueled machine does nothing.** The field size shown does not change with fuel: the displayed field stays what the
  player set. Getting away from fuel deciding the field size is a main goal of this overhaul.
- **Fuel use and speed effects stay exactly as they are** (fuel burned per step with real work, fuel speed paces the work).
  The fuel tier no longer has any effect on the field.
- **Population cap gets its own tab** on Mr. Shepherd (Home, Field, Population).

## Built (2026-11-14, not yet tested in game)

- `AbstractFarmBlock`, `AbstractFarmBlockEntity` (block/entity/custom/base), `AbstractFarmMenu`, `AbstractFarmScreen` and
  `FarmLayout` (screen package, pure constants shared by the menu and the screen). Mr. Farmer and Mr. Shepherd now extend them;
  the Farmer's block entity went from about 990 lines to about 765 and the Shepherd's from about 780 to about 580, with the
  block classes down to codec, block entity and block entity type.
- The field (`fieldWidth`, `fieldLength`, default 3 x 3, saved) lives on the base block entity, with `setFieldSize` (snaps to an
  odd 1 to 9), `stepFieldWidth` and `stepFieldLength`. `getRange()` is gone.
- Farmer geometry: horizontal facing works rows in front, `length` deep and `width` wide, centered; vertical facing works a
  `width` (X) by `length` (Z) rectangle centered under or over the machine, swept as concentric rings clipped to the rectangle.
- Shepherd geometry: horizontal facing covers the machine's own row through `length` ahead and `width` across; vertical facing
  uses the older offset box with width along X and length along Z.
- Screens: Home (field readout, fuel slot and gauge, output buffer; the Shepherd adds the feed row and an XP row above the fuel
  row) and Field (Width and Length steppers with hold-to-repeat, and the preview grid at 6 pixel cells inside a faint 9 x 9
  outline). The Shepherd's XP side strip is gone. Steppers are registered per tab, so the Population tab reuses them.
- Menu button ids: width and length 10 to 13, the Shepherd's cap 0 and 1 (all below the tab ids from 200).

## To check in game

- (Resolved 2026-11-14) The tabs are now the 24 pixel tabs the Innards Node uses, stacked flush with the panel's top, each marked with an initial (H, F, P, from lang keys so a translation can pick its own) and showing the full name when hovered. Three of them are 80 pixels, so they no longer hang below the panel. The helper (`renderSmallTabs`, `smallTabClickedAt`, `getStackedSmallTabArea`) is in `AbstractModScreen`, shared by any screen.
- Whether the Field tab layout reads well (label positions, grid size), and whether the XP row sits right above the fuel row.
- A vertically facing machine has no "sideways", so width is world X and length is world Z there; confirm that feels acceptable.
- The Shepherd's automation extract used to allow pulling the XP container slot out; the shared handler now only extracts from the output buffer (all container slots are player-only).
- **Mr. Shepherd's bottom face is an output only (user, 2026-11-14):** the XP tank (Knowledge Colloid) as a drain-only fluid view and the output buffer as an extract-only item view; nothing can be inserted there (no fuel, no feed). Every other face is as before. The Gate's xp channel stays, and the Gate face descriptions mirror the bottom face.
- **Mr. Farmer's bottom face is an output only (user, 2026-11-14):** the harvest buffer as an extract-only item view, and no fluid access at all (its only tank is the fuel tank, so nothing goes in). Other faces as before; the Gate channels (fuel in, harvest out) stay.
  the output buffer (all container slots are player-only).
- The default field is 3 x 3 and nothing migrates old saves.

## Fuel cost follows the work (user, 2026-11-14, built, untested)

Why: before this, the Farmer burned one fuel step per wave step with any work (a whole row, so width was free) and the Shepherd one
step per cycle whatever the field, so with fuel no longer setting the field the cheapest play was always the widest field.

- **Mr. Farmer:** pays per farmland cell actually worked in a step; a 3-cell row is one fuel step. A 3 x 3 field therefore costs what
  it did before, a wider field costs proportionally more, and an unplanted or unfarmable field costs nothing.
- **Mr. Shepherd (revised, user ruling):** pays per work, not per field area. Each kind of work that did something in a cycle (item pick-up, XP pick-up, shearing, growing babies, breeding, culling) costs a third of a fuel step, so a typical cycle of about three kinds costs one step, as a cycle with any work did before, and a busy one costs up to two. The 3 is `WORK_KINDS_PER_STEP`, my calibration, to tune in play.
- Both go through `burnFuel(steps)` on the shared block entity, which carries a fractional step over to the next burn and never burns
  more than the tank holds. The "enough fuel for one step" gate and the fuel speed pacing are unchanged.
- Fuel tier (`BiofuelProperties.tier`) now does nothing to the field, and nothing else uses it yet. It stays unused for now.
- **Rule per machine (user, 2026-11-14): Mr. Farmer and Mr. Logger pay per cell, Mr. Shepherd and Mr. Hunter pay per work.** Mr. Logger and Mr. Hunter are not built yet; when they are, follow this.
- Open: where Mr. Logger and Mr. Hunter sit in the stage and tier timeline, and whether Hunter uses a field at all.
  Mr. Logger and Mr. Hunter use the same per-work rule, and where they sit in the stage and tier timeline.

## Models and textures (2026-11-14)

- Textures go in `textures/block/farm_machine/<machine>/`, named `<machine>_front`, `_back`, `_left`, `_right`, `_top`. Left and
  right are as seen looking at the front. The machines share the simple machines' L-tier plate, the l1 light mount, the on and off
  light, and the l1 port ring and center (the bottom face), referenced in place from `simple_machine/`.
- **Mr. Farmer is built** (`FarmMachineModels`, generated into `models/block/mr_farmer.json` and `mr_farmer_on.json`, replacing the
  hand-authored models): the plate as a base cube, the machine's faces over it, the light mount on the front centered across with
  its top edge 4 pixels down (x 5 to 10, y 6 to 11), the light inside it (off, or lit and emissive when the machine runs), the port
  ring and center on the bottom. The model is authored with its front on the north face and the existing blockstate turns it to
  the facing. The item model now parents to the block model; the old flat icon, the old `mr_farmer.png` and `mr_farmer_on.png`
  textures and the old icon are no longer referenced.
- Mr. Shepherd still uses its hand-authored models until its textures exist; `FarmMachineModels` takes the machine name, so it is
  one call per state once they do.

## Mr. Logger decisions (user, 2026-11-16)

- **Detection: scan route.** Each cycle Logger scans its field for grown trees and fells them. No growth event (`BlockGrowFeatureEvent`
  is dropped), so existing forests work too.
- **Leaves: a toggle.** Clearing leaves is a player toggle, on by default (clear them). With it off, leaves are left for vanilla decay.
  Open: the user said "clearing and harvesting a toggle"; recorded as one toggle covering the leaf pass and what leaves drop
  (saplings, sticks, apples). Confirm whether harvesting is meant to be a separate toggle from clearing.
- **Saplings: same split as Mr. Farmer's carrots and potatoes.** Of the saplings a felled tree and its leaves drop, the greater half
  (rounded up) goes to the output buffer and the rest to the hidden reserve, which replanting draws from.
- **Planting: fill the whole field** as long as enough saplings are stored. No spacing rule. User testing with bonemeal showed
  single-sapling trees grow clustered or staggered and 2x2 trees (jungle, dark oak) also grow clustered, so neither is a problem.
- **Light: the status light like Mr. Farmer**, on the front, centered in both directions (mount x 5, y 5 on the 16-pixel front).
- **Field size: starts 3 x 3 like the others, maximum 9 x 9 like the others** (revised 2026-11-17; it was 15 x 15). The user is considering tier-ups for the farm machines alongside the processing machines, not decided, so field maximums may later grow with tier.
- **Fuel only, no tool slot.** Per cell, per the family rule above.
- **Output: items only,** no fluid output. Bottom face output-only like Mr. Farmer.
- **Personified** like the other two.
- **Blocked on: field geometry for all four machines.** The user has noticed problems with how fields are laid out and wants them worked
  out as a whole before Logger (or Hunter) is built. Details to come from the user.
- **Leaf toggle, clarified (2026-11-16):** gathering items (saplings, sticks, apples) is always on. The toggle only decides whether
  leaves get broken (harvested); it is not two toggles. This replaces the "Open" note above.

## Field geometry problems found by the user (2026-11-16, not yet fixed)

- **Vertical facing does not work for Mr. Farmer.** Every farm machine is meant to tend its field when turned up or down. Exact
  symptom still to be pinned down (code review notes: Farmer's vertical field is found by probing 1 to 5 blocks along the facing axis
  for the first farmland, with the crop plane above it, so farmland directly next to the machine puts the crop cell on the machine).
- **Vertical field distance depends on field size (Mr. Shepherd).** Its vertical box is centered `max(halfWidth, halfLength) + 1` blocks
  out, so a bigger field also moves away from the machine. Seen via the preview particles. (Mr. Farmer's vertical field distance is
  found by probing and does not use the size.)
- **Idea (user): a distance ticker on the Field tab** for the distance from the machine, with room for it. Thoughts recorded in the
  chat; nothing built.
- Field geometry for all four machines gets worked out as a whole before Mr. Logger or Mr. Hunter is built.

## Field distance (built 2026-11-16)

- Every farm machine has a **Distance** setting, 1 to 8 (default 1), a third stepper row on the Field tab under Width and Length
  (`AbstractFarmBlockEntity.fieldDistance`, saved, menu buttons 14 and 15).
- **Vertical facing:** distance is the number of blocks from the machine to the work layer, the block right above the ground (the
  crop cells for Mr. Farmer; the layer the animals stand on for Mr. Shepherd). 1 is the block touching the machine. It no longer
  depends on the field size (Shepherd's old `max(halfWidth, halfLength) + 1` offset is gone), and Mr. Farmer no longer searches 1 to
  5 blocks for farmland: the layer is exactly where the setting says. A Farmer facing UP therefore needs a distance of at least 2,
  since the farmland sits under its crop layer.
- **Horizontal facing:** distance is where the field starts. Farmer's first row is `distance` blocks out (was always 1). Shepherd's
  box starts `distance - 1` blocks out, so the default still includes the machine's own row.
- Fuel cost does not use the distance.
- Mr. Logger (later) will use the same setting, with the same maximums as the others (1 to 8); for it the distance is where the work starts.

## Farm machine tiers and modules (direction, 2026-11-17)

User decisions: the farm machines get a **Module tab** and use the **same Evolution Modules as the processing machines**; their
evolution **follows what the processing machines do** (in-place evolution state: tier, Overgrowth, hazard levels, the dedicated
Evolution slot, gradual progress from real work, the creeping progress overlay, the Upgrade Stick, the `EVOLUTION_STATE` item
component). Their stats become **configurable like the rest** (a `MachineStatKey` section each, family fallback, `StatConfig`).
New textures come later: reuse the shared parts and fill in the tier accents with the textures that exist now.

Not decided: which stats a tier changes, and whether the farm machines get hazard-gated block variants (Charred-style).

Build order agreed in chat: tiers and modules first, then Mr. Logger, then Mr. Hunter (needs a design pass), then playtest.

Plan (code, in order):
1. `AbstractFarmBlockEntity` moves from `MachineBaseBlockEntity` to `EvolvingMachineBlockEntity`, opts in with
   `usesEvolutionState()`, returns a `MachineStatKey`. Mr. Farmer and Mr. Shepherd get keys (and a `FARM` family so the two, and
   Logger and Hunter later, share a table with per-machine overrides).
2. Stats read through `SimpleMachineStats`/`StatConfig`: speed and fuel use reuse the existing tier tables; **max field size** and
   **max field distance** become per-tier stats, replacing `MAX_FIELD_SIZE` and `MAX_FIELD_DISTANCE`. Saved sizes clamp through the
   tier's maximum, so a machine that loses tier (module removed, config change) shrinks its field safely.
3. A Module tab in the shared farm menu and screen: the Evolution slot and the general Module slots (count from the stat table),
   following the processing machines' Module tab.
4. Gradual evolution progress from real work (Farmer: a step that worked farmland; Shepherd: a cycle that did work), the shared
   overlay renderer, Upgrade Stick support, the `EVOLUTION_STATE` component on the block items.
5. Placeholder tier accents on the existing shared parts; real textures later.

## Tiers and modules built (2026-11-17)

User decisions this session: all four machines share the same field maximums, **9 / 13 / 17 / 21** by default (9 x 9 is the standard
tier 1 field in other mods); **no HP** for now (the plain fuel gate stays); **no hazards** (no tolerances; if ever added they would
follow the processing machines); the tier and Overgrowth texture accents come later, using the shared parts.

Built for Mr. Farmer and Mr. Shepherd (Logger and Hunter will inherit it):
- `AbstractFarmBlockEntity` now extends `EvolvingMachineBlockEntity` (in-place evolution state, the Evolution slot, gradual progress,
  the end flourish, the `EVOLUTION_STATE` item component, the Upgrade Stick, which now lists both blocks as targets) and implements
  `IEvolvingMachine`, so the creeping progress overlay is registered for both block entities.
- **Stats:** new `FARM` machine family and keys `MR_FARMER`, `MR_SHEPHERD` (`MachineFamily`/`MachineStatKey` gained separate
  fuel/HP flags and a field flag, so the config offers `fuelUseMultiplier` but not `maxHealth`, and no hazard times, for them).
  Speed, fuel use, tank capacity (the fuel tank), Module slots and evolution times use the existing tier tables; the new per-tier tables
  are **`farm.fieldSize` {9, 13, 17, 21}** and **`farm.fieldDistance` {8, 12, 16, 20}** (my default for the distance, the user gave none),
  each overridable per family or machine. Overgrowth adds no field size or distance.
- **Field limits:** the width, length and distance clamp to the tier's maximums, including when a tier changes and when a world loads.
  The Field tab's grid scales its cells (54 pixels across) so the biggest field fits.
- **Speed and fuel:** the wave pace is fuel speed x tier speed x Work Speed Modules; fuel use per step gets the tier's multiplier. With the
  shared defaults (speed 1/2/4/8, fuel use 1/1.5/2.25/3.375) a higher tier works faster and spends more fuel per cell: the numbers are
  config and wait for playtesting.
- **Production for evolving:** Farmer, a wave step that worked farmland; Shepherd, a cycle that did work. Each adds its step time to the
  pending evolution. Work freezes during the flourish (one step per 10 ticks, 4 steps).
- **Module tab:** a third small tab (M) on every farm machine, after Home and Field and before a machine's own tabs (Shepherd's Population
  is now tab 3). It has the Evolution slot with its progress bar, the Module slots (count from the stat table) and the tier icon, at the
  same coordinates as the processing machines. The general Module slots accept **Work Speed Modules only** for now, since nothing else
  does anything on a farm machine yet (no Capacity, no Safety). Shift-click from the player's inventory only reaches the Home slots.
- Not done: the block-state tier/Overgrowth properties and their textures (accents later), Capacity Modules, Flesh Lab routes.

## Overgrowth plates and tier accents (built 2026-11-22)

User decision: Overgrowth uses the same plates the other machines use (`plate_o0` to `plate_o3`, from `l_plate`, `o1_plate`, `o2_plate`,
`o3_plate`, stage 0 to 3 from the Overgrowth level as for the processing machines). The tier accents use the shared parts that exist now:
the light mount `l1` to `l4` and the port ring `l1_port` to `l4_port`, nothing new drawn yet.
- `AbstractFarmBlock` has the `tier` and `overgrowth` block-state properties (mirrored from the block entity's evolution state).
- `FarmMachineModels.register(...)` replaced the per-state model build: a multipart blockstate (plate by stage, the machine's own faces,
  mount by tier, light off or lit, port center, port ring by tier), each part turned to the six-way facing, and an item model with the same
  tier and Overgrowth-stage overrides as the other machines (the item's look follows its `EVOLUTION_STATE` component).
- The old `block/mr_farmer(_on)` and `block/mr_shepherd(_on)` models are gone; the new parts are under `models/block/<machine>/`.
- Not tested in game. The Farmer and Shepherd faces still draw over the plate, so an Overgrowth plate shows only where the face
  textures are transparent.

## Input rows (built 2026-11-22)

User decision: the hidden seed reserve is gone. Every farm machine has a **visible input row** the player can use freely (put in and take
out); automation and the Gate may only fill it. The row holds what the machine works with: seeds (Mr. Farmer), feed (Mr. Shepherd),
saplings (Mr. Logger, later).
- **Slots per tier: 3 / 6 / 9 / 12** (up to three rows of four; `farm.inputSlots`, overridable per family or machine), the same for
  all three machines, so Shepherd's feed row went from four slots to three at tier 1. A tier adds the next slots on top: the first row sits
  level with the fuel gauge and later rows stack above it (x 97, y 44, 26, 8).
- The row is its own handler (`INPUT_INVENTORY` in `AbstractFarmBlockEntity`), sized by the tier and resized with the Module slots'
  routine (stacks in removed slots drop). The machine's main inventory keeps fixed indexes: Shepherd's feed slots moved out of it.
- **Mr. Farmer:** harvested seeds go to the row (merged into matching stacks); what does not fit goes to the output buffer, dropped if
  that is full. Replant takes the same crop's seed first, then a random seed from the row. Carrots and potatoes keep the half and half
  split. The row accepts only seeds that place a crop or a stem (torchflower and nether wart are out). There is no cap now, and the
  old reserve and its save data are gone (no old-world compatibility).
- **Shift-click** from the player's inventory goes only to the input row (a bucket no longer shift-clicks into the fuel slot).
- **Gate:** an input channel (fill only) between fuel and the output; `describeFace` is unchanged since every face routes the same.

## Mr. Logger built (2026-11-23)

Decisions this round (user): **any log in the field counts** (no natural-leaves check: a log structure in the field is the player's
own fault); a felling takes everything connected (reach and cap as proposed); **fuel for felling is a number of logs per fuel step,
adjustable** (`farm.logsPerFuelStep`, default 8); **it speeds up sapling growth** like Farmer does crops; **the leaf toggle lives on Home**.
Correction to the earlier record: "Logger produces light like Farmer" meant the **invisible Light blocks over the field** (saplings need
light to grow), not only the status light. Both are built.

- `MrLoggerBlock`/`MrLoggerBlockEntity` (extends `AbstractFarmBlockEntity`), `MrLoggerMenu`/`MrLoggerScreen`, `MR_LOGGER_BE`,
  `MR_LOGGER_MENU`, the Gate and capability registrations, the overlay renderer, the creative tab, the tags, `MachineStatKey.MR_LOGGER`
  (FARM family: the same tiers, 9/13/17/21 field, 3/6/9/12 input row, Module tab). Textures: `block/farm_machine/mr_logger/`; the light
  mount is centered both ways (x 5, y 5).
- **Work:** one row or ring of the field per step. For each cell, the first log in the column above it (up to 40 blocks) is a tree; every
  log connected to it (corners count) is felled, up to 256. The leaves within 5 blocks of a felled log are broken too when the toggle is
  on (up to 1024); with it off they decay as in vanilla and the drops are picked up. Everything it breaks goes to the output buffer
  except saplings: the greater half to the buffer, the rest to the input row (the same split as Farmer's carrots), whether broken or
  picked up. Pickup covers the field, a block wider, and as tall as a tree; never a player's own thrown items.
- **Planting:** every empty cell with ground a sapling survives on gets one, the species it just felled if the input row has it, else a
  random sapling from the row. The species comes from the log's name (`oak_log` to `oak_sapling`, mangrove to its propagule, and any mod
  wood named the same way). Saplings get extra random ticks from the fuel's heal rate (`GROWTH_ATTEMPTS_PER_HEAL`, shared with Farmer).
- **Fuel:** felling, one step per `logsPerFuelStep` logs; planting, one step per three cells planted (the other machines' baseline);
  breaking leaves and gathering are free. The input row takes saplings only.
- **Lights:** a minimal covering set of invisible Light blocks over the field, as Farmer. A tree grows through them because
  `minecraft:light` is added to the `replaceable_by_trees` block tag (generated at `data/minecraft/tags/block/`); the next sweep puts the
  light back where it is air.
- **Home tab:** a leaf button (a leaf block, crossed out while leaves are left alone) above the fuel row.
- Shared code moved into `AbstractFarmBlockEntity` for it: the field geometry (rows and rings), the Light blocks, item pickup with a
  routing hook, the output-or-drop rule, and the growth constant. Farmer and Shepherd use them unchanged.
- **Not done:** a crafting recipe (so it is reachable only from the creative tab for now; flagged, the machine recipes are yours to
  decide) and its place in the stage timeline. Untested in game.

## Recipes (2026-11-23)

User: Mr. Logger is buildable the same way as Mr. Farmer and Mr. Shepherd, and Mr. Hunter's recipe is decided with them.
- **Mr. Logger (built):** early implant `mr_logger_implant`: Carved Pumpkin, Iron Axe, 2 Dense Muscle, Proto Brain, sutured, injected
  with 100 mB Primitive Catalyst. The same shape as the other two; only the defining tool differs (Farmer: Iron Hoe, Shepherd: Shears).
- **Mr. Hunter (proposed, not built because the machine does not exist yet):** the same shape with an Iron Sword as the defining item.
  Needs confirming, along with whether combat automation should cost more than the other three (for example a second Proto Brain).

## Right-click behavior (built 2026-11-23)

All farm machines (`AbstractFarmBlock`): a fluid container the fuel tank cannot use (a refused fluid, nothing to take) now opens the GUI like a
bare hand instead of doing nothing; a usable one still fills or drains the fuel tank. A Module in hand (a general Module or an Evolution
Module) opens the GUI on the Module tab. The server's menu reads the requested tab off the block entity and the client's from the open
packet's extra data. The Mr. Logger recipe stays as built, the same implant as the other two (user, 2026-11-23).

## Auto-dispense (built 2026-11-23)

Every farm machine has the processing machines' auto-dispense toggle (on by default, the shared `autoDrainEnabled` flag and its click
packet) at x 77, y 7 on Home, between the "Field: W x L" readout and the input row. Every 5 seconds, fuel or no fuel, it pushes the output
buffer into the block below (an inventory, a duct or a Gate Port); Mr. Shepherd also pushes its Knowledge Colloid there. Mr. Logger's leaf
toggle now crosses itself out with the new `no_use_red_overlay` texture.

## Shared range preview (built 2026-11-23)

The in-world field preview is one effect in `AbstractFarmBlockEntity#tickPreview`, for all four machines (user's request): twice a second the
**outline** of the field is marked with particles, fading over the last few seconds after the GUI closes. Each machine only supplies the
shape: the default `getFieldOutline` takes the work layer's cells (kept even over no ground) and marks the ones with a missing neighbor
across the width or length, on the ground `getPreviewGround()` gives (any solid top; Mr. Logger's soil). Mr. Shepherd overrides the shape
because its box starts at its own row. Mr. Farmer's and Mr. Logger's swept-row preview is gone, so Farmer now shows the outline too.

**Revision (2026-11-23, same day):** the user tried the 3D box and preferred it to the flat outline, so the shared preview is now the **edges of
a box** drawn with single particles every half block (`getFieldBox`, default one block tall around the work layer's cells; Mr. Shepherd
overrides it with its real work area, which is taller). The edge-outline version above is replaced.

## Field height (built 2026-11-23)

User decisions: height is the vertical size of the work volume, counted **upward from the base work layer**, and **every valid work cell inside
it is worked** (stories happen naturally, no layer spacing); the per-tier maximums are **9 / 13 / 17 / 21** for now and may change after
playtesting; **for Mr. Logger it only affects the planting area** (its felling reach stays 40 blocks, so a tall tree is never missed for being
taller than the machine's height).
- A new per-tier stat `farm.fieldHeight` (overridable per family or machine); the machine's own setting is 1 up to the tier's tallest
  (`AbstractFarmBlockEntity.fieldHeight`, saved, menu buttons 16 and 17).
- **Defaults:** Farmer and Logger start at 1 (the one layer they worked before); Shepherd starts at 9 (the nine blocks it always reached).
- **Geometry (shared, in the base):** sideways facing scans each column for ground from the tolerance below the machine's plane up to the
  tolerance plus the height above it, and every ground block that is the top of its run is a work cell. Up or down facing takes each layer
  from the base work layer upward that has ground under its cells. Farmer's fuel is per farmland cell, so more stories cost more automatically.
- **Shepherd:** the pen runs from one block below its layer up to the height (this replaced the fixed 4 up and 4 down).
- **The preview box** is as tall as the height (Shepherd's is its real work area).
- **Field tab:** the square field display is gone. The readout (now "Field: W x L x H") moved here from Home, and the four steppers are in two
  columns: Width and Length on the left, Height and Distance on the right, with short labels ("W: 9") and the full name and the tier's maximum
  on hover.

## Shepherd height and Logger growth toggle (built 2026-11-23)

- **Shepherd's default height is 2** (its own layer and the one above), and its box now starts at its own layer instead of one block below it
  (the preview showed a block under the machine). The old 9 / one-below behavior is gone.
- **Mr. Logger: accelerated sapling growth is a toggle** (a bone meal button beside the leaf toggle on Home, on by default, crossed out in
  red when off), and while on it **costs fuel**: one fuel step per three saplings boosted, the same per-cell baseline as planting.
- **Open, Logger 2x2 planting** (user's idea: a tag marks the saplings that need a 2x2, e.g. dark oak; the machine plants those only as a
  full 2x2 of four when it has four saplings and the four cells are free, and never plants one alone). Assessed in chat, not built.

## Logger 2x2 planting (built 2026-11-23)

Checked first: the vanilla and NeoForge common tags have nothing for saplings that need a 2 x 2 (the only sapling tag is `minecraft:saplings`,
which lists them all), so there is our own item tag, **`dermicraft:saplings_2x2`**, with **dark oak only** for now (jungle and spruce grow
alone, so "not when not needed" keeps them out; add them to the tag to change that).
- A tagged species is planted only as a full 2 x 2: the cell is the **north-west corner** (the cells east and south of it complete the square,
  in world axes, so it does not depend on the machine's facing); all four must be cells of the field, empty, with ground the sapling survives
  on, and the input row must hold four of it. It plants all four at once (four cells for fuel). Otherwise that species is skipped at that cell,
  never planted alone, and another species is tried (the felled species is still preferred when it can be planted).
- Every other species goes in one per cell, as before. Saplings planted next to each other grow normally, and the growth boost already covers them.

## Logger leaf toggle revised (2026-11-25)
The leaf toggle no longer decides whether leaves are cleared: the leaves near a felled tree always come down. The toggle picks how. On: harvested like shears, so the leaf blocks drop. Off: broken by hand, so the normal leaf loot (saplings, sticks, apples). The button shows shears when on and oak leaves when off, with no red overlay (the overlay stays on the growth toggle). NBT key is now `harvestLeaves`.

## Mr. Hunter design pass (2026-11-27)
Decided with the user. Mr. Hunter is not built yet.

**Build in passes (user's plan):** (1) get it in the game with the base features working; (2) extras: weapon slot, bait; (3) troubleshooting passes.

**Pass 1 (base):**
- **Field:** a box like Shepherd's pen (width, length, height steppers, Shepherd's "starts at its own layer" rule, the shared preview). It targets mobs inside the box.
- **Targets:** hostile mobs only. No bosses. Never players or pets. Mobs Shepherd manages are not hostile, so they are excluded by that rule.
- **Kill method:** direct damage that just happens to any hostile mob in the field; no swing, no hit animation. Each hit costs one unit of fuel (per work, like Shepherd). It stops when fuel runs out. It produces no light. User flagged this as "may need further discussion".
- **Targeting:** no ring or row sweep. It picks mobs in the box nearest-first, one per work cycle.
- **Drops and XP:** the best method for normal drops and XP. Plan: damage dealt as a fake player's attack, so the kill credits as a player kill (loot, looting rules, player-only drops, XP). Drops are captured into the output buffer (overflow as the family already does); XP goes to a Shepherd-style XP tank.
- **Works without a weapon.** Damage per hit comes from the machine's stats (tier and modules).
- **Recipe:** Iron Sword version of the Logger recipe (Carved Pumpkin, Iron Sword, 2 Dense Muscle, Proto Brain, suture tool, 100 mB Primitive Catalyst). A second Proto Brain was proposed and is not confirmed.
- **No spawning of its own** in the normal design.

**Pass 2 (extras), to be discussed:**
- **Weapon slot:** optional. A better weapon hits harder and wears out. The machine must remain fully usable with it empty.
- **Bait:** a way to raise spawn rates. The user wants to talk this through before it is designed.
- **Interdiction module:** a module to work against endermen. Also to be discussed.

**Pass 3:** troubleshooting.

**Open:** where Hunter sits in the stage and tier timeline; the fuel-per-hit and damage-per-hit numbers; whether the fuel-optional/HP pattern applies; fake-player setup details (damage invulnerability frames, capturing drops and XP for these kills).

## Mr. Hunter pass 1 built (2026-11-27)
Built from the decisions above. Not tested in game yet.
- **Files:** `MrHunterBlock`, `MrHunterBlockEntity`, `MrHunterMenu`, `MrHunterScreen`, `HunterKillEvents`; registered everywhere the Logger is (block, block entity, menu, capabilities, renderer, creative tab, item looks, blockstate datagen, three block tags, recipe `mr_hunter_implant`, lang). Placeholder textures are in `farm_machine/mr_hunter/`; the light mount uses the shared `FRONT` layout (x5, y6), to be moved when the final front texture says otherwise.
- **Field:** a box, shared with Shepherd: the pen volume moved up into `AbstractFarmBlockEntity#getVolumeBox`, and both machines use it. Default height 3 (a mob up to an enderman's height).
- **Work:** each cycle, collect loose loot in the box (overflow), then find hostile mobs (`net.minecraft.world.entity.monster.Enemy`, alive, hittable, not a player, not in `dermicraft:hunter_ignores`) nearest first and hit up to `hunterHitsPerCycle` of them once each. Each hit costs `hunterFuelStepsPerHit` fuel steps (the machine stops mid-cycle if fuel runs out). The cycle pace is the farm's usual (fuel speed x tier x Work Speed modules).
- **The hit:** `hurt(playerAttack(fakePlayer), damage)` with the mob's invulnerability time cleared. The fake player (`[Mr. Hunter]`) stands on the machine, so knockback points away from it. Because it is a player attack the kill is a player kill: the normal loot table, player-only drops and XP.
- **Loot and XP:** `HunterKillEvents` marks the struck mob for the duration of the call; `LivingDropsEvent` (lowest priority) moves the drops to the output buffer (overflow spills at the mob), and `LivingExperienceDropEvent` zeroes the orbs and fills the Knowledge Colloid tank (1 XP = 1 mB); XP that does not fit becomes orbs at the mob.
- **Ignored mobs (`dermicraft:hunter_ignores`):** `c:bosses` (Ender Dragon, Wither) and the Warden. Anything added to the tag (or a datapack) is left alone.
- **No input row:** `MachineStatKey` has a new `hasInputRow` flag (false for Hunter), so Hunter's input slots are 0 and its config section has no `inputSlots` key. Turn it on when pass 2 adds the weapon or bait slots.
- **Stats (config, `farm` section, defaults):** `hunterDamage` {8, 12, 16, 24} half hearts per tier (a 20 HP zombie, creeper or skeleton falls in 3, 2, 2, 1 hits); `hunterHitsPerCycle` {1, 2, 3, 4}; `hunterFuelStepsPerHit` 1. Overgrowth adds to damage and hits like any numeric stat. Field size, distance, height, tanks, module slots, speed and fuel use come from the shared FARM family tables (its own `machines.mr_hunter` section overrides any of them).
- **Rough numbers:** at Crude Slurry speed a cycle is 2 s, so a tier 1 Hunter kills a 20 HP mob in about 6 s for 3 fuel steps; tier 4 hits four mobs a cycle and one-shots most.
- **Light:** none.

### Mr. Hunter model adjustments (2026-11-27)
- Light mount moved to `HUNTER_FRONT`: 1 pixel from the right edge and 3 from the top (x 9 to 14, y 7 to 12 as the player sees the face, origin lower left); the light sits centered in it.
- New **glow pixel**: one pixel of the front texture, 1 pixel up from the bottom and 5 in from the right edge (x 10, y 1), glows while the machine is lit, like the light. It is a second, emissive copy of that exact pixel of `mr_hunter_front` drawn over the face (model `block/mr_hunter/glow`, shown only in the `active` state), so it looks identical by day and stays bright in the dark. It is a reusable option: `FarmMachineModels.register(..., GlowPixel, ...)` and `PartModels#buildGlowPixel`. If the pixel moves in the final texture, change `HUNTER_GLOW`.
- Light mount lowered one pixel (same day): now 4 pixels from the top, still 1 from the right edge (x 9 to 14, y 6 to 11). The glow pixel did not move.
- **Tier accent ("scar"), same day:** `mr_hunter_scar_l1` to `l4` (16 x 16, at 0,0) lie over the whole front face, one per tier. They sit just above the machine's own faces (0.0375 off the face, between the faces' 0.025 and the mount's 0.05) so they never fight the face, and below the light mount and light. They are in the blockstate by tier and in each item model. `FarmMachineModels.register` takes an optional accent name for any farm machine (pass "scar" or another name; textures are `<machine>_<accent>_l<tier>` in the machine's folder).

## Later ideas for Mr. Hunter (2026-11-28)
- A module that prevents creeper explosions when a creeper is damaged in the field. (Noted by the user for later; belongs with the pass 2 extras next to the bait and the enderman interdiction module. Not designed yet.)

## Mr. Hunter pass 2 design: weapon and bait (2026-11-28)
Decided with the user. Not built yet.

**Weapon (the assistant's proposal, accepted to try and adjust after play):**
- One dedicated weapon slot on Home, always present, not tier-scaled. The weapon goes in the fake player's main hand, so vanilla loot rules see it (Looting works with no special code, and anything reading the killing weapon sees it).
- The machine's tier damage stays as the floor; the weapon adds its own attack damage on top, with Sharpness, Smite and Bane applying to that added damage. No weapon: unchanged.
- Allowed items come from a tag, `dermicraft:hunter_weapons`, defaulting to swords and axes.
- Durability: each hit wears the weapon; at 1 durability left it stays in the slot and stops adding damage instead of breaking.
- Fire Aspect, Knockback and Mending are not handled in pass 2 (they are not free the way Looting is).
- Open: whether a Sunder is allowed in the tag (its decapitation roll would fire on Hunter kills, a tie to the head recipes but a power jump).

**Bait (option 2: the bait picks the species):**
- A data map entry maps an item to a mob type and an items-per-spawn count. The machine spawns that mob in its box with the natural spawn rules (dark box, valid floor), so datapacks can add entries. Example entries: rotten flesh to zombie, bone to skeleton, gunpowder to creeper, ender pearl to enderman (final list still to be chosen).
- **Items per spawn is a config number per bait, each defaulting to 1.** The user does not want to change drops to stop break-even bait: drops stay vanilla-like, so gunpowder from a creeper stays as it is for now.
- **Bait slots are the input row** (the slots where the other machines hold seeds, saplings and feed): the tier-scaled 3, 6, 9, 12. This flips Hunter's `hasInputRow` to true.
- **Mob numbers are controlled by a Population tab** like Mr. Shepherd's, with its own rules for Hunter instead of a fixed per-tier cap. How the rules work (per species or total, what the maximum scales with) is still open.
- Open: fuel per spawn.

**Retaliation:** hit mobs keep their grudge by default (a mob hit by the fake player chases it, and the fake player stands on the machine). The user wants a **creeper module** that stops a creeper's explosion in the field *and* clears the struck mob's "who hurt me" data. That module is the answer to a creeper walking to the machine and igniting; no global clearing is done for other mobs.

**Still open from the first set of questions:** Sunder in the weapon tag; fuel per spawn; the Population tab's rules.

**Standing note:** before the farming machine overhaul is considered done, audit that everything the user wants to be configurable is configurable (every new number, per machine).

### Mr. Hunter pass 2: more decisions (2026-11-28, later)
- **Population tab rule:** the cap counts **all hostile mobs in the field**, by how many exist and not by how they came to exist (natural spawns count). It **scales with the tier** (a config table like the other stats).
- **Sunder and Shatter go in the `dermicraft:hunter_weapons` tag** to try.
- **What the code says about wear (checked 2026-11-28):**
  - The gadget body is safe. Gadget HP (the stack's damage value) only changes when the gadget is dropped (`GadgetEvents`); Sunder's hit wears the *chain* and Shatter's combat hook wears the *head*, and nothing in an attack calls `hurtAndBreak` on the body.
  - Shatter's wear runs on `LivingDamageEvent.Post` and reads the damage source's weapon, so it works with the weapon in the fake player's hand.
  - Sunder's wear and its bleed and ignite rolls live in `SunderItem#hurtEnemy`, which only runs on a real attack, not on a direct `hurt`. Hunter must call `stack.hurtEnemy(target, fakePlayer)` after a hit or Sunder's chain would never wear and its on-hit effects would never fire. (Its decapitation and loot and XP bonuses already work: they are drop events that read the source's weapon.)
  - Both parts **break outright and vanish** at max damage (`wearChain`, `wearHead`); they do not stop at 1 like the sword and axe rule. A guard that skips the weapon when its part has one hit left is proposed, not decided.
- **Fuel per baited spawn:** configurable, one fuel unit (step) per spawn by default (user, 2026-11-28).
- **Part guard (Sunder and Shatter): one code path.** Both gadgets expose the mounted part the same way (`SunderItem.mountedChain` and `ShatterItem.mountedHead`, both public static, both returning `HeldItemData`) and both wear it by 1 per hit, so one helper serves both: pick the accessor by item type, then the same check (the part has no more than one hit left means the weapon is skipped for that hit, and the part keeps its last point). No second copy of the logic is needed, so it is not deferred to the gadget overhaul. A gadget with no part mounted just works at tier damage plus its own base attack.

## Mr. Hunter: Gate modules and the Amnesia module (2026-11-28, design only)
Decided with the user (not built):
- **Three Gate modules: Overworld Gate, Nether Gate, End Gate.** Each blocks natural spawns of mobs outside its dimension's pool in the Hunter's box and allows that pool's mobs to be spawned (bait) in any dimension. Endermen are never blocked by any Gate (they spawn naturally in all three). The Overworld Gate is also meant for mods that add dimensions. A Gate does nothing used alone in its own home dimension.
- **Pools:** two or three tags (editable by datapacks): Nether pool (ghast, zombified piglin, magma cube, piglin, piglin brute, hoglin, blaze, wither skeleton), End pool (shulker, endermite), Overworld pool (the usual overworld monsters). Nature in vanilla only picks from the current dimension's spawn list, so Gate mobs are **bait-only** (no free spawns); the Gate unlocks their baits.
- **Zombification fix:** mobs that zombify outside the Nether (piglins, hoglins) are spawned immune to it.
- **Amnesia module (replaces the "creeper module" idea):** clears the "who hurt me" data of every mob the Hunter hits, and stops a creeper's explosion when it is damaged in the field. It affects all mobs, so ranged mobs (skeletons, blazes, ghasts) stop retaliating, and it may be useful outside Hunter later.
- **Progression:** the baits and the Gate recipes are dimension-gated, so a dimension's drops (blaze rods, ghast tears, magma cream, wither skulls, shulker shells) still need that dimension's materials to unlock. Recipes and the exact bait list are still to be decided.
- **Open:** whether Gates are inclusive or exclusive (the assistant recommends exclusive, with the union of installed Gates).
- **Gates are exclusive (user, 2026-11-28):** with Gates installed, only the union of the installed Gates' pools (plus endermen) spawns naturally in the box; with no Gate nothing changes. Only natural spawns are blocked (spawner blocks, spawn eggs and the machine's own bait spawns still work). A Gate alone in its home dimension has nothing to block and unlocks nothing new; home-dimension baits need no Gate; a foreign Gate unlocks that dimension's baits. Installing a Gate plus the Overworld Gate in the Overworld allows both pools.

### Mr. Hunter pass 2a built (2026-11-28)

Weapon slot, bait, Population tab and config are in; Gates and Amnesia (pass 2b) are not. Compiles and datagen ran; untested in game.

- **Weapon slot** (Home tab, above the XP slot): items in tag `dermicraft:hunter_weapons` (swords, axes, Sunder, Shatter). The weapon sits in the fake player's hand for each hit; its attack-damage modifiers add to the tier's damage, then enchantments (Sharpness, Smite, Bane) apply. An ordinary weapon is worn by `hunterWeaponWearPerHit` (default 1) and is not used once 1 durability is left. Sunder gets a real `hurtEnemy` (bleed, ignite, chain wear); Shatter wears from its existing combat event. Both stop being used when their part has 1 point left. One shared helper, `util/HunterWeapons`, covers all of it.
- **Bait** (the input row, 3/6/9/12 slots by tier): data map `dermicraft:hunter_bait` (item -> `mob`, optional `mobs` per spawn event, `items` used per event, `fuel_steps` per event; all default 1). Starting list: rotten flesh -> zombie, bone -> skeleton, spider eye -> spider, slime ball -> slime. One spawn a cycle, only by the natural spawn rules (spawner-type check, so a zombie needs the dark the machine does not light), items and fuel spent only when a mob really appears. No config numbers for spawning: all three costs live in the data map (changed 2026-11-28). A batch clamps to the room the Population cap leaves; items and fuel are spent once, in full, if at least one mob appears.
- **Population tab**: the cap counts every hostile mob in the field however it got there. Player sets it 0 to the tier's ceiling (`hunterPopulationCap`, default 4/8/12/16, Overgrowth adds); a new machine starts at 4.
- Not done yet: zombification immunity (needs Nether baits), Gates, Amnesia, enderman interdiction, recipes for any of them.

## Mr. Hunter Gate behavior built (2026-11-29)

Compiles and datagen ran; untested in game.

- **Slots:** Hunter's general Module slots now take Gate modules as well as Work Speed Modules (`AbstractFarmBlockEntity#isModuleItemValid`, overridden by Hunter). The Gate Module Frame is a crafting item and fits no slot.
- **Pools (entity-type tags, datapack-editable):** `dermicraft:hunter_pool/overworld` (zombie, zombie villager, husk, drowned, skeleton, stray, bogged, spider, cave spider, creeper, witch, slime, phantom, silverfish), `hunter_pool/nether` (ghast, zombified piglin, magma cube, piglin, piglin brute, hoglin, blaze, wither skeleton), `hunter_pool/end` (shulker, endermite), and `hunter_gate_always_allowed` (enderman). Item tag `module/gate` holds the three Gate Modules.
- **Natural spawn veto:** `HunterGateEvents` keeps the loaded Hunters per dimension and cancels `FinalizeSpawnEvent` for NATURAL spawns of hostile (`Enemy`) mobs inside a Gated Hunter's box unless the type is in an installed Gate's pool or always allowed. Passive mobs and every other spawn type (spawner, egg, structure, patrol, the Hunter's own bait) are untouched. A Gated Hunter vetoes even without fuel.
- **Bait gating:** a bait is used only if its mob is in the pool of the dimension the Hunter stands in, or in an installed Gate's pool, or always allowed. Modded dimensions have no home pool, so their baits need the Overworld Gate (with the pool tag extended by a datapack).
- **Zombification:** baited piglins and hoglins are spawned immune to it.
- **Not done:** the Amnesia module, enderman interdiction, the foreign baits (gunpowder, ender pearl, ghast, blaze), and every recipe (Gate Module Frame, the three Gates, the baits).

## Mr. Hunter bait list (2026-11-29)

Starting list, one item per mob (the data map is keyed by item): rotten flesh -> zombie, bone -> skeleton, spider eye -> spider, slime ball -> slime, gunpowder -> creeper, phantom membrane -> phantom, fermented spider eye -> witch, gold nugget -> zombified piglin, gold ingot -> piglin, **golden sword -> piglin brute**, crimson fungus -> hoglin, magma cream -> magma cube, wither skeleton skull -> wither skeleton, shulker shell -> shulker, **ender pearl -> enderman**. **No bait for the endermite** (user's choice), nor for variants without an item of their own (husk, drowned, stray, zombie villager, bogged, cave spider, silverfish). Still to add with the Amnesia module: blaze rod -> blaze, ghast tear -> ghast. Notes: a ghast (4x4x4) needs the box raised above the default 3 tall and passes its spawn rule only about 1 in 20 per attempt; the phantom bait is unverified against the spawner-style placement check; every bait uses the default numbers (1 mob, 1 item, 1 fuel step) so far, `fuel_steps` for the rare ones is still open.

## Mr. Hunter Enderdiction Module built (2026-11-30)

Replaces the "interdiction module" idea. Compiles and datagen ran; untested in game, and it has no item model/texture yet.

- **Effect (user: teleport lock plus no block pickup):** inside the box of a Hunter with the module installed, a mob in the entity-type tag `dermicraft:enderdiction_affected` (enderman, shulker) cannot teleport and cannot grief. Verified in the real NeoForge 21.1.228 sources: `EnderMan#teleport` and `Shulker#teleportSomewhere` both call `EventHooks.onEnderTeleport` (a cancellable `EntityTeleportEvent.EnderEntity`) and honor a cancel; both of the enderman's block-take and block-place goals ask `EventHooks.canEntityGrief` (`EntityMobGriefingEvent`) first.
- **Tag-driven:** a data pack can add a modded mob, if its teleport fires the same event and/or it asks the griefing event.
- **Details:** `HunterEnderdictionEvents`, `MrHunterBlockEntity#enderdicts/hasEnderdiction`, item `enderdiction_module` (tag `module/enderdiction`, fits Hunter's general Module slots), works without fuel like the Gates. A mob is held by its own position being inside the box. The griefing event is also the one a creeper's block damage asks, so the Amnesia module can reuse that route.
- **Not done:** the item texture/model, the recipe.

## Rename: Stealth Module is now the Amnesia Module (2026-12-02)

- **Amnesia Module** (user's choice): mobs forget they were hit (clears "who hurt me", the target it caused, anger and the matching brain memories, on every kind of mob). "Stealth Module" is kept free for a possible armor-suit module; Amnesia may also get a purpose on the suits later. Not built yet.
- **A separate anti-explosion module** is wanted too (name still open): protects terrain from creepers, ghasts and other terrain-damaging mobs, for every mob. A powerful, expensive item; its recipe waits.
- Verified in the NeoForge sources: a ghast has no hit-retaliation goal (it only targets real players), so Amnesia does not change a ghast; fireballs and creeper explosions are stopped by the explosion/griefing events instead.

## Amnesia, EP and module fuel: decisions (2026-12-02, design only)

- **Amnesia Module:** the effect covers whatever the *host* is responsible for: mobs the host hits forget it (clears who-hurt-me, the target it caused, anger, matching brain memories). Each host says who "the host" is when it hits something (Hunter: its fake player; a gadget: its wielder; a suit: its wearer), so a suit can use it later. Mobs aimed at other real players are not touched. Loot attribution fields (last hurt by player) must not be cleared, or player-only drops and XP would be lost.
- **Module fuel in a data map:** one data map for any module with `per_event` (fuel steps, default 0) and `per_second` (reserved, default 0, unused until a module needs an always-on cost). The cost is paid when the module acts; with too little fuel the module simply does not act. The host decides what "fuel" is (machines: fuel steps; gadgets: their tank; suits: later). Gate and Enderdiction modules are on the same map (0 for now). Amnesia: per mob hit wiped. EP: per prevented event.
- **EW (Environmental Ward) Module:** late-game, expensive; item name shows "EP", the full name on Shift. One `ModuleKind` with named protections that a host declares support for: `EXPLOSION` (explosions caused by mobs inside the host's area, cancelled WHOLE at `ExplosionEvent.Start`; nothing is salvaged: the creeper just vanishes, no loot), `MOB_GRIEF` (every mob, through `EntityMobGriefingEvent`), `FARMLAND_TRAMPLE` (`BlockEvent.FarmlandTrampleEvent`, mainly for Mr. Farmer). More protections, and later single-protection modules, are one enum entry plus a handler. Covers explosions centered in the area OR started by a mob inside it. Player-caused explosions (TNT) are not covered by default (a separate protection if ever wanted). Enderdiction keeps its own no-pickup (EP's grief protection overlaps harmlessly).
- **Wither (verified in the NeoForge sources):** no dedicated event. The Wither's spawn blast is `explode(WitherBoss, radius 7)`, its skull blasts are `explode(WitherSkull, radius 1)` owned by the Wither, and its block breaking asks `EntityMobGriefingEvent` first. All are mob explosions or mob grief, so EP covers them with the ordinary protections; a Wither-only protection would key on the explosion's source entity type (`EntityType.WITHER` / `WITHER_SKULL`, or the skull's owner via `getIndirectSourceEntity()`).

## Amnesia/EP: hosts and a later idea (2026-12-02, design only; waiting for textures)

- **EP hosts:** all four farm machines (Mr. Farmer, Mr. Shepherd, Mr. Logger, Mr. Hunter) can carry the EP Module, each as an area host over its own field (`IAreaModuleHost` implemented once in `AbstractFarmBlockEntity`, using its field/volume box). Each declares which protections it enforces.
- **Amnesia hosts:** Mr. Hunter only for now; other hosts (gadget wielders, suits) later through the host-defined attacker.
- **Later idea (not for now): per-damage protection modules.** One module per type of damage (explosion, mob grief, farmland trample, Wither, ...) which the player crafts together to make the EP Module. This includes a separate Wither protection module. The named-protection design is meant to make this easy: each single-protection module would just grant one protection.
  - **Amnesia exclusion tag (user, 2026-12-03):** Amnesia does not affect bosses or the Warden. Implemented as an entity type tag (working name `dermicraft:amnesia_immune`), seeded with Ender Dragon, Wither, Elder Guardian and Warden, and checked before any memory wipe. Being a tag, other mobs can be added later without code. An immune mob hit by the host keeps its target and retaliates normally, and costs no fuel.
  - **Wither is its own protection (user, 2026-12-03):** the regular Explosion protection does NOT cover the Wither. So the Wither module must be a separate protection that covers the Wither's explosions (spawn blast, skull blasts) and, when we get there, its block-breaking. Implication for the build: `EXPLOSION` must skip explosions whose source is a `WITHER` / `WITHER_SKULL` (or whose indirect source is a Wither), and a `WITHER` protection handles those instead. For now, while only the combined EP Module exists, EP grants both.
- **Build order when told to go:** module fuel data map (Gates and Enderdiction included, at 0), then Amnesia, then EP and its protections. Item models need the user's textures; recipes stay open.
- **Status:** HOLD. No code until the user gives the word (they are making the textures first).

## Idea for later: Mr. Butcher and a non-lethal Mr. Shepherd (2026-12-07, discussion only, nothing decided)
Summary from the user: passive mobs give things without being killed: milk from cows, wool from sheep, mushroom stew from mooshrooms. The idea is a new **Mr. Butcher** block that takes over what Mr. Shepherd does today (basically a name and texture change), while **Mr. Shepherd becomes the machine that harvests from mobs that are not killed** to get the items from them.
- To discuss when the user opens it: which mobs and items count (milk with a bucket, wool via shears, mooshroom stew with a bowl, others such as honey, scutes, ink, ...), what each harvest consumes (tools, containers, fuel), cooldowns so a mob cannot be farmed faster than vanilla, how this interacts with Population and baits, whether Butcher keeps the current drop and lethal-hit logic unchanged, and the effect on the existing Shepherd recipe, notes and memory naming.
- Needs the same checklist as a new farm machine (block, block entity on the farm base, menu, screen, registration, capabilities per block entity type).

### Explosion protection scope (2026-12-07, agreed)
- **Explosion** matches an explosion whose **center is inside the host's area** and whose source or indirect source is a mob. A ghast hovering outside the box that fires into it is covered; the ghast fireball is an ordinary `level.explode`, so cancelling at `ExplosionEvent.Start` stops the block damage, the fire and the entity damage and knockback.
- **Mob Grief** only governs block changes (through `EntityMobGriefingEvent`); on its own it would not stop a ghast fireball hurting or igniting entities. A host with both gets full coverage.
- **Wither** keeps its own protection; Wither-owned explosions (spawn blast, skulls) are excluded from Explosion.
- **Blaze fireballs** are not explosions, so Explosion never sees them. Verified in the sources: `SmallFireball` only places a fire block on a hit block, gated by the grief rule for a mob owner, so **Mob Grief covers them** (fire placement). Their direct damage and ignition of entities is covered by neither.

### Fire protection (2026-12-07, agreed, design only)
A new single-protection Ward module, **Fire**, joining Explosion, Mob Grief, Farmland Trample and Wither (EP grants it too, which raises the EP Module's cost, wanted at this point). Reason for a separate module: many players will not know Mob Grief is what stops mobs setting fires, so Fire is the intuitive protection for it.
- **Fireballs (both kinds):** a mob-owned `SmallFireball` or `LargeFireball` landing inside the host's area is cancelled at `ProjectileImpactEvent` and the fireball is discarded: no entity damage, no ignition, no fire block. Ghast fireballs are already stopped by Explosion; Fire covers them too.
- **Lightning:** lightning not caused by a player (`LightningBolt` cause) is cancelled in the area; channeling by a player counts as player-caused.
- **Sweep (the user chose this):** vanilla has no event for fire spread, lava ignition or ignition in general (`FireBlock` has no hook), so while the host has the module it periodically scans its area and removes fire blocks. Cheap: scan every 10-20 ticks, or only when something changed.
- **Player exemption:** a fire lit by hand (flint and steel or a fire charge, seen at `PlayerInteractEvent.RightClickBlock`, position remembered for a few ticks) is allowed; anything it spreads to is removed.
- **Fuel:** per event, meaning each fire block removed or fireball cancelled (module fuel data map).
- **Notes/risks:** the sweep acts after fire appears, so it may flicker and could burn one block first; natural Nether fire in the area is removed too (accepted); mostly valuable to Mr. Logger and Mr. Farmer; overlaps Mob Grief for Blaze fire placement, harmless.
- Hosts: all four farm machines, like the rest of Ward.

### Rename and basic items (2026-12-09)
- **Environmental Protection (EP) is now Environmental Ward (EW)** to match the Ward family naming. Older notes above that say "EP" mean this module; the hover/Shift tooltip idea becomes "EW" with the full name on Shift.
- **Basic items built** (plain `Item`s, no behavior, tags or recipes yet) to check the textures: Amnesia Module (Control frame, `icons/amnesia`), and on the Ward frame: Explosion, Mob Grief, Farmland Trample, Wither, Fire, Environmental Ward (icons `explosion`, `mob_grief`, `farmland_trample`, `wither`, `fire`, `environmental_ward`). Ids `amnesia_module`, `<name>_ward_module`. All in the Dermicraft creative tab after the Enderdiction Module.
- Still on hold: the module fuel data map, Amnesia and Ward behavior, `ModuleKind`s and tags, recipes.

### Ward modules are data-driven (2026-12-13, agreed, design only)
- **Java defines the protections:** an enum `WardProtection` (EXPLOSION, MOB_GRIEF, FARMLAND_TRAMPLE, WITHER, FIRE), each with its own event handler. A new protection needs code; nothing else does.
- **A data map attaches protections to items:** `ward_module` (item data map), one entry per Ward item with a **list of protection names**, e.g. `"protections": ["explosion", "fire"]`. The user first proposed a Boolean per damage type; a list was chosen instead because a new protection is then only a new enum value and handler, with no change to the record, codec or data files.
- **Environmental Ward is not special-cased:** it is just the item whose entry lists every protection. A combo item (e.g. Explosion + Wither) is one data entry, no code. The later "craft the singles into Environmental Ward" idea is a recipe plus a data entry.
- **Stacking:** the union of what the installed modules grant; no stacking math.
- **Hosts** still declare in Java which protections they enforce (all four farm machines; Farmer enforces trample, etc.). A module granting a protection the host does not enforce is harmless.
- **Tag stays:** the `ModuleKind.WARD` item tag still says the item is a Ward module (slot validation, consistent with the other kinds); the data map says what it does. The fuel cost stays in the separate module fuel data map (Ward modules are entries there), not in the Ward map.
- **Amnesia and Enderdiction** need no protections map (one effect each); only the fuel map applies.
- **Build order when told to go:** module fuel data map, then Ward (kind, tag, data map, handlers, farm hosts), then Amnesia.

### BUILT 2026-12-13: module fuel map, Ward Modules, Amnesia (compiles, `runData` clean, UNTESTED in game)
- **Module fuel map:** `module_fuel` item data map, record `ModuleFuelProperties(per_event)` (required field, so the 0 shows in the file). `IModuleHost` gained `spendModuleFuel(float)` (default: no fuel, free), `trySpendModuleFuel(ItemStack)` and `trySpendModuleFuel(ModuleKind)` (sum of installed modules of the kind). Farm machines pay from their fuel tank via `burnFuel` (and cannot pay with less than one step of fuel). Gates and Enderdiction now pay through it (0 = unchanged behavior; a Hunter that cannot pay lets the spawn/teleport through). `per_second` was NOT added (nothing uses it); it can be added later as an optional field.
- **Ward:** `WardProtection` enum (EXPLOSION, MOB_GRIEF, FARMLAND_TRAMPLE, WITHER, FIRE), `ward_module` data map (list of names, `WardModuleProperties`), `ModuleKind.WARD` + `module/ward` tag over the six Ward items. `IModuleHost.grantsProtection/tryUseProtection` (union; the first installed module granting it that can pay, pays). All four farm machines support WARD; `AbstractFarmBlockEntity` now implements `IAreaModuleHost` over a cached copy of the preview box (`getFieldBox`, refreshed every 40 ticks; Hunter keeps its exact box).
- **Handlers (`WardEvents`):** `ExplosionEvent.Start` (centre inside the area; Wither or Wither-skull source -> WITHER, else a mob source/indirect mob -> EXPLOSION; cancelled whole); `EntityMobGriefingEvent` (Wither asks WITHER, any other mob MOB_GRIEF); `BlockEvent.FarmlandTrampleEvent`; `ProjectileImpactEvent` (mob-owned Small/Large fireballs cancelled and discarded) and `EntityJoinLevelEvent` (lightning with no player cause) for FIRE; `RightClickBlock` with flint and steel or a fire charge records a hand-lit spot. The Fire sweep runs in `AbstractFarmBlockEntity.tick` every 10 ticks (also unfueled): removes `BaseFireBlock`s in the area except hand-lit spots (saved with the machine), paying per block.
- **Amnesia:** `ModuleKind.AMNESIA` + `module/amnesia` tag, Hunter supports it; after each Hunter hit on a mob that survives and is not on the `amnesia_immune` entity tag (Ender Dragon, Wither, Elder Guardian, Warden), it pays 0.5 fuel steps and `Amnesia.forget` clears last-hurt-by-mob, a target/anger aimed at the Hunter's fake player, and the brain memories (attack target, angry at, hurt by). Last-hurt-by-player is untouched (loot/XP).
- **Starting numbers (all in the `module_fuel` data map, tune there):** every Ward Module, Gate and Enderdiction at 0; Amnesia 0.5. Ward stays 0 on purpose: the Mob Grief check is asked on every mob's grief check, so any cost there would drain fuel on checks rather than real prevention; a nonzero cost for the others is a pure data change but Environmental Ward would then be cheaper or dearer than the single modules, so set them together.
- **Known gaps / to verify in game:** Mob Grief also stops anything else that asks the grief check (check that sheep still regrow wool by eating grass in Mr. Shepherd's pen); Fire's lightning cancel removes the bolt entirely (no visual); hand-lit fire spreading is removed (intended); no recipes, no tooltips (the "EW" hover name is not built), no per-protection icons beyond the item models; Amnesia does not stop a mob's pack (e.g. zombified piglins that were alerted by the hit) from already having been angered.

### In-game results (2026-12-13)
- **Fire, Amnesia: confirmed working.** Mob Grief with sheep: sheep still graze and regrow wool, but the grass is eaten and regrows immediately; accepted as fine.
- **Farmland Trample: fixed.** It first did nothing. The event covers any trampler (players included), so the cause was the area test: it only checked the farmland block center, and a farm machine box starts at the work (crop) layer, one block above the farmland. The handler now treats the farmland, the block above it, and the trampler position as inside the area. **Watch for the same edge problem in any other Ward check that tests a single point against a host area** (Explosion uses the blast center, Mob Grief the mob position, lightning the bolt position); if one fails near a field edge, test more than one point.

### Ward tooltips and the Trample rename (2026-12-13)
- **No "EW" short label.** Instead every Ward Module has a tooltip listing the protections it grants ("Protects against:" then one line each: Mob explosions, Mob griefing, Farmland trampling, The Wither, Fire), read from the `ward_module` data map, so the Environmental Ward lists all five with no special name. The map is now **synced** (the tooltip is built on the client). Items are `WardModuleItem`; lang keys `tooltip.dermicraft.ward_module.protects` and `ward_protection.dermicraft.<name>`. Supersedes the older "EW hover / Shift full name" idea.
- **Farmland Trample Ward Module is now displayed as "Trample Ward Module"** (name only; the id `farmland_trample_ward_module`, the protection `farmland_trample` and the icon file are unchanged). Other Ward names are unchanged.

### Mr. Butcher vs Shepherd, second thought (2026-12-13)
- Idea only, to discuss after Hunter pass 2b: instead of a new Mr. Butcher block, fix Mr. Shepherd so its food slots accept the items needed to harvest from non-dying mobs (shears, bucket, bowl and so on). Then Shepherd does both jobs and no new block is needed. Replaces the separate-block idea above if it holds up.

### Hunter pass 2b: blaze rod and ghast tear baits built (2026-12-13)
- Added to the `hunter_bait` data map with the default numbers (1 mob, 1 item, 1 fuel step): blaze rod -> blaze, ghast tear -> ghast. Data only; the spawn code is generic. Both are Nether pool mobs, so outside the Nether they need the Nether Gate.
- **To check in game:** a ghast (4x4x4) needs a box taller than the default 3 and passes the spawn rule only about 1 in 20 per attempt, so it will spawn slowly; blaze should just work. Whether the rarer baits need a higher `fuel_steps` is still open. Pass 2b is otherwise done: Gates, Enderdiction, Amnesia and the full bait list are in, only untested in game. Recipes wait for the Flesh Lab.

- **Blaze and wither skeleton baits now spawn 2 per event** (`mobs` 2, still 1 item and 1 fuel step), per the user, 2026-12-13.
- **Ghast bait also spawns 2 per event** (user, 2026-12-13).
- **Ghast bait tested in game (user, 2026-12-13): no problem.** The slow-spawn and box-height worry above is resolved.

### Hunter attacks bosses by default (2026-12-13)
- `dermicraft:hunter_ignores` is now **empty by default** (it held `#c:bosses` and the Warden). The tag stays so a server owner or data pack can add mobs to protect. Reason (user): Wither kill boxes are common and the Wither Ward Module protects the surroundings. Hunter code unchanged; it already only skips the tag. Note Amnesia still skips bosses and the Warden (separate `amnesia_immune` tag).

### Wither Bait idea (2026-12-13, note for later)
- A special bait that spawns the Wither (the boss, not the wither skeleton, which already has its skull bait). Made from the Nether Star, with **one star making at least two** of the bait. Working name "Wither Bait". Idea only, not designed or built; it follows from the Hunter now attacking bosses by default.
- **Open, to discuss when picked up:** exact yield per star; how many Withers per spawn event (probably 1) and the fuel cost; Nether Gate gating (Wither is not in any Gate pool yet); how the Hunter spawns it (a Wither spawned by code skips the normal build ritual and starts its invulnerable charge, so the box needs room and Ward protection); whether the Population cap should count it; whether it needs a crafting recipe (waits for the Flesh Lab like the others).

- **Wither Bait decisions (user, 2026-12-13):** made from the Nether Star (confirmed); the Wither counts toward the Population cap; no Gate needed (build: add the Wither to `hunter_gate_always_allowed` like the Enderman, so the bait works in any dimension); it spawns into its invulnerable charge; 1 per spawn event. **Fuel cost still open**, user wants it high because the Wither is special; recommendation given: 25 steps per spawn (see below).
- **Flagged:** one star making 2+ baits means a Wither kill (one star dropped) returns one star for a bait costing half a star, so stars grow exponentially in a Hunter box. Fuel only slows that; yield per star (or the star drop) is the real balance lever. Open.
- **Wither Bait settled (user, 2026-12-13):** fuel 25 steps per spawn, accepted. The star multiplication is the point, not a bug: the only reason to farm Withers is the Nether Star, and the bait is what makes that automatable and worthwhile. "One star makes at least two baits" stands, so the yield question above is closed. Still to build: the item and texture, the `hunter_bait` entry (Wither, 1 per spawn, 1 item, 25 fuel steps), the Wither in `hunter_gate_always_allowed`, lang. The recipe waits for the Flesh Lab.

### Wither Bait recipe, new idea (2026-12-13)
- **Supersedes the Nether Star recipe.** No star in the recipe. First recipe is a crafting table one: **3 Wither Skeleton Skulls + 4 Soul Sand in the shape of the Wither build ritual** (T of soul sand, skulls across the top). Plus a **Mutator recipe for automation** (inputs not decided).
- Effect on the balance: the bait now costs skulls and soul sand, not a star, so the star-multiplication worry is gone; a Wither kill is a plain star profit. Skulls are farmable (Hunter with the Wither Skeleton Skull bait, 2 per spawn, and the skulls drop from wither skeletons).
- **Open:** how many baits one crafting craft makes (the earlier "at least two" was per star); the Mutator recipe inputs and yield; whether the Flesh Lab hold on recipes still applies to this one (the user earlier said recipes wait for the Flesh Lab).

### Wither Bait built (2026-12-13, untested in game)
- **Settled:** 1 bait per craft; crafting table recipe `wither_bait_crafting_table` = 3 Wither Skeleton Skulls over a T of 4 Soul Sand (row 1 skulls, row 2 three sand, row 3 sand in the middle). The Mutator recipe is NOT built: the base item is a wither skull, and the user thinks it may warrant a **new fluid**; inputs undecided. Recipes for this item go in now (not held for the Flesh Lab).
- **Built:** item `wither_bait` (plain Item, creative tab after the Environmental Ward Module), `hunter_bait` entry (Wither, 1 mob, 1 item, **25 fuel steps**), Wither added to `hunter_gate_always_allowed` (works in any dimension), lang "Wither Bait", and `MrHunterBlockEntity#trySpawn` now calls `WitherBoss.makeInvulnerable()` so a baited Wither starts its invulnerable charge like the ritual (otherwise a code-spawned Wither would skip it). The item texture is the user's `wither2.png`, moved from `module/icons` to `textures/item/wither_bait.png` (the earlier placeholder is replaced).
- **To check in game:** that the Wither spawns in the box with its charge and the fuel is 25, that the Wither Ward Module stops the charge blast, the Population cap counting it, and a flat 25 not draining a small tank.

### Wither Bait Mutator route decided (2026-12-15)
- **Option B chosen:** a new fluid **Wither Ichor** (Ichor family, like Luminous Ichor), made in the Effluentcer from Wither Colloid + Molten Soul Silica. The Mutator recipe is **1 Wither Skeleton Skull + Wither Ichor -> 1 Wither Bait**, at a discount against the table recipe in skulls (placeholder: about 3000 mB, to tune in playtest; full parity with the table would be 4860 mB). Wither Ichor is meant to be reused by later Wither items (e.g. the Wither Ward Module recipe).
- **Two automated routes then:** the Wither Ichor Mutator path, and the crafting table recipe (3 skulls + a T of 4 soul sand) run through the **Grafting Table**. Not built yet: the fluid (full CLAUDE.md fluid checklist), its Effluentcer recipe, the Mutator recipe. Open: Wither Ichor amounts, its hazards (Thermal + Metaphysical Mild suggested), color and FluidType values, whether the Grafting Table accepts the shaped recipe as is (to verify).

### Wither Ichor and the Mutator route built (2026-12-15, untested in game)
- **Fluid decisions (user):** slate blue-grey tint 0xFF5E6B7A (ties to the Wither, distinct from both parents); **Metaphysical only, and severe** (hazard 120, inside the 100-200 Severe band); dim glow (light 4 on both the FluidType and the LiquidBlock); made from Wither Colloid + **Protein Pulp** instead of Molten Soul Silica (cheaper, and the Ichors are meat based so far). FluidType: chunky texture, viscosity 4000, density 2800 (inert), temperature 300 (so no Thermal), motion scale 0.006. Tagged THICK.
- **Recipes:** Effluentcer `wither_ichor_effluencing` 100 Wither Colloid + 200 Protein Pulp -> 300 Wither Ichor, 30 s; Mutator `wither_bait_mutating` 1 Wither Skeleton Skull + 3000 Wither Ichor -> 1 Wither Bait, 30 s (times and amounts are placeholders). The 3000 is 1000 Colloid + 2000 Protein Pulp plus the skull, against the table recipe\x27s 3 skulls + 4 soul sand.
- Full fluid checklist done (FluidType, ModFluids, bucket model and tint, both DermicraftClient registrations, THICK tag, hazard data map, lang, creative tab bucket and Beaker). Wither Ichor is meant to be reused by later Wither items.

### Ward Module recipes built (2026-12-19, placeholders; expected to change once the Flesh Lab is in)
- **Ward Module Frame** (new item, Ward frame texture, Modules tag, creative tab, lang): Module Frame ringed by 8 Iron Bars, or Mutator: Module Frame + 8 bars of Ferrous Pulp (8 x 34 mB).
- **Singles** = the Ward Module Frame in the middle of four of one ingredient (the Safety Module pattern): Explosion 4 Obsidian (crafting table only, no fluid exists); Mob Grief 4 Iron Doors or Mutator Frame + 720 mB Ferrous Pulp; Trample 4 Hay Bales (crafting table only); Wither 4 Wither Ichor buckets or full Beakers, or Mutator Frame + 4000 mB Wither Ichor; Fire 4 Water Buckets or full Beakers, or Mutator Frame + 4000 mB water. Mutator times 10 s.
- **Environmental Ward:** shapeless, the five singles + a Ward Module Frame; no Mutator route.
- Still without recipes: Amnesia, Enderdiction, the Gate Module Frame and the three Gates.

### Control Module recipes built (2026-12-19, placeholders; change after the Flesh Lab)
- **Control Module Frame** (new item on the Control frame texture, Modules tag, creative tab, lang): Module Frame ringed by 8 Redstone Dust, or Mutator Module Frame + 720 mB Molten Redstone.
- **Enderdiction:** Control Frame + 4 Ender Pearls, or Mutator Frame + 360 mB Ender Colloid.
- **Amnesia (user: Proto Brains and Synapse Catalyst):** Control Frame + 4 Proto Brains, or Mutator Frame + **4000 mB Synapse Catalyst** (the user\x27s number; four brains hold 400 mB Synapse and 40 Nerve Clusters).
- Still without recipes: the Gate Module Frame and the three Gates.

### Gate recipes, partly built (2026-12-19, placeholders; change after the Flesh Lab)
- Rule (user): each Gate is built from its own world materials, so it is tied to that world, and priced high because Gates are powerful.
- **Gate Module Frame:** Module Frame ringed by 8 Obsidian, crafting table only. **Overworld Gate:** frame + 4 Diamond Blocks, or Mutator frame + 3240 mB Molten Diamond. **Nether Gate:** frame + 4 Netherite Ingots, or Mutator frame + 360 mB Molten Netherite. Watch the Netherite price in playtest (softer fallback: 2 Netherite Ingots + 2 Ancient Debris).
- **End Gate not built.** Dragon\x27s Breath was rejected (user): it ties to the dragon fight, not to the End. The user wants End fruit (chorus). Proposed: 8 Popped Chorus Fruit in a ring around the Gate Module Frame, crafting table only (no chorus fluid); open.
- **End Gate built (user, 2026-12-19):** Gate Module Frame ringed by 8 Popped Chorus Fruit, crafting table only. All three Gates and the frame now have recipes; the Gate pass is done.

### Shepherd harvesting decisions (user, 2026-12-21; not built)
- First pass is **milk** (Bucket -> Milk Bucket; cows, goats, mooshrooms) and **Mushroom Stew** (Bowl; mooshrooms). No Mr. Butcher block; Shepherd does both. Wool stays free.
- The Bucket or Bowl from the feed row is **consumed** (returning it would hand out free containers).
- Milking gets an **on/off toggle** per machine.
- Per-animal cooldown is a **server config option, default 5 minutes**.
- **Open, before building:** an Options tab holding the auto-dispense toggle and other per-machine options, for Shepherd and possibly other machines (user asked for thoughts).

### Shepherd harvesting and farm Options tab built (2026-12-21, untested in game)
- Data map `dermicraft:shepherd_harvest` (entity type -> list of `{item?, result?}`); no result = shear through NeoForge `IShearable` (the old "no public Shearable API" comment was wrong). Damageable item wears 1, others consumed. Defaults: cow/goat bucket->milk, mooshroom bucket->milk and bowl->stew, sheep free shear.
- Cooldown per animal **per product** (persistent data), config `farm.shepherdHarvestCooldownSeconds`, default 300.
- One Harvest toggle (wool included) and a Breed and cull toggle, both on by default. Harvesting counts as one work kind (it replaced shearing).
- Options tab (last tab) on all farm machines: auto-dispense moved off Home; Mr. Logger leaf and growth toggles moved there.
- Player/server owner docs started: `src/docs/dermicraft-player-and-server-guide.md` (includes the cull-with-wool edge case, per the user).
- **Harvest tooltip (user, 2026-12-21):** "Harvest: On. Receive items from herd", then the Shift hint; holding Shift shows a Mob | In | Out table built from the `shepherd_harvest` data map (now synced). Shearing rows read "Shearing drops", no item is "-". Off tooltip unchanged. Table component: `TableTooltip` / `ClientTableTooltip`, reusable.

### Logger leaf data map built (user, 2026-12-21, untested in game)
- Block data map `dermicraft:logger_leaves` (`{item?}`), default `#minecraft:leaves` with no item (free virtual shears). With an item: taken from the sapling row, used as the loot tool, else leaves broken by hand. Synced.
- Wear: config `farm.loggerLeafWearLeaves` / `loggerLeafWearDurability` (default 1 / 1); the leaf count since the last charge is saved.
- Tooltip: existing lines unchanged; Shift also shows a Leaves | In | Out table (All leaves unless some differ).

### Stop when full and icon-only Options tab (user, 2026-12-25, untested in game)
- All farm machines: `stopWhenFull` (default on). Full = no empty buffer slot; paused like out of fuel (sweep dropped, field lights off), no fuel spent. New block state `full` shows the shared `light_warning` lamp.
- Options tab: on-screen labels removed, buttons in a grid (7 per row), names in tooltips. Stop-when-full icon is a vanilla chest.
- Population tab plus/minus moved 1 px right (Hunter and Shepherd share the positions).
