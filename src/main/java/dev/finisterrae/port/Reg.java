package dev.finisterrae.port;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Lazy registration helpers matching the newer registerItem/registerBlock shapes (properties built inside the supplier). */
public final class Reg {
    private Reg() {}

    public static <I extends Item> DeferredItem<I> item(DeferredRegister.Items r, String name,
            Function<Item.Properties, ? extends I> factory, UnaryOperator<Item.Properties> props) {
        return r.register(name, () -> factory.apply(props.apply(new Item.Properties())));
    }

    public static <I extends Item> DeferredItem<I> item(DeferredRegister.Items r, String name,
            Function<Item.Properties, ? extends I> factory) {
        return r.register(name, () -> factory.apply(new Item.Properties()));
    }

    public static DeferredItem<Item> simpleItem(DeferredRegister.Items r, String name, UnaryOperator<Item.Properties> props) {
        return item(r, name, Item::new, props);
    }

    public static DeferredItem<Item> simpleItem(DeferredRegister.Items r, String name) {
        return item(r, name, Item::new);
    }

    public static DeferredItem<BlockItem> blockItem(DeferredRegister.Items r, Supplier<? extends Block> block,
            UnaryOperator<Item.Properties> props) {
        String name = ((DeferredBlock<?>) block).getId().getPath();
        return r.register(name, () -> new BlockItem(block.get(), props.apply(new Item.Properties())));
    }

    public static <B extends Block> DeferredBlock<B> block(DeferredRegister.Blocks r, String name,
            Function<BlockBehaviour.Properties, ? extends B> factory, Supplier<BlockBehaviour.Properties> props) {
        return r.register(name, () -> factory.apply(props.get()));
    }

    public static <B extends Block> DeferredBlock<B> block(DeferredRegister.Blocks r, String name,
            Function<BlockBehaviour.Properties, ? extends B> factory) {
        return r.register(name, () -> factory.apply(BlockBehaviour.Properties.of()));
    }
}
