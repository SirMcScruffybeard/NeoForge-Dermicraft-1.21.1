# Module architecture (2026-12-01)

**Rule:** Java decides what a host can do with a module kind; data decides which items are of a kind (item tag) and how much each grants (data map); the server config decides how several of one kind stack.

## Built (steps 1 and 2)
- Package `net.scruffy.dermicraft.module`: `ModuleKind` (enum, one per kind, wraps its item tag, `getStacking()`), `StackingMode` (ADD, DIMINISHING, MAX, MULTIPLY) and `StackingRule` (mode + ratio, `combine`), `IModuleHost` (`getModules()` + `getSupportedModuleKinds()`; defaults for accepts/has/find/get-by-kind and the installed numbers), `ModuleMath` (the one copy of the list-based math), `GadgetModuleHost` (a view of a gadget stack's `BulkItemData` loadout).
- Stacking rules live in the server config (`module_stacking`: `workSpeedMode/Ratio`, `capacityMode/Ratio`; defaults DIMINISHING 0.5 and ADD), read through `ModuleKind#getStacking()`, so moving them to a datapack registry later changes that one method.
- `MachineBaseBlockEntity` implements `IModuleHost` (module stacks come from `IModuleTabMachine#getModuleInventory`; default kinds Work Speed, Capacity, Safety); the ten identical `workSpeedMultiplier`/`getCapacityBonus` overrides in the machines are gone. Farm machines support Work Speed only; Mr. Hunter adds Gate and Enderdiction and no longer overrides the slot validator.
- `IHaveModules`' static helpers delegate to `ModuleMath`, so gadgets share the same math.

## Built (steps 3, 4 and 5, 2026-12-01)
- **Machines (step 3):** every machine's module slots now validate through `acceptsModule` (a module of a supported kind; Evolution Modules are not a kind, so they stay out as before). Default machine kinds: Work Speed, Capacity, Safety. The ten hand-written validators, the hazard-profile loops, and the per-machine `applyCapacityBonus`/`canRemoveModule` are gone: a machine lists its tanks in `getCapacityTanks()` and the base class applies the bonus and the removal lock (base capacity from `getBaseModuleCapacity()`).
- **Gadgets (step 4):** `GadgetLoadout` (component, slot count, slot position and spacing, supported kinds) is declared once per gadget as `LOADOUT` (Eater, Drinker, Sipping, Sunder, Shatter), with has/find/clear, capacity, hazard, the live handler and the Workbench/Scrench slot row built from it. Gadgets implement `IModuleGadget`, so `GadgetDeathPersistenceEvent` finds a loadout from any gadget item (no per-class dispatch). The old `hasModule(stack, tag)` wrappers, `MODULE_SLOT_CAPACITY` constants and the five copies of the panel module code are gone; `MODULE_SLOT_COUNT/X/Y` stay as public constants read from `LOADOUT` for the screens. Supported kinds: Eater (aggregate, beam, fluid bypass, smelting, safety, capacity, keep-on-death), Drinker and Sipping (safety, capacity, keep-on-death), Sunder and Shatter (smelting, capacity, keep-on-death). A gadget now refuses a module of any other kind (a Gate Module no longer fits an Eater).
- **Registry (step 5):** `IAreaModuleHost` (a host with `getModuleArea()`) and `AreaModuleHosts` (loaded hosts per dimension, `findAt`, `hasModuleAt`). `MachineBaseBlockEntity` registers any machine that implements `IAreaModuleHost` on load and removes it on removal/unload. Mr. Hunter implements it (its box); `HunterGateEvents` and `HunterEnderdictionEvents` query the registry, and Hunter no longer has its own lifecycle code.
- `IHaveModules` keeps only the helpers still used (hazard, capacity bonus and removal lock, panel row builder).

## Adding things later
- New module kind: a `ModuleKind` constant, a tag, the item, one line in each host's supported kinds, and the effect at its hook.
- New area module (acts in the world): implement `IAreaModuleHost` on the machine, query `AreaModuleHosts.findAt/hasModuleAt` in an event handler.
- New gadget with modules: declare a `LOADOUT`, implement `IModuleGadget`; death persistence and the panel code come for free.

## Module family classification and backgrounds (2026-12-07, design only, textures pending)
A module's **background** shows what kind of change it makes to its host; the **icon** shows which module it is. The family is a visual and design label, not a code type: one family can hold several `ModuleKind`s, so none of this touches the architecture.

**Rules**
1. A family gets its own frame only once it has real members or its own slot logic. Until then a module uses the closest general frame.
2. A frame can signal slot compatibility (Evolution and Gate already do: they have their own slots).
3. Reserved families are named now but painted only when their first member is built.

**Families with a frame (built)**
- **Target** (dark green): what a gadget picks. Aggregate, Beam, later vein mining.
- **Fluid** (blue): how a gadget deals with fluids. Fluid Bypass, later fluid-walking and Drinker/Sipping modules.
- **Hazard** (green X): tolerance for fluid hazards. The six Safety Modules.
- **Evolution** (blue-grey): changes the host itself, goes in the Evolution slot. Tier, Overgrowth, hazard Evolution Modules.
- **Gate** (black): the Hunter's world filter. Gate Frame and the three Gates.

**The old plain frame is split in three (user decision, revised 2026-12-07)**
- **General** (shared): modules that fit both machines and equipment. Capacity. Frame: `general_module_frame.png` (the old `module_frame.png`, renamed by the user). The universal Module Frame item stays on it.
- **Machine:** modules that tune machines. Work Speed. New frame, a slight alteration of the General frame.
- **Equipment:** modules for gadgets and suits with no family of their own. First members: Salvage, Anchor (keep-on-death) and Smelting (for now). New frame, a slight alteration of the General frame.

**New families (to paint)**
- **Ward:** protection from world events and damage. EP, and the later single-protection modules (explosion, mob grief, trample, Wither). **Kept separate from Hazard** (user: Hazard is fluid tolerance, Ward is world damage).
- **Control:** rules imposed on mobs. Enderdiction, Amnesia, future spawn or behavior modules. (Gate stays its own family and composite.)
- **Movement:** suit mobility. Glide, Powered Flight, the landing and dive abilities, Grappler Anchor.

**Reserved (paint when the first member exists)**
- **Perception:** a suit Stealth module, detection, scanning.
- **Cultivation:** farm machines (mushrooms, yield, breeding).
- **Offense:** combat modules for suits and weapons.
- **Logistics:** Node and Duct modules.

**Closed:** Capacity goes under General because it fits both machines and gadgets.

Suggested use when textures land: the model provider still points Work Speed, Capacity, Smelting, Salvage, Anchor, Enderdiction and the Module Frame item at `item/module/module_frame`; after the rename they need `general_module_frame` (Capacity, Module Frame), the Machine frame (Work Speed), the Equipment frame (Salvage, Anchor, Smelting) and the Control frame (Enderdiction).

**Status (2026-12-07):** HOLD on the model repoint. The rename to `general_module_frame.png` leaves seven item models pointing at a missing texture until then; the user wants a single pass once all the new frames (Machine, Equipment, Ward, Control, Movement) are in place. Wait for the file names, then repoint every module in `ModItemModelProvider` and run `runData`.

**Frames update (2026-12-07):** the Movement frame (`movement_module_frame.png`, a color swap of Equipment) and the Ward frame are in place. No module uses Movement yet. Every planned family now has a frame; only the four reserved ones (Perception, Cultivation, Offense, Logistics) wait for a first member. The user is now painting the Amnesia icon (on the Control frame), then the Ward module icons. Code for Amnesia and EP is still on hold until the user says go.
