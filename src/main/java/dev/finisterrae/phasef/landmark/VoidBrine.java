package dev.finisterrae.phasef.landmark;


import dev.finisterrae.port.Reg;import dev.finisterrae.sound.FTSounds;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.FluidType;
import dev.finisterrae.port.reg.DeferredBlock;
import dev.finisterrae.port.reg.DeferredHolder;
import dev.finisterrae.port.reg.DeferredItem;
import dev.finisterrae.port.reg.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Void Brine: the still End brine that fills the Brine Terrace basins. A heavy, slow water-like fluid that does not
 * make new sources, with a bucket. Its look (still and flowing textures, fog colour) is set up in
 * {@code phasef.client.VoidBrineClient}; which landmarks fill with it is the "fill" block of their configured feature.
 */
public final class VoidBrine {
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, FinisTerrae.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, FinisTerrae.MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FinisTerrae.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FinisTerrae.MODID);

    public static final DeferredHolder<FluidType, FluidType> TYPE = TYPES.register("void_brine", () -> new FluidType(
        FluidType.Properties.create()
            .descriptionId("block.finisterrae.void_brine")
            .canSwim(true)
            .canDrown(true)
            .canExtinguish(true)
            .supportsBoating(true)
            .canConvertToSource(false)
            .fallDistanceModifier(0F)
            .motionScale(0.010)
            .density(1300)
            .viscosity(1600)
            .lightLevel(2)
            .pathType(BlockPathTypes.WATER)
            .sound(SoundActions.BUCKET_FILL, FTSounds.ev("block.void_brine.fill"))
            .sound(SoundActions.BUCKET_EMPTY, FTSounds.ev("block.void_brine.empty"))) {
        @Override
        public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
            consumer.accept(dev.finisterrae.phasef.client.VoidBrineClient.extensions());
        }
    });

    public static final DeferredHolder<Fluid, ForgeFlowingFluid.Source> SOURCE = FLUIDS.register("void_brine",
        () -> new ForgeFlowingFluid.Source(props()));
    public static final DeferredHolder<Fluid, ForgeFlowingFluid.Flowing> FLOWING = FLUIDS.register("flowing_void_brine",
        () -> new ForgeFlowingFluid.Flowing(props()));

    public static final DeferredBlock<LiquidBlock> BLOCK = Reg.block(BLOCKS, "void_brine",
        p -> new LiquidBlock(SOURCE.get(), p),
        () -> BlockBehaviour.Properties.copy(Blocks.WATER).mapColor(MapColor.COLOR_PURPLE).lightLevel(s -> 2));

    public static final DeferredItem<BucketItem> BUCKET = Reg.item(ITEMS, "void_brine_bucket",
        p -> new BucketItem(SOURCE.get(), p), p -> p.craftRemainder(Items.BUCKET).stacksTo(1));

    private static ForgeFlowingFluid.Properties props() {
        return new ForgeFlowingFluid.Properties(TYPE, SOURCE, FLOWING)
            .bucket(BUCKET)
            .block(BLOCK)
            .slopeFindDistance(3)
            .levelDecreasePerBlock(2)
            .tickRate(15)
            .explosionResistance(100F);
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        FLUIDS.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(VoidBrine::tabs);
    }

    private static void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(BUCKET.get());
        }
    }

    private VoidBrine() {}
}
