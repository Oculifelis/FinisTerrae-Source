package dev.finisterrae.registry;

import dev.finisterrae.edge.VoidFishBucketItem;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.edge.KelpTetherItem;
import dev.finisterrae.edge.VoidRodItem;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FTItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final DeferredItem<SpawnEggItem> VOID_SERPENT_SPAWN_EGG = ITEMS.registerItem("void_serpent_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.VOID_SERPENT.get()));
    public static final DeferredItem<SpawnEggItem> VEILWING_SPAWN_EGG = ITEMS.registerItem("veilwing_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.VEILWING.get()));

    public static final DeferredItem<SpawnEggItem> SHULKER_GOLEM_SPAWN_EGG = ITEMS.registerItem("shulker_golem_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.SHULKER_GOLEM.get()));

    public static final DeferredItem<SpawnEggItem> VOID_LOUSE_SPAWN_EGG = ITEMS.registerItem("void_louse_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.VOID_LOUSE.get()));
    public static final DeferredItem<SpawnEggItem> RIMHOOK_SPAWN_EGG = ITEMS.registerItem("rimhook_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.RIMHOOK.get()));
    public static final DeferredItem<SpawnEggItem> RIFT_NARWHAL_SPAWN_EGG = ITEMS.registerItem("rift_narwhal_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.RIFT_NARWHAL.get()));
    public static final DeferredItem<SpawnEggItem> SHORE_SKITTER_SPAWN_EGG = ITEMS.registerItem("shore_skitter_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.SHORE_SKITTER.get()));
    public static final DeferredItem<SpawnEggItem> RUNE_WISP_SPAWN_EGG = ITEMS.registerItem("rune_wisp_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.RUNE_WISP.get()));
    public static final DeferredItem<SpawnEggItem> VOIDSLATE_SENTINEL_SPAWN_EGG = ITEMS.registerItem("voidslate_sentinel_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.VOIDSLATE_SENTINEL.get()));
    public static final DeferredItem<SpawnEggItem> VOIDSLATE_BEAM_SENTINEL_SPAWN_EGG = ITEMS.registerItem("voidslate_beam_sentinel_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.VOIDSLATE_BEAM_SENTINEL.get()));
    public static final DeferredItem<SpawnEggItem> CHAIN_WARDEN_SPAWN_EGG = ITEMS.registerItem("chain_warden_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.CHAIN_WARDEN.get()));
    public static final DeferredItem<SpawnEggItem> RELIQUARY_WARDEN_SPAWN_EGG = ITEMS.registerItem("reliquary_warden_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.RELIQUARY_WARDEN.get()));
    public static final DeferredItem<SpawnEggItem> HUSK_KNIGHT_SPAWN_EGG = ITEMS.registerItem("husk_knight_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.HUSK_KNIGHT.get()));
    public static final DeferredItem<SpawnEggItem> CHAINED_THRALL_SPAWN_EGG = ITEMS.registerItem("chained_thrall_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.CHAINED_THRALL.get()));
    public static final DeferredItem<SpawnEggItem> GLOOMSHELL_SPAWN_EGG = ITEMS.registerItem("gloomshell_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.GLOOMSHELL.get()));
    public static final DeferredItem<SpawnEggItem> ORRERY_SPAWN_EGG = ITEMS.registerItem("orrery_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(FTEntities.ORRERY.get()));

    public static final DeferredItem<VoidRodItem> VOID_ROD = ITEMS.registerItem("void_rod", VoidRodItem::new,
        p -> p.durability(96).enchantable(1));
    public static final DeferredItem<KelpTetherItem> KELP_TETHER = ITEMS.registerItem("kelp_tether", KelpTetherItem::new,
        p -> p.durability(16));
    public static final DeferredItem<Item> DRIFTFIN = ITEMS.registerItem("driftfin", Item::new,
        p -> p.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1F).build()));
    public static final DeferredItem<Item> COOKED_DRIFTFIN = ITEMS.registerItem("cooked_driftfin", Item::new,
        p -> p.food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));
    /** Void kelp is both the fishing catch and the plant: it places the hanging kelp under a rim. */
    public static final DeferredItem<BlockItem> VOID_KELP = ITEMS.registerItem("void_kelp",
        p -> new BlockItem(FTBlocks.VOID_KELP.get(), p), p -> p);
    public static final DeferredItem<Item> SERPENT_SCALE = ITEMS.registerItem("serpent_scale", Item::new, p -> p);
    /** Dropped by the Rimhook. Held in the off hand while void fishing it lures the rare catches (tag void_lures). */
    public static final DeferredItem<Item> MARROW_OIL = ITEMS.registerItem("marrow_oil", Item::new, p -> p.cookingFuel(
        net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CONTEXT_INT_PROVIDER,
            dev.finisterrae.FinisTerrae.id("cooking/time_marrow_oil"))));
    public static final DeferredItem<Item> RIMHOOK_FANG = ITEMS.registerItem("rimhook_fang", Item::new, p -> p);

    /** Serpentscale armor: a little better than chainmail. Repaired with serpent scales (tag repairs_serpentscale_armor). */
    public static final ResourceKey<EquipmentAsset> SERPENTSCALE_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID,
        FinisTerrae.id("serpentscale"));
    public static final ArmorMaterial SERPENTSCALE = new ArmorMaterial(17,
        Map.of(ArmorType.BOOTS, 2, ArmorType.LEGGINGS, 4, ArmorType.CHESTPLATE, 5, ArmorType.HELMET, 2, ArmorType.BODY, 5),
        12, SoundEvents.ARMOR_EQUIP_CHAIN, 0.0F, 0.0F,
        TagKey.create(Registries.ITEM, FinisTerrae.id("repairs_serpentscale_armor")), SERPENTSCALE_ASSET);
    public static final DeferredItem<Item> SERPENTSCALE_BOOTS = ITEMS.registerItem("serpentscale_boots", Item::new,
        p -> p.humanoidArmor(SERPENTSCALE, ArmorType.BOOTS));

    public static final Map<String, DeferredItem<Item>> FISH = new LinkedHashMap<>();
    /** species name to its bucket of live fish */
    public static final Map<String, DeferredItem<VoidFishBucketItem>> FISH_BUCKETS = new LinkedHashMap<>();

    static {
        fish("pearl_minnow", 1, 0.1F, 4, 0.4F);
        fish("rim_eel", 2, 0.1F, 6, 0.6F);
        fish("glassback", 2, 0.1F, 5, 0.6F);
        FISH.put("puffcap", ITEMS.registerItem("puffcap", Item::new, p -> p.food(Foods.PUFFERFISH, Consumables.PUFFERFISH)));
        bucket("puffcap");
        fish("chorus_carp", 2, 0.1F, 5, 0.6F);
        fish("knotjaw", 2, 0.1F, 6, 0.6F);
        fish("saltscale", 2, 0.1F, 5, 0.6F);
        fish("ash_gar", 3, 0.1F, 7, 0.6F);
        fish("lanternfish", 1, 0.1F, 4, 0.4F);
        fish("cliff_grouper", 3, 0.2F, 8, 0.8F);
        fish("riftling", 1, 0.1F, 4, 0.4F);
        fish("wreck_cod", 2, 0.1F, 5, 0.6F);
        fish("starscale", 2, 0.1F, 8, 1.0F);
        fish("voidmaw_pike", 4, 0.2F, 9, 0.8F);
        // wild biome fish (Phase F): Ossarium, The Ebb, Nacre, Sepia, the Antipodes
        fish("bonefin", 2, 0.1F, 5, 0.6F);
        raw("marrow_eel", 2, 0.1F);
        fish("tide_skipper", 1, 0.1F, 4, 0.4F);
        FISH.put("tidebell", ITEMS.registerItem("tidebell", Item::new, p -> p));
        bucket("tidebell");
        fish("pearl_angler", 2, 0.1F, 6, 0.6F);
        fish("sheen_wrasse", 2, 0.1F, 5, 0.6F);
        fish("ink_catfish", 3, 0.1F, 7, 0.6F);
        raw("glowtail", 1, 0.1F);
        fish("shade_loach", 2, 0.1F, 5, 0.6F);
        fish("chain_pike", 3, 0.2F, 8, 0.8F);
        // second wild set: two more per biome; Nacre Puffer is a puffer (no cooked form, brews water breathing)
        fish("skullcap_carp", 2, 0.1F, 6, 0.6F);
        fish("marrow_lamprey", 2, 0.1F, 5, 0.6F);
        fish("ebb_flounder", 2, 0.1F, 6, 0.6F);
        fish("shoal_sprat", 1, 0.1F, 4, 0.4F);
        FISH.put("nacre_puffer", ITEMS.registerItem("nacre_puffer", Item::new, p -> p.food(Foods.PUFFERFISH, Consumables.PUFFERFISH)));
        bucket("nacre_puffer");
        fish("opal_koi", 2, 0.1F, 6, 0.8F);
        fish("inkfin_eel", 2, 0.1F, 6, 0.6F);
        fish("murk_perch", 2, 0.1F, 5, 0.6F);
        fish("slab_sucker", 2, 0.1F, 5, 0.6F);
        fish("grass_darter", 1, 0.1F, 4, 0.4F);
        // shore fish (Phase F shore biomes); Tangle Puffer is a puffer
        fish("rim_herring", 2, 0.1F, 5, 0.6F);
        fish("barnacle_bream", 2, 0.1F, 6, 0.6F);
        fish("downs_dace", 1, 0.1F, 4, 0.4F);
        fish("barrow_gudgeon", 2, 0.1F, 5, 0.6F);
        fish("knot_eel", 2, 0.1F, 6, 0.6F);
        FISH.put("tangle_puffer", ITEMS.registerItem("tangle_puffer", Item::new, p -> p.food(Foods.PUFFERFISH, Consumables.PUFFERFISH)));
        bucket("tangle_puffer");
        fish("salt_trout", 2, 0.1F, 6, 0.6F);
        fish("cinder_catfish", 3, 0.1F, 7, 0.6F);
        fish("wickfish", 1, 0.1F, 4, 0.4F);
        fish("flint_bass", 3, 0.2F, 8, 0.8F);
        fish("root_eel", 2, 0.1F, 6, 0.6F);
        fish("raft_perch", 2, 0.1F, 5, 0.6F);
    }

    private static void bucket(String name) {
        FISH_BUCKETS.put(name, ITEMS.registerItem(name + "_bucket", VoidFishBucketItem::new, p -> p.stacksTo(1)));
    }

    /** A fish that is not cooked; it has another use (smelted to oil, brewed). */
    private static void raw(String name, int raw, float rawSat) {
        bucket(name);
        FISH.put(name, ITEMS.registerItem(name, Item::new,
            p -> p.food(new FoodProperties.Builder().nutrition(raw).saturationModifier(rawSat).build())));
    }

    private static void fish(String name, int raw, float rawSat, int cooked, float cookedSat) {
        bucket(name);
        FISH.put(name, ITEMS.registerItem(name, Item::new,
            p -> p.food(new FoodProperties.Builder().nutrition(raw).saturationModifier(rawSat).build())));
        FISH.put("cooked_" + name, ITEMS.registerItem("cooked_" + name, Item::new,
            p -> p.food(new FoodProperties.Builder().nutrition(cooked).saturationModifier(cookedSat).build())));
    }

    private FTItems() {}
}
