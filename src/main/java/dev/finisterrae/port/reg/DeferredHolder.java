package dev.finisterrae.port.reg;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;

/** A registered entry, the same shape as the newer loader's deferred holder, over a RegistryObject. */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    protected final RegistryObject<T> object;

    public DeferredHolder(RegistryObject<T> object) {
        this.object = object;
    }

    @Override
    public T get() {
        return object.get();
    }

    public T value() {
        return object.get();
    }

    public ResourceLocation getId() {
        return object.getId();
    }

    @SuppressWarnings("unchecked")
    public ResourceKey<R> getKey() {
        return (ResourceKey<R>) object.getKey();
    }

    public boolean isBound() {
        return object.isPresent();
    }

    public RegistryObject<T> unwrap() {
        return object;
    }

    @SuppressWarnings("unchecked")
    public Holder<R> holder() {
        Optional<? extends Holder<T>> h = object.getHolder();
        return (Holder<R>) h.orElseThrow();
    }

    public boolean is(ResourceLocation id) {
        return getId().equals(id);
    }

    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registry, ResourceLocation id) {
        return new DeferredHolder<>(RegistryObject.create(id, registry.location(), id.getNamespace()));
    }
}
