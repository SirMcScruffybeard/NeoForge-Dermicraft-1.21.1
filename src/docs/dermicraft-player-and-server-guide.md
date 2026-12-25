# Dermicraft guide for players and server owners

Player-facing and server-owner-facing behavior. Design history lives in the other notes.

## Mr. Shepherd

### Harvesting without killing
| Mob | Put in the feed row | You get |
|---|---|---|
| Sheep | nothing | wool in the sheep's color, again once it has regrown |
| Cow, Goat | Bucket | Milk Bucket |
| Mooshroom | Bucket | Milk Bucket |
| Mooshroom | Bowl | Mushroom Stew |

- Only adults are harvested.
- Buckets and Bowls are used up.
- Each animal waits 5 minutes (server setting) before giving the same product again. A Mooshroom can give both milk and stew.
- If the output buffer has no room, nothing is harvested and no container is used.

### Options tab
Each button is named by its tooltip.

- **Auto-dispense:** push the output buffer into the block below.
- **Stop when full** (all farm machines, on by default): the machine pauses, with a yellow lamp, while its output buffer has no empty slot. It spends no fuel, and resumes when a slot frees. Wards and auto-dispense keep running. Off, it keeps working and drops the overflow on the ground.
- **Harvest:** turns all non-lethal harvesting on or off, wool included.
- **Breed and cull:** on, the machine feeds the herd and kills the surplus above the population cap. Off, it does neither. Babies already born still grow, harvesting continues, and the cap has no effect.

### Culling a sheep that still has wool
The machine shears a sheep before culling it so the wool is not lost. If Harvest is off, or a server requires shears and there are none in the feed row, the sheep is culled anyway and drops wool the normal way (less than shearing gives). Culling never stalls for a missing tool.

## Server owners

### Harvest cooldown
`shepherdHarvestCooldownSeconds` in the `[farm]` section of the server config (`dermicraft-server.toml`). Default 300. It does not affect wool.

### Changing what Mr. Shepherd can harvest
A data pack can change the entity data map at `data/dermicraft/data_maps/entity_type/shepherd_harvest.json`. An entry for a mob replaces that mob's whole list of harvests.

- `item` (optional): what must be in the feed row. An item with durability takes 1 damage per use (Unbreaking works). Any other item is used up.
- `result` (optional): what the harvest makes. Leave it out to shear the mob instead. This only works on mobs that can be sheared.

Require shears for wool:

```json
{
  "values": {
    "minecraft:sheep": {
      "harvests": [
        { "item": { "item": "minecraft:shears" } }
      ]
    }
  }
}
```

To accept any mod's shears, use a tag: `{ "item": { "tag": "c:tools/shear" } }`.

Do not add a shearing entry for Mooshrooms unless you want them turned into cows: that is what shearing one does.

## Mr. Logger
The **Harvest leaves / Break leaves** and **Faster sapling growth** settings are on the Options tab. Hold Shift over the leaf button to see what each kind of leaves needs.

- **Harvest leaves:** the leaf blocks themselves drop. Free by default.
- **Break leaves:** broken by hand, for saplings, sticks and apples.

### Making leaves need shears (server owners)
Data map file: `data/dermicraft/data_maps/block/logger_leaves.json`. Keys are leaf blocks or block tags.

```json
{
  "values": {
    "#minecraft:leaves": { "item": { "item": "minecraft:shears" } }
  }
}
```

- The item must sit in the sapling row, where it takes a slot from saplings.
- Without it the leaves are broken by hand. Felling never stalls.
- The item is the tool the leaf loot is rolled with. Vanilla leaves only drop themselves for shears or a Silk Touch tool, so requiring any other item gives no leaf blocks.
- Wear is set in the `[farm]` section of the server config: every `loggerLeafWearLeaves` leaves (default 1) cost `loggerLeafWearDurability` durability (default 1). At the defaults, one pair of shears lasts about four oak trees. An item with no durability is used up at the same rate. Unbreaking applies.
