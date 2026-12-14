package dev.finisterrae.registry;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.entity.CitadelMob;
import dev.finisterrae.entity.ShulkerGolem;
import dev.finisterrae.entity.Rimhook;
import dev.finisterrae.entity.RiftNarwhal;
import dev.finisterrae.entity.RuneWisp;
import dev.finisterrae.entity.VoidFish;
import dev.finisterrae.entity.ShoreSkitter;
import dev.finisterrae.entity.VoidLouse;
import dev.finisterrae.entity.Veilwing;
import dev.finisterrae.entity.VoidSerpent;
import dev.finisterrae.edge.VoidBobber;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FTEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(FinisTerrae.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<VoidSerpent>> VOID_SERPENT = ENTITIES.registerEntityType("void_serpent",
        VoidSerpent::new, MobCategory.MONSTER, b -> b.sized(1.0F, 0.8F).eyeHeight(0.5F).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<Veilwing>> VEILWING = ENTITIES.registerEntityType("veilwing",
        Veilwing::new, MobCategory.MONSTER, b -> b.sized(1.4F, 0.7F).eyeHeight(0.4F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<ShulkerGolem>> SHULKER_GOLEM = ENTITIES.registerEntityType("shulker_golem",
        ShulkerGolem::new, MobCategory.MONSTER, b -> b.sized(3.0F, 8.5F).eyeHeight(7.0F).fireImmune().clientTrackingRange(12));

    public static final DeferredHolder<EntityType<?>, EntityType<ShoreSkitter>> SHORE_SKITTER = ENTITIES.registerEntityType("shore_skitter",
        ShoreSkitter::new, MobCategory.CREATURE, b -> b.sized(0.9F, 1.1F).eyeHeight(0.9F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<VoidLouse>> VOID_LOUSE = ENTITIES.registerEntityType("void_louse",
        VoidLouse::new, MobCategory.CREATURE, b -> b.sized(0.6F, 0.35F).eyeHeight(0.2F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<Rimhook>> RIMHOOK = ENTITIES.registerEntityType("rimhook",
        Rimhook::new, MobCategory.MONSTER, b -> b.sized(0.9F, 0.8F).eyeHeight(0.3F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<RiftNarwhal>> RIFT_NARWHAL = ENTITIES.registerEntityType("rift_narwhal",
        RiftNarwhal::new, MobCategory.MONSTER, b -> b.sized(1.8F, 1.1F).eyeHeight(0.6F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<RuneWisp>> RUNE_WISP = ENTITIES.registerEntityType("rune_wisp",
        RuneWisp::new, MobCategory.MONSTER, b -> b.sized(1.0F, 3.0F).eyeHeight(2.25F).fireImmune().clientTrackingRange(10));

    // the Citadel garrison, one class driven by CitadelMob.Kind
    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> VOIDSLATE_SENTINEL = ENTITIES.registerEntityType("voidslate_sentinel",
        (t, l) -> new CitadelMob(t, l, CitadelMob.VOIDSLATE_SENTINEL), MobCategory.MONSTER, b -> b.sized(1.4F, 3.4F).eyeHeight(2.9F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> VOIDSLATE_BEAM_SENTINEL = ENTITIES.registerEntityType("voidslate_beam_sentinel",
        (t, l) -> new CitadelMob(t, l, CitadelMob.VOIDSLATE_BEAM_SENTINEL), MobCategory.MONSTER, b -> b.sized(1.6F, 3.2F).eyeHeight(2.7F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> CHAIN_WARDEN = ENTITIES.registerEntityType("chain_warden",
        (t, l) -> new CitadelMob(t, l, CitadelMob.CHAIN_WARDEN), MobCategory.MONSTER, b -> b.sized(1.4F, 2.4F).eyeHeight(3.6F).fireImmune().clientTrackingRange(12));

    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> RELIQUARY_WARDEN = ENTITIES.registerEntityType("reliquary_warden",
        (t, l) -> new CitadelMob(t, l, CitadelMob.RELIQUARY_WARDEN), MobCategory.MONSTER, b -> b.sized(1.4F, 2.4F).eyeHeight(3.6F).fireImmune().clientTrackingRange(12));

    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> HUSK_KNIGHT = ENTITIES.registerEntityType("husk_knight",
        (t, l) -> new CitadelMob(t, l, CitadelMob.HUSK_KNIGHT), MobCategory.MONSTER, b -> b.sized(1.2F, 3.6F).eyeHeight(3.1F).clientTrackingRange(10));

    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> CHAINED_THRALL = ENTITIES.registerEntityType("chained_thrall",
        (t, l) -> new CitadelMob(t, l, CitadelMob.CHAINED_THRALL), MobCategory.MONSTER, b -> b.sized(1.0F, 2.1F).eyeHeight(1.7F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> GLOOMSHELL = ENTITIES.registerEntityType("gloomshell",
        (t, l) -> new CitadelMob(t, l, CitadelMob.GLOOMSHELL), MobCategory.MONSTER, b -> b.sized(2.0F, 0.9F).eyeHeight(0.6F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<CitadelMob>> ORRERY = ENTITIES.registerEntityType("orrery",
        (t, l) -> new CitadelMob(t, l, CitadelMob.ORRERY), MobCategory.MONSTER, b -> b.sized(4.0F, 7.0F).eyeHeight(4.0F).fireImmune().clientTrackingRange(12));

    public static final DeferredHolder<EntityType<?>, EntityType<VoidFish>> VOID_FISH = ENTITIES.registerEntityType("void_fish",
        VoidFish::new, MobCategory.AMBIENT, b -> b.sized(0.5F, 0.4F).eyeHeight(0.2F).clientTrackingRange(8));

    public static final DeferredHolder<EntityType<?>, EntityType<VoidBobber>> VOID_BOBBER = ENTITIES.registerEntityType("void_bobber",
        VoidBobber::new, MobCategory.MISC, b -> b.noLootTable().noSave().noSummon().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(5));

    private FTEntities() {}
}
