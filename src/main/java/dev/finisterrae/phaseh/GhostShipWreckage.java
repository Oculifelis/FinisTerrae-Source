package dev.finisterrae.phaseh;

import dev.finisterrae.FinisTerrae;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** When the ghost ship finishes sinking it leaves a small floating raft of wreckage with a salvage chest. */
@EventBusSubscriber(modid = FinisTerrae.MODID)
public final class GhostShipWreckage {
    private static final ResourceKey<LootTable> CARGO = ResourceKey.create(Registries.LOOT_TABLE,
        FinisTerrae.id("chests/drift_wreck_cargo"));

    private GhostShipWreckage() {}

    @SubscribeEvent
    public static void sunk(GhostShipSunkEvent event) {
        BlockPos base = event.origin().offset(4, -4, 0);
        var level = event.level();
        for (int x = 0; x < 5; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos at = base.offset(x, 0, z);
                if (level.isEmptyBlock(at)) {
                    level.setBlock(at, level.getRandom().nextInt(4) == 0 ? Blocks.COBWEB.defaultBlockState()
                        : Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
                }
            }
        }
        BlockPos chest = base.offset(2, 1, 0);
        if (level.isEmptyBlock(chest)) {
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
            BlockEntity be = level.getBlockEntity(chest);
            if (be instanceof RandomizableContainer c) {
                c.setLootTable(CARGO, level.getRandom().nextLong());
            }
        }
        BlockPos lamp = base.offset(0, 1, 0);
        if (level.isEmptyBlock(lamp)) {
            level.setBlock(lamp, Blocks.SOUL_LANTERN.defaultBlockState(), 3);
        }
    }
}
