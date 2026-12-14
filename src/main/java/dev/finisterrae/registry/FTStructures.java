package dev.finisterrae.registry;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.world.AshenLandmarkPiece;
import dev.finisterrae.world.AshenLandmarkStructure;
import dev.finisterrae.world.TilePiece;
import dev.finisterrae.world.UnderfillProcessor;
import dev.finisterrae.world.TiledTemplateStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class FTStructures {
    public static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, FinisTerrae.MODID);
    public static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, FinisTerrae.MODID);
    public static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS =
        DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, FinisTerrae.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<TiledTemplateStructure>> TILED_TEMPLATE =
        TYPES.register("tiled_template", () -> () -> TiledTemplateStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> TILE_PIECE =
        PIECES.register("tile", () -> (StructurePieceType.StructureTemplateType) TilePiece::new);

    public static final DeferredHolder<StructureType<?>, StructureType<AshenLandmarkStructure>> ASHEN_LANDMARK =
        TYPES.register("ashen_landmark", () -> () -> AshenLandmarkStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> ASHEN_LANDMARK_PIECE =
        PIECES.register("ashen_landmark", () -> (StructurePieceType.StructureTemplateType) AshenLandmarkPiece::new);
    public static final DeferredHolder<MapCodec<? extends StructureProcessor>, MapCodec<UnderfillProcessor>> UNDERFILL =
        PROCESSORS.register("underfill", () -> UnderfillProcessor.CODEC);

    private FTStructures() {}
}
