package dev.finisterrae.entity;



import net.minecraft.server.level.ServerLevel;import net.minecraft.nbt.CompoundTag;import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import dev.finisterrae.port.ValueInput;
import dev.finisterrae.port.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jetbrains.annotations.Nullable;

/**
 * The Chain Warden's hitbox in sections: one box per chain link and one for the head, placed each tick where the
 * model draws them (same joints, same sway), so hits land on the body and never on the air around it.
 */
public final class ChainWardenParts {
    /** Joint offset (y, z) in the parent link, rest pitch, and the link's length along -z, in model pixels. */
    private static final float[][] JOINTS = {
        {13, 60, 0.0F, 16}, {0, -11, 0.0F, 18}, {0, -13, -0.1F, 20}, {0, -15, -0.15F, 22}, {0, -17, -0.2F, 24},
        {0, -19, -0.2F, 24}, {0, -19, -0.05F, 22}, {0, -17, 0.2F, 20}, {0, -15, 0.3F, 18},
    };
    /** Box sizes in blocks (width, height): nine links tail to neck, then the head with its horns. */
    private static final float[][] SIZES = {
        {0.8F, 0.8F}, {0.9F, 0.9F}, {1.0F, 1.0F}, {1.1F, 1.1F}, {1.2F, 1.2F},
        {1.2F, 1.2F}, {1.1F, 1.1F}, {1.0F, 1.0F}, {0.9F, 0.9F}, {1.4F, 2.1F},
    };
    public static final int COUNT = SIZES.length;

    private ChainWardenParts() {}

    public static Part[] create(CitadelMob mob) {
        Part[] parts = new Part[COUNT];
        for (int i = 0; i < COUNT; i++) {
            parts[i] = new Part(mob, i == COUNT - 1 ? "head" : "link" + i, SIZES[i][0], SIZES[i][1]);
        }
        return parts;
    }

    /** Moves every part to the centre of its link, walking the model's joints with the renderer's sway. */
    public static void place(CitadelMob mob, Part[] parts) {
        float age = mob.tickCount;
        float walk = mob.walkAnimation.position();
        float spd = Math.min(1.0F, mob.walkAnimation.speed());
        float amp = 0.05F + 0.07F * spd;
        // the renderer: turn to the body yaw, flip, drop 1.501, then model pixels
        Matrix4f m = new Matrix4f()
            .translate((float) mob.getX(), (float) mob.getY(), (float) mob.getZ())
            .rotateY((180.0F - mob.yBodyRot) * Mth.DEG_TO_RAD)
            .scale(-1.0F, -1.0F, 1.0F)
            .translate(0.0F, -1.501F, 0.0F)
            .scale(1.0F / 16.0F)
            .translate(0.0F, 0.0F, 13.0F);
        Vector3f c = new Vector3f();
        for (int i = 0; i < JOINTS.length; i++) {
            float[] j = JOINTS[i];
            float yaw = i == 0 ? 0.0F : Mth.sin(age * 0.08F + walk * 0.5F - i * 0.7F) * amp;
            float pitch = j[2] + (i == 0 ? 0.0F : Mth.sin(age * 0.05F - i * 0.5F) * 0.015F);
            m.translate(0.0F, j[0], j[1]).rotateY(yaw).rotateX(pitch);
            m.transformPosition(0.0F, 0.0F, -j[3] / 2.0F, c);
            set(parts[i], c);
        }
        // head: hinged 13 px down the neck, turned toward where the mob looks
        float headYaw = Mth.wrapDegrees(mob.getYHeadRot() - mob.yBodyRot) * Mth.DEG_TO_RAD * 0.4F;
        float headPitch = 0.15F + mob.getXRot() * Mth.DEG_TO_RAD * 0.3F;
        m.translate(0.0F, 0.0F, -13.0F).rotateY(headYaw).rotateX(headPitch);
        m.transformPosition(0.0F, -10.5F, -10.0F, c);
        set(parts[COUNT - 1], c);
    }

    private static void set(Part part, Vector3f centre) {
        double y = centre.y - part.size.height() / 2.0F;
        part.xo = part.getX();
        part.yo = part.getY();
        part.zo = part.getZ();
        part.xOld = part.xo;
        part.yOld = part.yo;
        part.zOld = part.zo;
        part.setPos(centre.x, y, centre.z);
    }

    /** One section of the body. Damage goes to the Warden itself. */
    public static final class Part extends PartEntity<CitadelMob> {
        public final String name;
        final EntityDimensions size;

        Part(CitadelMob parent, String name, float w, float h) {
            super(parent);
            this.name = name;
            this.size = EntityDimensions.scalable(w, h);
            this.refreshDimensions();
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {}

        @Override
        protected void readAdditionalSaveData(CompoundTag ioTag) {}

        @Override
        protected void addAdditionalSaveData(CompoundTag ioTag) {}

        @Override
        public boolean isPickable() {
            return true;
        }

        @Override
        public @Nullable ItemStack getPickResult() {
            return this.getParent().getPickResult();
        }

        @Override
        public boolean hurt(DamageSource source, float damage) {
        if (!(this.level() instanceof ServerLevel level)) {
            return false;
        }
            return !this.isInvulnerableTo(source) && this.getParent().hurt(source, damage);
        }

        @Override
        public boolean is(Entity other) {
            return this == other || this.getParent() == other;
        }

        @Override
        public EntityDimensions getDimensions(Pose pose) {
            return this.size;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }
}
