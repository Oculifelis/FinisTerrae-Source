package dev.finisterrae.port;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import dev.finisterrae.port.reg.DeferredHolder;
import dev.finisterrae.port.reg.DeferredRegister;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent;

/** Entity type register with the newer registerEntityType(name, factory, category, builder) shape. */
public final class Entities extends DeferredRegister<EntityType<?>> {
    /** Eye heights set at registration (newer builders carry them; here an EntityEvent.Size listener applies them). */
    private static final Map<EntityType<?>, Float> EYE_HEIGHTS = new IdentityHashMap<>();
    private static boolean listening;

    private Entities(String modid) {
        super(Registries.ENTITY_TYPE, modid);
        if (!listening) {
            listening = true;
            MinecraftForge.EVENT_BUS.addListener(Entities::onSize);
        }
    }

    private static void onSize(EntityEvent.Size event) {
        Float eye = EYE_HEIGHTS.get(event.getEntity().getType());
        if (eye != null) {
            event.setNewEyeHeight(eye);
        }
    }

    public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name,
            EntityType.EntityFactory<E> factory, MobCategory category, float eyeHeight, UnaryOperator<EntityType.Builder<E>> builder) {
        return this.register(name, () -> {
            EntityType<E> type = builder.apply(EntityType.Builder.of(factory, category)).build(name);
            EYE_HEIGHTS.put(type, eyeHeight);
            return type;
        });
    }

    public static Entities create(String modid) {
        return new Entities(modid);
    }

    public <E extends Entity> DeferredHolder<EntityType<?>, EntityType<E>> registerEntityType(String name,
            EntityType.EntityFactory<E> factory, MobCategory category, UnaryOperator<EntityType.Builder<E>> builder) {
        return this.register(name, () -> builder.apply(EntityType.Builder.of(factory, category)).build(name));
    }
}
