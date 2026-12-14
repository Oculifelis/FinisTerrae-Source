package dev.finisterrae.port;

import dev.finisterrae.FinisTerrae;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/**
 * Per-player saved data kept through death, standing in for data attachments: one capability on every player holds each
 * registered entry, saved under its name.
 */
public final class Attachments {
    public static final Capability<Holder> CAP = CapabilityManager.get(new CapabilityToken<>() {});
    private static final ResourceLocation KEY = FinisTerrae.id("player_data");
    private static final Map<String, Supplier<? extends ValueIOSerializable>> TYPES = new LinkedHashMap<>();

    private Attachments() {}

    public record Type<T extends ValueIOSerializable>(String name) {}

    public static <T extends ValueIOSerializable> Type<T> register(String name, Supplier<T> factory) {
        TYPES.put(name, factory);
        return new Type<>(name);
    }

    @SuppressWarnings("unchecked")
    public static <T extends ValueIOSerializable> T get(Player player, Type<T> type) {
        return (T) player.getCapability(CAP).map(h -> h.get(type.name())).orElseGet(() -> TYPES.get(type.name()).get());
    }

    public static final class Holder implements ICapabilitySerializable<CompoundTag> {
        private final Map<String, ValueIOSerializable> data = new HashMap<>();
        private final LazyOptional<Holder> self = LazyOptional.of(() -> this);

        ValueIOSerializable get(String name) {
            return this.data.computeIfAbsent(name, n -> TYPES.get(n).get());
        }

        @Override
        public <C> LazyOptional<C> getCapability(Capability<C> cap, @Nullable Direction side) {
            return CAP.orEmpty(cap, this.self);
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            this.data.forEach((name, value) -> tag.put(name, value.serializeNBT()));
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            for (String name : tag.getAllKeys()) {
                if (TYPES.containsKey(name)) {
                    this.get(name).deserializeNBT(tag.getCompound(name));
                }
            }
        }
    }

    @Mod.EventBusSubscriber(modid = FinisTerrae.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {}

        @SubscribeEvent
        public static void register(RegisterCapabilitiesEvent event) {
            event.register(Holder.class);
        }
    }

    @Mod.EventBusSubscriber(modid = FinisTerrae.MODID)
    public static final class GameEvents {
        private GameEvents() {}

        @SubscribeEvent
        public static void attach(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                event.addCapability(KEY, new Holder());
            }
        }

        /** Every entry is copied on respawn and on return from the End. */
        @SubscribeEvent
        public static void clone(PlayerEvent.Clone event) {
            Player old = event.getOriginal();
            old.reviveCaps();
            CompoundTag saved = old.getCapability(CAP).map(Holder::serializeNBT).orElse(null);
            old.invalidateCaps();
            if (saved != null) {
                event.getEntity().getCapability(CAP).ifPresent(h -> h.deserializeNBT(saved));
            }
        }
    }
}
