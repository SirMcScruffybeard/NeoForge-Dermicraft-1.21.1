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
