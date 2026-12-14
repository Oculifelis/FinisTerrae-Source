package dev.finisterrae.port;

import java.util.function.UnaryOperator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Entity type register with the newer registerEntityType(name, factory, category, builder) shape. */
public final class Entities extends DeferredRegister<EntityType<?>> {
    private Entities(String modid) {
        super(Registries.ENTITY_TYPE, modid);
    }

    public static Entities create(String modid) {
        return new Entities(modid);
    }

    public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name,
            EntityType.EntityFactory<E> factory, MobCategory category, UnaryOperator<EntityType.Builder<E>> builder) {
        return this.register(name, () -> builder.apply(EntityType.Builder.of(factory, category)).build(name));
    }
}
