package dev.finisterrae.world;

import dev.finisterrae.registry.FTStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** One chunk-column tile of a TiledTemplateStructure. Never rotated, so every tile stays on its own chunk. */
public final class TilePiece extends TemplateStructurePiece {
    public TilePiece(StructureTemplateManager templates, ResourceLocation location, BlockPos pos) {
        super(FTStructures.TILE_PIECE.get(), 0, templates, location, location.toString(), settings(), pos);
    }

    public TilePiece(StructureTemplateManager templates, CompoundTag tag) {
        super(FTStructures.TILE_PIECE.get(), tag, templates, location -> settings());
    }

    private static StructurePlaceSettings settings() {
        return new StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE);
    }

    @Override
    protected void handleDataMarker(String markerId, BlockPos position, ServerLevelAccessor level, RandomSource random, BoundingBox chunkBB) {
    }
}
