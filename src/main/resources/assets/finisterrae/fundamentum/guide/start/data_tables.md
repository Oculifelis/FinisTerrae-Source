---
title: Data Tables
chapter: start
icon: minecraft:writable_book
order: 1
---
# Data Tables

Almost every number and list in Finis Terrae is datapack data. Packs can change these folders under `data/<namespace>/finisterrae/`:

- `void_catches` sets what the Void Rod catches, and where and when
- `void_transmutation` lists items the void sea turns into other items
- `lighthouses`, `lighthouse_fuels`, `lighthouse_lenses` and `wick_charges` run the Void Lighthouse
- `scorch` and `void_oil` cover oil burning and void oil boiling
- `rift_rules`, `merchant_rules` and `merchant_trades` run rifts and the void merchant
- `mob_tuning` and `boss_tuning` hold health, damage and every attack number
- `seal_doors` and `dungeon_spawners` run the Void Citadel
- `gear`, `mounts`, `anchor_rules`, `compass_rules` and `lens_rules` tune tools and rare gear
- `end_slices`, `end_terrain`, `antipodes` and `slab_tops` place the biomes and slabs
- `squid_variants` sets how the glow ink squid looks in each biome

Loot tables, tags and recipes are plain datapack files too. Recipe viewers show the void catches, transmutations, lighthouse fuels, wick charges, scorching and oil boiling, and they update after `/reload`.
