package dev.finisterrae.phasee;

import dev.finisterrae.FinisTerrae;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Rift Pouch storage: nine slots per player, saved with the player as the finisterrae:rift_pouch attachment and kept
 * through death, like an ender chest of its own. Every Rift Pouch a player owns opens the same nine slots.
 */
public final class Pouches {
    public static final int SIZE = 9;
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FinisTerrae.MODID);
    public static final Supplier<AttachmentType<Store>> STORE = ATTACHMENTS.register("rift_pouch",
        () -> AttachmentType.serializable(Store::new).copyOnDeath().build());

    private Pouches() {}

    /** The player's pouch slots (server side; the client sees them only through the open menu). */
    public static Store store(Player p) {
        return p.getData(STORE);
    }

    /** Opens the player's pouch slots in a one-row chest screen. */
    public static void open(ServerPlayer p) {
        p.openMenu(new SimpleMenuProvider((id, inv, who) -> new ChestMenu(MenuType.GENERIC_9x1, id, inv, store(who), 1),
            Component.translatable("container.finisterrae.rift_pouch")));
    }

    /** Nine slots that save by slot number. */
    public static final class Store extends SimpleContainer implements ValueIOSerializable {
        public Store() {
            super(SIZE);
        }

        @Override
        public void serialize(ValueOutput output) {
            ValueOutput.TypedOutputList<ItemStackWithSlot> list = output.list("items", ItemStackWithSlot.CODEC);
            for (int k = 0; k < this.getContainerSize(); k++) {
                ItemStack s = this.getItem(k);
                if (!s.isEmpty()) {
                    list.add(new ItemStackWithSlot(k, s));
                }
            }
        }

        @Override
        public void deserialize(ValueInput input) {
            this.clearContent();
            for (ItemStackWithSlot s : input.listOrEmpty("items", ItemStackWithSlot.CODEC)) {
                if (s.isValidInContainer(this.getContainerSize())) {
                    this.setItem(s.slot(), s.stack());
                }
            }
        }
    }
}
