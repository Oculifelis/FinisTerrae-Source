package dev.finisterrae.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.finisterrae.ashen.mob.LedgeLurker;
import dev.finisterrae.registry.FTStructures;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;

/**
 * One Ashen landmark template, turned a quarter at a time, with the underfill processor for its ground markers. When the
 * structure names cache guards, each chest of the template (blocks in finisterrae:ledge_lurker_guards) gets min to max of
 * the guard entity on the floor beside it as its chunk generates; a Ledge Lurker guard takes that chest as its cache.
 */
public final class AshenLandmarkPiece extends TemplateStructurePiece {
    /** Who keeps the caches and how many per chest. */
    public record Guards(EntityType<?> entity, int min, int max) {
        public static final Codec<Guards> CODEC = RecordCodecBuilder.create(i -> i.group(
            BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(Guards::entity),
            Codec.intRange(0, 8).optionalFieldOf("min", 1).forGetter(Guards::min),
            Codec.intRange(0, 8).optionalFieldOf("max", 2).forGetter(Guards::max)
        ).apply(i, Guards::new));
    }

    private final @Nullable Guards guards;

    public AshenLandmarkPiece(StructureTemplateManager templates, ResourceLocation location, BlockPos pos, Rotation rot, int depth, Block fill) {
        this(templates, location, pos, rot, depth, fill, null);
    }

    public AshenLandmarkPiece(StructureTemplateManager templates, ResourceLocation location, BlockPos pos, Rotation rot, int depth, Block fill,
                              @Nullable Guards guards) {
        super(FTStructures.ASHEN_LANDMARK_PIECE.get(), 0, templates, location, location.toString(), settings(rot, depth, fill), pos);
        this.guards = guards;
    }

    public AshenLandmarkPiece(StructureTemplateManager templates, CompoundTag tag) {
        super(FTStructures.ASHEN_LANDMARK_PIECE.get(), tag, templates, location -> settings(
            Rotation.values()[Math.floorMod(dev.finisterrae.port.Nbt.intOr(tag, "Rot", 0), 4)], dev.finisterrae.port.Nbt.intOr(tag, "Underfill", 0),
            BuiltInRegistries.BLOCK.get(new ResourceLocation(dev.finisterrae.port.Nbt.stringOr(tag, "Fill", "minecraft:end_stone")))));
        String guard = dev.finisterrae.port.Nbt.stringOr(tag, "Guard", "");
        this.guards = guard.isEmpty() ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(new ResourceLocation(guard))
            .map(t -> new Guards(t, dev.finisterrae.port.Nbt.intOr(tag, "GuardMin", 1), dev.finisterrae.port.Nbt.intOr(tag, "GuardMax", 2))).orElse(null);
    }

    private static StructurePlaceSettings settings(Rotation rot, int depth, Block fill) {
        return new StructurePlaceSettings().setRotation(rot).setMirror(Mirror.NONE)
            .addProcessor(new UnderfillProcessor(depth, fill == null ? Blocks.END_STONE : fill));
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putInt("Rot", this.placeSettings.getRotation().ordinal());
        for (var p : this.placeSettings.getProcessors()) {
            if (p instanceof UnderfillProcessor u) {
                tag.putInt("Underfill", u.depth());
                tag.putString("Fill", BuiltInRegistries.BLOCK.getKey(u.fill()).toString());
            }
        }
        if (this.guards != null) {
            tag.putString("Guard", BuiltInRegistries.ENTITY_TYPE.getKey(this.guards.entity()).toString());
            tag.putInt("GuardMin", this.guards.min());
            tag.putInt("GuardMax", this.guards.max());
        }
    }

    public @Nullable Guards guards() {
        return this.guards;
    }

    /** World positions of every chest (block in finisterrae:ledge_lurker_guards) in the placed template. */
    public List<BlockPos> caches() {
        List<BlockPos> out = new ArrayList<>();
        for (Holder<Block> b : BuiltInRegistries.BLOCK.getTagOrEmpty(LedgeLurker.GUARDS)) {
            for (StructureTemplate.StructureBlockInfo info : this.template.filterBlocks(this.templatePosition, this.placeSettings, b.value())) {
                out.add(info.pos());
            }
        }
        return out;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random,
                            BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos) {
        super.postProcess(level, structureManager, generator, random, chunkBB, chunkPos, referencePos);
        if (this.guards == null || this.guards.max() <= 0) {
            return;
        }
        for (BlockPos chest : this.caches()) {
            if (chunkBB.isInside(chest)) {
                spawnGuards(level, this.guards, chest, chunkBB, random);
            }
        }
    }

    /**
     * Puts min to max guards on open floor near the chest, inside the chunk box being built. Every floor cell within three
     * blocks is tried in random order, then cells out to five blocks, then the top of the chest, so a cramped room still gets
     * its guards whenever any spot fits the entity. Guards never despawn. Returns how many were placed.
     */
    public static int spawnGuards(WorldGenLevel level, Guards guards, BlockPos chest, BoundingBox chunkBB, RandomSource random) {
        int want = guards.min() + (guards.max() > guards.min() ? random.nextInt(guards.max() - guards.min() + 1) : 0);
        int placed = 0;
        for (int reach : new int[] {3, 5}) {
            List<BlockPos> spots = new ArrayList<>();
            for (BlockPos p : BlockPos.betweenClosed(chest.offset(-reach, -1, -reach), chest.offset(reach, 1, reach))) {
                int far = Math.max(Math.abs(p.getX() - chest.getX()), Math.abs(p.getZ() - chest.getZ()));
                if ((reach == 3 || far > 3) && !p.equals(chest) && chunkBB.isInside(p)) {
                    spots.add(p.immutable());
                }
            }
            for (int i = spots.size() - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                BlockPos t = spots.get(i);
                spots.set(i, spots.get(j));
                spots.set(j, t);
            }
            for (BlockPos at : spots) {
                if (placed >= want) {
                    return placed;
                }
                if (open(level, at)) {
                    int r = put(level, guards, chest, at, random);
                    if (r < 0) {
                        return placed;
                    }
                    placed += r;
                }
            }
        }
        BlockPos top = chest.above();
        if (placed < want && chunkBB.isInside(top) && level.getBlockState(top).getCollisionShape(level, top).isEmpty()) {
            placed += Math.max(0, put(level, guards, chest, top, random));
        }
        return placed;
    }

    /** Spawns one guard at the spot if it fits there: 1 when placed, 0 when it does not fit, -1 when the entity can't be made. */
    private static int put(WorldGenLevel level, Guards guards, BlockPos chest, BlockPos at, RandomSource random) {
        Entity e = guards.entity().create(level.getLevel());
        if (e == null) {
            return -1;
        }
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
        if (!level.noCollision(e, e.getBoundingBox())) {
            return 0;
        }
        if (e instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null, null);
        }
        if (e instanceof LedgeLurker lurker) {
            lurker.guardCache(chest);
        }
        level.addFreshEntityWithPassengers(e);
        return 1;
    }

    private static boolean open(WorldGenLevel level, BlockPos at) {
        BlockState here = level.getBlockState(at);
        BlockPos under = at.below();
        return here.getCollisionShape(level, at).isEmpty() && here.getFluidState().isEmpty()
            && level.getBlockState(under).isFaceSturdy(level, under, Direction.UP);
    }

    @Override
    protected void handleDataMarker(String markerId, BlockPos position, ServerLevelAccessor level, RandomSource random, BoundingBox chunkBB) {
    }
}
