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
- **Auto-dispense:** push the output buffer into the block below.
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
The **Harvest leaves / Break leaves** and **Faster sapling growth** settings are on the Options tab.
