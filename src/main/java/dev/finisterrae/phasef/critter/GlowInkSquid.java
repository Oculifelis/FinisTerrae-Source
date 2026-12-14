package dev.finisterrae.phasef.critter;

import com.fundamentum.data.DataTable;
import com.fundamentum.data.DataTables;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.finisterrae.FinisTerrae;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Glow ink squid: swims through the void sea (open End air) like the void fish. Its look is a synced variant name, picked
 * on spawn from data/&lt;ns&gt;/finisterrae/squid_variants/&lt;variant&gt;.json: the first variant whose "biomes" list
 * (biome ids, or #tags) holds the spawn biome, else the one marked "default", else rimward. The variant draws
 * textures/entity/glow_ink_squid_&lt;variant&gt;.png with its _glow layer.
 */
public class GlowInkSquid extends Drifter {
    public static final String KEY = "glow_ink_squid";
    public static final String FALLBACK = "rimward";
    public static final DataTable<JsonObject> VARIANTS = DataTables.registerJson(FinisTerrae.id("squid_variants"), "finisterrae/squid_variants");
    private static final EntityDataAccessor<String> VARIANT = SynchedEntityData.defineId(GlowInkSquid.class, EntityDataSerializers.STRING);

    /** client only: the vanilla squid's swim pose, eased toward where it is heading */
    public float xBodyRot, xBodyRotO, tentacle, tentacleO;

    public GlowInkSquid(EntityType<? extends GlowInkSquid> type, Level level) {
        super(type, level, KEY);
    }

    public static void init() {
    }

    public String variant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(String v) {
        this.entityData.set(VARIANT, v);
    }

    /** The variant for a biome, from the squid_variants table. */
    public static String pick(Holder<Biome> biome) {
        String fallback = FALLBACK;
        for (var e : VARIANTS.rawEntries().entrySet()) {
            JsonObject o = e.getValue();
            if (o.has("default") && o.get("default").getAsBoolean()) {
                fallback = e.getKey().getPath();
            }
            if (!o.has("biomes")) {
                continue;
            }
            for (JsonElement el : o.getAsJsonArray("biomes")) {
                String s = el.getAsString();
                boolean hit = s.startsWith("#")
                    ? biome.is(TagKey.create(Registries.BIOME, Identifier.parse(s.substring(1))))
                    : biome.is(Identifier.parse(s));
                if (hit) {
                    return e.getKey().getPath();
                }
            }
        }
        return fallback;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(VARIANT, FALLBACK);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
                                                  @Nullable SpawnGroupData data) {
        setVariant(pick(level.getBiome(blockPosition())));
        return super.finalizeSpawn(level, difficulty, reason, data);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.xBodyRotO = this.xBodyRot;
            this.tentacleO = this.tentacle;
            Vec3 m = this.getDeltaMovement();
            double horizontal = m.horizontalDistance();
            float target = horizontal < 1.0E-3 && Math.abs(m.y) < 1.0E-3 ? 0.0F
                : -((float) Mth.atan2(horizontal, m.y)) * Mth.RAD_TO_DEG;
            this.xBodyRot += (target - this.xBodyRot) * 0.1F;
            this.tentacle += 0.11F + (float) Math.min(0.2, horizontal * 2.0);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putString("Variant", variant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        setVariant(in.getStringOr("Variant", FALLBACK));
    }
}
