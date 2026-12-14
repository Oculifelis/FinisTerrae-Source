package dev.finisterrae.link;



import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.ForgeSpawnEggItem;import dev.finisterrae.port.Reg;import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phased.LighthouseLensBlock;
import dev.finisterrae.phased.Lighthouses;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import dev.finisterrae.port.reg.DeferredHolder;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import dev.finisterrae.port.reg.DeferredBlock;
import dev.finisterrae.port.reg.DeferredItem;
import dev.finisterrae.port.reg.DeferredRegister;

/**
 * Finis Terrae and Glimmerdeep together. Nothing here is registered unless Glimmerdeep is loaded, and every data file
 * that names these ids carries a mod_loaded condition or "requires_mod", so each mod still stands alone.
 * <ul>
 * <li>Prism Lighthouse: the Prism Lens (lighthouse_lenses entry: wider range, seven-colour beam), Starlit Oil and Halo
 * Mote (lighthouse_fuels), the Umbral Prism (wick_charges: a prism shard charged at a lit wick; Glimmerdeep pylon and
 * Aurora Pool tags), the Spectral Lure (void_lures and leviathan_lures tags).</li>
 * <li>Twin Rifts: the Reef Rift and Void Rift rift_rules, Halo Motes and Strayfish.</li>
 * <li>The Long Swim: the Lightfall structure, Whalesong Shard and Lightfall Shoal. Mobs in entity tag
 * finisterrae:lighthouse_drawn drift toward lit wicks; mobs in finisterrae:whalesong_followers follow a player holding a
 * Whalesong Shard. The Outer Coil, the crossing creature, is in both tags.</li>
 * </ul>
 */
public final class FTLink {
    public static final String OTHER = "glimmerdeep";
    public static final boolean ON = ModList.get().isLoaded(OTHER) && dev.finisterrae.config.FTModules.on(dev.finisterrae.config.FTModules.GLIMMERDEEP_LINK);

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);
    public static final dev.finisterrae.port.Entities ENTITIES = dev.finisterrae.port.Entities.create(FinisTerrae.MODID);

    public static final TagKey<EntityType<?>> LIGHTHOUSE_DRAWN = TagKey.create(Registries.ENTITY_TYPE, FinisTerrae.id("lighthouse_drawn"));
    public static final TagKey<EntityType<?>> WHALESONG_FOLLOWERS = TagKey.create(Registries.ENTITY_TYPE, FinisTerrae.id("whalesong_followers"));

    public static final DeferredBlock<LighthouseLensBlock> PRISM_LENS = Reg.block(BLOCKS, "prism_lens", LighthouseLensBlock::new,
        () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(2.0F, 6.0F).sound(SoundType.AMETHYST)
            .noOcclusion().lightLevel(s -> s.getValue(LighthouseLensBlock.LIT) ? 15 : 5));
    public static final DeferredItem<BlockItem> PRISM_LENS_ITEM = ITEMS.registerSimpleBlockItem(PRISM_LENS);
    public static final DeferredItem<Item> STARLIT_OIL = Reg.item(ITEMS, "starlit_oil", Item::new,
        p -> p.stacksTo(16).craftRemainder(Items.GLASS_BOTTLE));
    public static final DeferredItem<Item> HALO_MOTE = Reg.item(ITEMS, "halo_mote", Item::new, p -> p.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> UMBRAL_PRISM = Reg.item(ITEMS, "umbral_prism", Item::new, p -> p.rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPECTRAL_LURE = Reg.item(ITEMS, "spectral_lure", Item::new,
        p -> p.stacksTo(16).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> WHALESONG_SHARD = Reg.item(ITEMS, "whalesong_shard", Item::new,
        p -> p.stacksTo(1).rarity(Rarity.RARE));
    public static final DeferredItem<Item> STRAYFISH = Reg.item(ITEMS, "strayfish", Item::new,
        p -> p.food(new FoodProperties.Builder().nutrition(2).saturationMod(0.2F).build()));
    public static final DeferredItem<Item> LIGHTFALL_SHOAL = Reg.item(ITEMS, "lightfall_shoal", Item::new,
        p -> p.food(new FoodProperties.Builder().nutrition(3).saturationMod(0.3F).build()));

    public static final DeferredHolder<EntityType<?>, EntityType<OuterCoil>> OUTER_COIL = ENTITIES.registerEntityType("outer_coil",
        OuterCoil::new, MobCategory.CREATURE, 1.75F, b -> b.sized(3.5F, 3.5F).clientTrackingRange(16));
    public static final DeferredItem<SpawnEggItem> OUTER_COIL_SPAWN_EGG = Reg.item(ITEMS, "outer_coil_spawn_egg",
        p -> new ForgeSpawnEggItem(OUTER_COIL, -1, -1, p));

    private FTLink() {}

    public static void register(IEventBus modBus) {
        if (!ON) {
            return;
        }
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener(FTLink::tabs);
        modBus.addListener(FTLink::attributes);
        MinecraftForge.EVENT_BUS.addListener(FTLink::tick);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(OUTER_COIL.get(), OuterCoil.attributes().build());
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(PRISM_LENS_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (DeferredItem<?> i : List.of(STARLIT_OIL, HALO_MOTE, UMBRAL_PRISM, SPECTRAL_LURE, WHALESONG_SHARD)) {
                event.accept(i.get());
            }
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(STRAYFISH.get());
            event.accept(LIGHTFALL_SHOAL.get());
        } else if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(OUTER_COIL_SPAWN_EGG.get());
        }
    }

    /** Every 2 seconds: drawn mobs drift toward the nearest lit wick, followers swim after a player with a Whalesong Shard. */
    static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level) || level.getGameTime() % 40L != 0L) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            AABB box = player.getBoundingBox().inflate(96.0);
            boolean song = player.getMainHandItem().is(WHALESONG_SHARD.get()) || player.getOffhandItem().is(WHALESONG_SHARD.get());
            for (Mob mob : level.getEntitiesOfClass(Mob.class, box, m -> m.getType().is(LIGHTHOUSE_DRAWN) || m.getType().is(WHALESONG_FOLLOWERS))) {
                if (song && mob.getType().is(WHALESONG_FOLLOWERS) && mob.distanceToSqr(player) < 64.0 * 64.0) {
                    steer(mob, player.position().add(0.0, 6.0, 0.0));
                } else if (mob.getType().is(LIGHTHOUSE_DRAWN)) {
                    BlockPos best = null;
                    double bd = Double.MAX_VALUE;
                    for (BlockPos p : Lighthouses.litWicksNear(level, mob.getX(), mob.getY(), mob.getZ(), 160.0)) {
                        double d = p.distToCenterSqr(mob.position());
                        if (d < bd) {
                            bd = d;
                            best = p;
                        }
                    }
                    if (best != null && bd > 24.0 * 24.0) {
                        steer(mob, Vec3.atCenterOf(best).add(0.0, 12.0, 0.0));
                    }
                }
            }
        }
    }

    private static void steer(Mob mob, Vec3 to) {
        if (mob instanceof OuterCoil coil) {
            coil.lure(to);
            return;
        }
        mob.getMoveControl().setWantedPosition(to.x, to.y, to.z, 1.0);
    }
}
