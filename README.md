# Finis Terrae

Finis Terrae fills the outer End with fourteen new biomes, new structures, bosses and creatures. The void under the islands is a sea that can be fished, crossed on a tamed ray and sailed by a ghost ship.

Requires [Fundamentum](https://www.curseforge.com/projects/1765941) 2.0.0 or newer.

## What it adds

- Fourteen outer End biomes with a large landmark in each, including the Ashen Strata and Ember Craters
- The Antipodes slabs
- Void fishing and more than forty fish
- Void Diving with a pressure bar, the Void Diving Suit and salvage under the islands
- Void Lighthouses and the Void Leviathan
- A ghost ship that docks on new moons or at the ring of a Spectral Bell
- The Void Citadel and the Shulker Golem
- Over thirty creatures, new gear and ten rare finds
- Void Merchant quests and a story advancement tab
- An in-game guide

## Data-driven

Almost every number and list is datapack data under `data/<namespace>/finisterrae/`:

- `void_catches`, `void_transmutation`, `scorch`, `void_oil`, `wick_charges`
- `lighthouses`, `lighthouse_fuels`, `lighthouse_lenses`
- `boss_music`, plus Fundamentum music rules in `data/<namespace>/fundamentum/music/`
- `mob_tuning` (including `mob_tuning/ghost_ship`) and `boss_tuning`
- Fundamentum quests, boss bags, relics, the Void Diving Suit set and the void pressure meter in `data/<namespace>/fundamentum/`
- `seal_doors`, `dungeon_spawners`, `gear`, `mounts`, `rift_rules`, `merchant_rules`, `merchant_trades`
- `anchor_rules`, `compass_rules`, `lens_rules`, `squid_variants`
- `end_slices`, `end_terrain`, `antipodes`, `slab_tops`

Loot tables (including `chests/ghost_ship_hold` and `chests/drift_wreck_hold`), structure set spacing, biomes and placed features are plain datapack files too.

The config file `config/fundamentum/finisterrae/modules.json5` can turn off void mobs, ashen mobs, shore critters, the Void Citadel, Void Lighthouses, ashen landmarks, drift landmarks, the ghost ship, the Void Leviathan, rifts, Void Diving, void transmutation and void oil, each as one group.

## Works with

- JEI or REI show the void catches, transmutations, lighthouse fuels, wick charges, scorching and oil boiling
- With another End terrain mod such as Nullscape, Finis Terrae keeps its own biomes on the other mod's land

## Credits

Made by Oculifelis. Texture and sound sources are listed in [CREDITS.md](CREDITS.md).

## License

LGPL-3.0-or-later.
