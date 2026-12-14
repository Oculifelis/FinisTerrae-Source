package dev.finisterrae.port.reg;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

/** The newer loader's deferred register shape (typed holders, item and block helpers) over Forge's DeferredRegister. */
public class DeferredRegister<T> {
    protected final net.minecraftforge.registries.DeferredRegister<T> forge;
    protected final ResourceKey<? extends Registry<T>> key;
    protected final String modid;
    private final List<DeferredHolder<T, ? extends T>> entries = new ArrayList<>();

    protected DeferredRegister(ResourceKey<? extends Registry<T>> key, String modid) {
        this.forge = net.minecraftforge.registries.DeferredRegister.create(key, modid);
        this.key = key;
        this.modid = modid;
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String modid) {
        return new DeferredRegister<>(key, modid);
    }

    public static Items createItems(String modid) {
        return new Items(modid);
    }

    public static Blocks createBlocks(String modid) {
        return new Blocks(modid);
    }

    protected <I extends T> DeferredHolder<T, I> wrap(RegistryObject<I> o) {
        return new DeferredHolder<>(o);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> sup) {
        DeferredHolder<T, I> h = wrap(forge.register(name, sup));
        entries.add(h);
        return h;
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> f) {
        ResourceLocation id = new ResourceLocation(modid, name);
        return register(name, () -> f.apply(id));
    }

    public void register(IEventBus bus) {
        forge.register(bus);
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return key;
    }

    public String getNamespace() {
        return modid;
    }

    public static final class Items extends DeferredRegister<Item> {
        Items(String modid) {
            super(Registries.ITEM, modid);
        }

        @Override
        protected <I extends Item> DeferredItem<I> wrap(RegistryObject<I> o) {
            return new DeferredItem<>(o);
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
            return (DeferredItem<I>) super.register(name, sup);
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Function<ResourceLocation, ? extends I> f) {
            return (DeferredItem<I>) super.register(name, f);
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> f, Item.Properties p) {
            return register(name, () -> f.apply(p));
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> f) {
            return register(name, () -> f.apply(new Item.Properties()));
        }

        public DeferredItem<Item> registerSimpleItem(String name, Item.Properties p) {
            return register(name, () -> new Item(p));
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return register(name, () -> new Item(new Item.Properties()));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Item.Properties p) {
            return register(name, () -> new BlockItem(block.get(), p));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return registerSimpleBlockItem(name, block, new Item.Properties());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ?> block, Item.Properties p) {
            return registerSimpleBlockItem(block.getId().getPath(), block, p);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredHolder<Block, ?> block) {
            return registerSimpleBlockItem(block.getId().getPath(), block, new Item.Properties());
        }
    }

    public static final class Blocks extends DeferredRegister<Block> {
        Blocks(String modid) {
            super(Registries.BLOCK, modid);
        }

        @Override
        protected <I extends Block> DeferredBlock<I> wrap(RegistryObject<I> o) {
            return new DeferredBlock<>(o);
        }

        @Override
        public <I extends Block> DeferredBlock<I> register(String name, Supplier<? extends I> sup) {
            return (DeferredBlock<I>) super.register(name, sup);
        }

        @Override
        public <I extends Block> DeferredBlock<I> register(String name, Function<ResourceLocation, ? extends I> f) {
            return (DeferredBlock<I>) super.register(name, f);
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> f,
                BlockBehaviour.Properties p) {
            return register(name, () -> f.apply(p));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> f) {
            return register(name, () -> f.apply(BlockBehaviour.Properties.of()));
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties p) {
            return register(name, () -> new Block(p));
        }
    }
}
