package dev.finisterrae.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.registry.FTStructures;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * A large build cut into 16x16 full-height tiles, one template per chunk column. Tile (8, 8) sits on the start chunk,
 * so tiles 0..16 reach the 8-chunk limit the game allows round a structure start. The tile list, template names and
 * base height all come from the structure JSON.
 */
public final class TiledTemplateStructure extends Structure {
    public static final MapCodec<TiledTemplateStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        settingsCodec(i),
        Codec.STRING.fieldOf("template_prefix").forGetter(s -> s.prefix),
        Codec.INT.fieldOf("y").forGetter(s -> s.y),
        Codec.INT.optionalFieldOf("start_offset_y", 0).forGetter(s -> s.startOffsetY),
        Codec.INT.listOf().listOf().fieldOf("tiles").forGetter(s -> s.tiles)
    ).apply(i, TiledTemplateStructure::new));

    private final String prefix;
    private final int y;
    private final int startOffsetY;
    private final List<List<Integer>> tiles;

    public TiledTemplateStructure(StructureSettings settings, String prefix, int y, int startOffsetY, List<List<Integer>> tiles) {
        super(settings);
        this.prefix = prefix;
        this.y = y;
        this.startOffsetY = startOffsetY;
        this.tiles = tiles;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos c = context.chunkPos();
        BlockPos start = new BlockPos(c.getMiddleBlockX(), y + startOffsetY, c.getMiddleBlockZ());
        return Optional.of(new GenerationStub(start, builder -> {
            for (List<Integer> t : tiles) {
                int tx = t.get(0), tz = t.get(1);
                ResourceLocation loc = ResourceLocation.parse(prefix + tx + "_" + tz);
                BlockPos pos = new BlockPos(c.getMinBlockX() + (tx - 8) * 16, y, c.getMinBlockZ() + (tz - 8) * 16);
                builder.addPiece(new TilePiece(context.structureTemplateManager(), loc, pos));
            }
        }));
    }

    @Override
    public StructureType<?> type() {
        return FTStructures.TILED_TEMPLATE.get();
    }
}
