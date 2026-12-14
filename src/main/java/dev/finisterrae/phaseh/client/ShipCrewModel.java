package dev.finisterrae.phaseh.client;

import dev.finisterrae.client.model.gen.LanternWispLayer;
import dev.finisterrae.phaseh.PaleWraithCaptain;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

public class ShipCrewModel extends EntityModel<CrewRenderState> {
    public enum Style { WALKER, CAPTAIN, FLOATER, CANDLE_SKULL }

    private final Style style;
    private final ModelPart body, head, leftArm, rightArm, leftLeg, rightLeg;
    private final ModelPart jaw;
    private final ModelPart[] candles;

    public ShipCrewModel(ModelPart root, Style style) {
        super(root, RenderTypes::entityTranslucent);
        this.style = style;
        ModelPart r = root.getChild("root");
        this.body = r.getChild("body");
        this.head = this.body.getChild("head");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.leftLeg = r.getChild("left_leg");
        this.rightLeg = r.getChild("right_leg");
        if (style == Style.CANDLE_SKULL) {
            this.jaw = this.head.getChild("jaw");
            this.candles = new ModelPart[LanternWispLayer.CANDLES];
            for (int i = 0; i < this.candles.length; i++) {
                this.candles[i] = this.body.getChild("candle" + i);
            }
        } else {
            this.jaw = null;
            this.candles = new ModelPart[0];
        }
    }

    @Override
    public void setupAnim(CrewRenderState s) {
        super.setupAnim(s);
        float age = s.ageInTicks + s.phase;
        float headYaw = Mth.clamp(s.yRot, -60.0F, 60.0F) * Mth.DEG_TO_RAD;
        float headPitch = s.xRot * Mth.DEG_TO_RAD;
        switch (this.style) {
            case WALKER -> this.shamble(s, age, headYaw, headPitch);
            case CAPTAIN -> this.captain(s, age, headYaw, headPitch);
            case FLOATER -> {
                this.body.y += Mth.sin(age * 0.09F) * 1.5F;
                this.body.yRot += Mth.sin(age * 0.03F) * 0.3F;
                this.head.yRot += headYaw * 0.5F;
            }
            case CANDLE_SKULL -> this.candleSkull(age, headYaw, headPitch);
        }
    }

    private void candleSkull(float age, float headYaw, float headPitch) {
        // the whole wisp drifts; the skull bobs on its own beat inside the ring and turns to look
        this.body.y += Mth.sin(age * 0.07F) * 1.2F;
        this.head.y += Mth.sin(age * 0.13F + 1.3F) * 0.8F;
        this.head.yRot += headYaw * 0.6F;
        this.head.xRot += headPitch * 0.4F + Mth.sin(age * 0.07F + 0.5F) * 0.06F;
        this.head.zRot += Mth.sin(age * 0.05F) * 0.06F;
        // the jaw hangs a little open and chatters now and then
        float chatter = Mth.sin(age * 0.6F) * Math.max(0.0F, Mth.sin(age * 0.045F) - 0.6F);
        this.jaw.xRot += 0.14F + chatter * 0.5F;
        // the candle ring turns slowly; each candle rides the tilted ring upright, with a little float of its own
        float spin = age * 0.025F;
        for (int i = 0; i < this.candles.length; i++) {
            float a = LanternWispLayer.CANDLE_ANGLE[i] + spin;
            ModelPart c = this.candles[i];
            c.x = Mth.cos(a) * LanternWispLayer.RING_R;
            c.z = Mth.sin(a) * LanternWispLayer.RING_R;
            c.y = LanternWispLayer.RING_Y - LanternWispLayer.RING_TILT * Mth.sin(a + LanternWispLayer.RING_TILT_PHASE)
                + Mth.sin(age * 0.11F + i * 1.7F) * 0.35F;
        }
    }

    private void shamble(CrewRenderState s, float age, float headYaw, float headPitch) {
        float pos = s.walkAnimationPos * 0.55F;
        float spd = Mth.clamp(s.walkAnimationSpeed, 0.0F, 1.0F);
        // the stiff leg swings wide, the bad one drags short and turned out
        this.leftLeg.xRot += Mth.cos(pos) * 1.1F * spd;
        this.rightLeg.xRot += Mth.cos(pos + Mth.PI) * 0.45F * spd;
        this.rightLeg.zRot += 0.1F;
        this.rightLeg.yRot += 0.15F;
        // the lurch: a forward pitch on the heavy step, a rock to the side between
        float heavy = Mth.sin(pos);
        heavy = heavy > 0.0F ? heavy * heavy * heavy : 0.0F;
        this.body.xRot += 0.22F + heavy * 0.3F * spd;
        this.body.zRot += Mth.sin(pos * 0.5F) * 0.2F * spd + Mth.sin(age * 0.045F) * 0.05F;
        this.body.y += heavy * 0.8F * spd;
        // arms hang forward and swing late
        this.leftArm.xRot += -0.35F + Mth.cos(pos + Mth.PI - 0.6F) * 0.5F * spd;
        this.rightArm.xRot += -0.15F + Mth.cos(pos - 0.6F) * 0.3F * spd + Mth.sin(age * 0.07F) * 0.08F;
        this.leftArm.zRot += -0.08F - Mth.sin(age * 0.05F) * 0.05F;
        this.rightArm.zRot += 0.12F;
        // the head lolls and only half follows the look
        this.head.zRot += Mth.sin(age * 0.035F) * 0.3F;
        this.head.xRot += headPitch * 0.5F - 0.15F;
        this.head.yRot += headYaw * 0.6F;
    }

    private void captain(CrewRenderState s, float age, float headYaw, float headPitch) {
        this.body.y += Mth.sin(age * 0.08F) * 1.2F;
        this.body.xRot += 0.05F;
        this.head.yRot += headYaw;
        this.head.xRot += headPitch;
        this.leftArm.zRot += -0.15F - Mth.sin(age * 0.06F) * 0.06F;
        this.rightArm.zRot += 0.15F + Mth.sin(age * 0.06F) * 0.06F;
        float a = s.attackAge;
        switch (s.attack) {
            case PaleWraithCaptain.HOOK -> {
                float wind = Mth.clamp(a / 15.0F, 0.0F, 1.0F);
                this.rightArm.xRot += a < 15.0F ? -2.6F * wind : -1.4F;
            }
            case PaleWraithCaptain.CANNONS -> {
                this.leftArm.zRot += -1.3F;
                this.rightArm.zRot += 1.3F;
            }
            case PaleWraithCaptain.TAIL -> {
                float spin = Mth.clamp((a - 8.0F) / 8.0F, 0.0F, 1.0F);
                this.body.yRot += spin * Mth.TWO_PI;
            }
            case PaleWraithCaptain.CHAINS -> {
                this.leftArm.xRot += -2.8F;
                this.rightArm.xRot += -2.8F;
            }
            case PaleWraithCaptain.SINK -> this.body.xRot += 0.4F;
            default -> {
            }
        }
    }
}
