package dev.finisterrae.phaseg;

import dev.finisterrae.config.FTModules;
import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.dungeon.BossBagItem;
import dev.finisterrae.entity.VoidBoss;
import dev.finisterrae.entity.VoidHunter;
import dev.finisterrae.entity.VoidLeviathan;
import dev.finisterrae.entity.VoidShell;
import dev.finisterrae.phased.LighthouseWickBlock;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The three void creatures (Void Leviathan, Void Hunter, Void Shell), their eggs and boss bags, and the Void Diving
 * Suit. Fight numbers live in data/finisterrae/finisterrae/boss_tuning/void_*.json. The Leviathan has no natural
 * spawn: it rises under a lit lighthouse wick when a lure (tag finisterrae:leviathan_lures) is used on the wick.
 */
public final class FTPhaseG {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(FinisTerrae.MODID);

    public static final TagKey<Item> LURES = TagKey.create(Registries.ITEM, FinisTerrae.id("leviathan_lures"));

    public static final DeferredHolder<EntityType<?>, EntityType<VoidLeviathan>> VOID_LEVIATHAN = ENTITIES.registerEntityType(
        "void_leviathan", VoidLeviathan::new, MobCategory.MONSTER, b -> b.sized(6.0F, 6.0F).fireImmune().clientTrackingRange(16));
    public static final DeferredHolder<EntityType<?>, EntityType<VoidHunter>> VOID_HUNTER = ENTITIES.registerEntityType(
        "void_hunter", VoidHunter::new, MobCategory.MONSTER, b -> b.sized(3.0F, 3.0F).fireImmune().clientTrackingRange(16));
    public static final DeferredHolder<EntityType<?>, EntityType<VoidShell>> VOID_SHELL = ENTITIES.registerEntityType(
        "void_shell", VoidShell::new, MobCategory.MONSTER, b -> b.sized(3.0F, 3.0F).fireImmune().clientTrackingRange(16));

    public static final DeferredItem<SpawnEggItem> VOID_LEVIATHAN_SPAWN_EGG = ITEMS.registerItem("void_leviathan_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(VOID_LEVIATHAN.get()));
    public static final DeferredItem<SpawnEggItem> VOID_HUNTER_SPAWN_EGG = ITEMS.registerItem("void_hunter_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(VOID_HUNTER.get()));
    public static final DeferredItem<SpawnEggItem> VOID_SHELL_SPAWN_EGG = ITEMS.registerItem("void_shell_spawn_egg",
        SpawnEggItem::new, p -> p.spawnEgg(VOID_SHELL.get()));

    /** Boss bags: each rolls loot table gameplay/boss_bag/&lt;name&gt;. */
    public static final DeferredItem<BossBagItem> VOID_LEVIATHAN_BAG = bag("void_leviathan_bag", Rarity.EPIC);
    public static final DeferredItem<BossBagItem> VOID_HUNTER_BAG = bag("void_hunter_bag", Rarity.RARE);
    public static final DeferredItem<BossBagItem> VOID_SHELL_BAG = bag("void_shell_bag", Rarity.RARE);

    /** Void Diving Suit: between iron and diamond, repaired with serpent scales (tag repairs_void_diving_armor). */
    public static final ResourceKey<EquipmentAsset> VOID_DIVING_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, FinisTerrae.id("void_diving"));
    public static final ArmorMaterial VOID_DIVING = new ArmorMaterial(33,
        Map.of(ArmorType.BOOTS, 2, ArmorType.LEGGINGS, 5, ArmorType.CHESTPLATE, 6, ArmorType.HELMET, 2, ArmorType.BODY, 6),
        12, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F,
        TagKey.create(Registries.ITEM, FinisTerrae.id("repairs_void_diving_armor")), VOID_DIVING_ASSET);
    public static final DeferredItem<Item> VOID_DIVING_HELMET = armor("void_diving_helmet", ArmorType.HELMET);
    public static final DeferredItem<Item> VOID_DIVING_CHESTPLATE = armor("void_diving_chestplate", ArmorType.CHESTPLATE);
    public static final DeferredItem<Item> VOID_DIVING_LEGGINGS = armor("void_diving_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<Item> VOID_DIVING_BOOTS = armor("void_diving_boots", ArmorType.BOOTS);

    private FTPhaseG() {}

    private static DeferredItem<BossBagItem> bag(String name, Rarity rarity) {
        return ITEMS.registerItem(name, BossBagItem::new, p -> p.stacksTo(16).rarity(rarity).fireResistant());
    }

    private static DeferredItem<Item> armor(String name, ArmorType type) {
        return ITEMS.registerItem(name, Item::new, p -> p.humanoidArmor(VOID_DIVING, type).rarity(Rarity.UNCOMMON).fireResistant());
    }

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(FTPhaseG::tabs);
        modBus.addListener(FTPhaseG::attributes);
        modBus.addListener(FTPhaseG::placements);
        if (FTModules.on(FTModules.VOID_LEVIATHAN)) {
            NeoForge.EVENT_BUS.addListener(FTPhaseG::lure);
        }
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(VOID_LEVIATHAN.get(), VoidBoss.attributes().build());
        event.put(VOID_HUNTER.get(), VoidBoss.attributes().build());
        event.put(VOID_SHELL.get(), VoidBoss.attributes().build());
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        event.register(VOID_HUNTER.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            VoidHunter::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(VOID_SHELL.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            VoidShell::canSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            for (DeferredItem<?> i : List.of(VOID_LEVIATHAN_SPAWN_EGG, VOID_HUNTER_SPAWN_EGG, VOID_SHELL_SPAWN_EGG)) {
                event.accept(i.get());
            }
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (DeferredItem<?> i : List.of(VOID_LEVIATHAN_BAG, VOID_HUNTER_BAG, VOID_SHELL_BAG)) {
                event.accept(i.get());
            }
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            for (DeferredItem<?> i : List.of(VOID_DIVING_HELMET, VOID_DIVING_CHESTPLATE, VOID_DIVING_LEGGINGS, VOID_DIVING_BOOTS)) {
                event.accept(i.get());
            }
        }
    }

    private static boolean litWick(BlockState s) {
        return s.getBlock() instanceof LighthouseWickBlock && s.getValue(LighthouseWickBlock.LIT);
    }

    /** A lure used on a lit wick in the End calls a Void Leviathan up from the void below it. */
    static void lure(PlayerInteractEvent.RightClickBlock event) {
        ItemStack held = event.getItemStack();
        if (!held.is(LURES) || !litWick(event.getLevel().getBlockState(event.getPos()))) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getLevel() instanceof ServerLevel level) {
            String refused = callLeviathan(level, event.getPos(), event.getEntity());
            if (refused != null) {
                event.getEntity().sendOverlayMessage(Component.translatable("message.finisterrae.leviathan_" + refused));
            } else if (!event.getEntity().getAbilities().instabuild) {
                held.shrink(1);
            }
        }
    }

    /**
     * Spawns a Void Leviathan under the wick and ties it to that lamp. Returns null on success, or why it failed:
     * "not_end", "resting" (one died here not long ago), "near" (one is already within 256 blocks), "blocked" (no open
     * void under the wick).
     */
    public static String callLeviathan(ServerLevel level, BlockPos wick, Player who) {
        if (level.dimension() != Level.END) {
            return "not_end";
        }
        EntityType<VoidLeviathan> type = VOID_LEVIATHAN.get();
        if (VoidBoss.resting(level, type)) {
            return "resting";
        }
        if (VoidBoss.crowded(level, type, Vec3.atCenterOf(wick), 256.0)) {
            return "near";
        }
        int floor = level.getMinY() + 12;
        int sx = wick.getX(), sz = wick.getZ();
        int y = findOpenY(level, sx, sz, wick.getY(), floor);
        if (y < 0) {
            outer:
            for (int r = 8; r <= 48; r += 8) {
                for (int i = 0; i < 8; i++) {
                    double a = i * (Math.PI * 0.25);
                    int tx = wick.getX() + (int) Math.round(Math.cos(a) * r);
                    int tz = wick.getZ() + (int) Math.round(Math.sin(a) * r);
                    int ty = findOpenY(level, tx, tz, wick.getY(), floor);
                    if (ty >= 0) {
                        sx = tx;
                        sz = tz;
                        y = ty;
                        break outer;
                    }
                }
            }
        }
        if (y < 0) {
            return "blocked";
        }
        VoidLeviathan e = type.create(level, EntitySpawnReason.EVENT);
        if (e == null) {
            return "blocked";
        }
        Vec3 at = new Vec3(sx + 0.5, y, sz + 0.5);
        e.snapTo(at.x, at.y, at.z, who.getYRot() + 180.0F, 0.0F);
        e.lamp(wick.immutable());
        e.home(at);
        level.addFreshEntity(e);
        level.playSound(null, wick, FTSounds.ev("block.lighthouse_wick.summon"), SoundSource.HOSTILE, 3.0F, 1.0F);
        com.fundamentum.fx.Shake.around(level, Vec3.atCenterOf(wick), 48.0, 1.4F, 24);
        return null;
    }

    private static int findOpenY(ServerLevel level, int x, int z, int topY, int floor) {
        for (int at = Math.max(floor, topY - 48); at >= floor; at--) {
            if (open(level, x, at, z)) {
                return at;
            }
        }
        return -1;
    }

    /** True when the 7x7x7 box around (x, y, z) is all air. */
    private static boolean open(ServerLevel level, int x, int y, int z) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -3; dx <= 3; dx += 3) {
            for (int dz = -3; dz <= 3; dz += 3) {
                for (int dy = -3; dy <= 3; dy++) {
                    if (!level.isEmptyBlock(m.set(x + dx, y + dy, z + dz))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
