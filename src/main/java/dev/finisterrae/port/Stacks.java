package dev.finisterrae.port;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Stack data the newer versions keep in vanilla components: custom name and lodestone target. */
public final class Stacks {
    private Stacks() {}

    public static @Nullable Component customName(ItemStack stack) {
        return stack.hasCustomHoverName() ? stack.getHoverName() : null;
    }

    public static void setCustomName(ItemStack stack, @Nullable Component name) {
        if (name == null) {
            stack.resetHoverName();
        } else {
            stack.setHoverName(name);
        }
    }

    /** The lodestone target in the compass tags vanilla reads (LodestonePos, LodestoneDimension, LodestoneTracked). */
    public static @Nullable GlobalPos lodestone(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("LodestonePos") || !tag.contains("LodestoneDimension")) {
            return null;
        }
        ResourceLocation dim = ResourceLocation.tryParse(tag.getString("LodestoneDimension"));
        if (dim == null) {
            return null;
        }
        BlockPos pos = NbtUtils.readBlockPos(tag.getCompound("LodestonePos"));
        return GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dim), pos);
    }

    public static boolean hasLodestone(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && (tag.contains("LodestonePos") || tag.contains("LodestoneDimension"));
    }

    public static void setLodestone(ItemStack stack, @Nullable GlobalPos target) {
        if (target == null) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove("LodestonePos");
                tag.remove("LodestoneDimension");
                tag.remove("LodestoneTracked");
                if (tag.isEmpty()) {
                    stack.setTag(null);
                }
            }
            return;
        }
        CompoundTag tag = stack.getOrCreateTag();
        tag.put("LodestonePos", NbtUtils.writeBlockPos(target.pos()));
        Level.RESOURCE_KEY_CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, target.dimension())
            .result().ifPresent(t -> tag.put("LodestoneDimension", t));
        tag.putBoolean("LodestoneTracked", false);
    }

    /** Uses up items unless the entity is a creative player. */
    public static void consume(ItemStack stack, int n, @Nullable net.minecraft.world.entity.LivingEntity e) {
        if (!(e instanceof net.minecraft.world.entity.player.Player p && p.getAbilities().instabuild)) {
            stack.shrink(n);
        }
    }

    /** A copy of the stack as another item, keeping its tag. */
    public static ItemStack transmuteCopy(ItemStack stack, net.minecraft.world.level.ItemLike item, int count) {
        ItemStack out = new ItemStack(item, count);
        if (stack.getTag() != null) {
            out.setTag(stack.getTag().copy());
        }
        return out;
    }
}
