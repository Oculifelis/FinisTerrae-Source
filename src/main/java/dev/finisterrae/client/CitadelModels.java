package dev.finisterrae.client;

import dev.finisterrae.FinisTerrae;
import java.util.ArrayList;
import java.util.List;
import dev.finisterrae.port.client.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public final class CitadelModels {
    private CitadelModels() {}

    private static ModelLayerLocation layer(String id) {
        return new ModelLayerLocation(FinisTerrae.id(id), "main");
    }

    /** walk cycle phase and strength, 0..1 */
    private static float speed(CitadelState s) {
        return Math.min(1.0F, s.walkAnimationSpeed);
    }

    /** turn a head toward where the mob looks */
    private static void look(ModelPart head, CitadelState s, float share) {
        head.yRot += s.yRot * Mth.DEG_TO_RAD * share;
        head.xRot += s.xRot * Mth.DEG_TO_RAD * share;
    }

    /** a swing that rises then falls over one attack */
    private static float swing(CitadelState s) {
        return Mth.sin(s.attack * Mth.PI);
    }

    /** Voidslate Sentinel: a sword-and-shield knight. The shield on its back hangs from a cape bone that swings back as it walks. */
    public static final class Sentinel extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("voidslate_sentinel");
        private final ModelPart inner, hips, legL, legR, torso, head, armL, armR, cape, sword;

        public Sentinel(ModelPart root) {
            super(root);
            ModelPart r = root.getChild("root").getChild("root");
            this.inner = r;
            this.hips = r.getChild("hips");
            this.legL = this.hips.getChild("leg_l");
            this.legR = this.hips.getChild("leg_r");
            this.torso = this.hips.getChild("torso");
            this.head = this.torso.getChild("head");
            this.armL = this.torso.getChild("arm_l");
            this.armR = this.torso.getChild("arm_r");
            this.cape = this.torso.getChild("cape");
            this.sword = r.getChild("sword");
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks, walk = s.walkAnimationPos * 0.5F, spd = speed(s), hit = swing(s);
            float step = Mth.cos(walk) * 0.7F * spd;
            // the layer's feet sit 9 px above its origin; drop the whole figure onto the ground
            this.inner.y += 9.0F;
            this.legL.xRot += step;
            this.legR.xRot -= step;
            this.hips.y += Math.abs(Mth.sin(walk)) * -1.0F * spd + Mth.sin(age * 0.06F) * 0.3F;
            this.torso.xRot += Mth.sin(age * 0.06F) * 0.02F + hit * 0.25F;
            this.armL.xRot += -step * 0.4F + Mth.sin(age * 0.06F) * 0.03F;
            this.armR.xRot += step * 0.4F - hit * 0.6F;
            look(this.head, s, 0.7F);
            // the cape: a spring that trails movement (worked out per tick on the mob), plus a slight flutter and step bounce
            this.cape.xRot += s.capeX + Mth.sin(age * 0.11F) * 0.03F + Mth.sin(walk * 2.0F) * 0.04F * spd;
            this.cape.zRot += s.capeZ;
            this.sword.y += Mth.sin(age * 0.06F) * 0.3F - Math.abs(Mth.sin(walk)) * spd;
            this.sword.xRot += hit * 0.5F + step * 0.1F;
        }
    }

    /** Voidslate Beam Sentinel: a floating fist golem. Its arm links are drawn by {@link BeamLinkLayer} while it fires. */
    public static final class BeamSentinel extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("voidslate_beam_sentinel");
        private final ModelPart body, fistL, fistR, shL, shR;
        private final List<ModelPart> bodyPath;

        public BeamSentinel(ModelPart root) {
            super(root);
            ModelPart r1 = root.getChild("root"), r2 = r1.getChild("root");
            this.body = r2.getChild("body");
            this.bodyPath = List.of(root, r1, r2, this.body);
            this.fistL = this.body.getChild("fist_l");
            this.fistR = this.body.getChild("fist_r");
            this.shL = this.body.getChild("sh_l");
            this.shR = this.body.getChild("sh_r");
        }

        /** the parts from the model root down to the body, outermost first */
        public List<ModelPart> bodyPath() {
            return this.bodyPath;
        }

        /** a child of the body (sh_l, sh_r, fist_l, fist_r) */
        public ModelPart part(String name) {
            return this.body.getChild(name);
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks, walk = s.walkAnimationPos * 0.5F, spd = speed(s);
            this.body.y += Mth.sin(age * 0.07F) * 0.8F;
            this.body.zRot += Mth.sin(walk) * 0.06F * spd;
            this.body.yRot += s.yRot * Mth.DEG_TO_RAD * 0.3F;
            this.fistL.y += Mth.sin(age * 0.09F) * 1.2F;
            this.fistR.y += Mth.sin(age * 0.09F + 2.0F) * 1.2F;
            this.fistL.xRot += Mth.cos(walk) * 0.25F * spd;
            this.fistR.xRot -= Mth.cos(walk) * 0.25F * spd;
            this.shL.zRot += Mth.sin(age * 0.07F) * 0.03F;
            this.shR.zRot -= Mth.sin(age * 0.07F) * 0.03F;
        }
    }

    /** Chain Warden: a chained serpent. Its segments wave side to side, the shackle chains sway and the jaw works. */
    public static final class ChainWarden extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("chain_warden");
        private final ModelPart[] segs = new ModelPart[9];
        private final ModelPart base, head, jaw;
        private final List<ModelPart> chains = new ArrayList<>();

        public ChainWarden(ModelPart root) {
            super(root);
            ModelPart p = root.getChild("root");
            this.base = p;
            for (int i = 0; i < 9; i++) {
                p = p.getChild("seg" + i);
                this.segs[i] = p;
            }
            this.head = p.getChild("head");
            this.jaw = this.head.getChild("jaw");
            for (int i : new int[] {2, 4, 6}) {
                for (String side : new String[] {"l", "r"}) {
                    this.chains.add(this.segs[i].getChild("cuff" + i + side).getChild("cuff" + i + side + "_m"));
                }
            }
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks, walk = s.walkAnimationPos, spd = speed(s), hit = swing(s);
            float amp = 0.05F + 0.07F * spd;
            // the body runs 9 blocks nose to tail; centre that length on the entity so the hitbox sits round it
            this.base.z += 13.0F;
            for (int i = 1; i < 9; i++) {
                this.segs[i].yRot += Mth.sin(age * 0.08F + walk * 0.5F - i * 0.7F) * amp;
                this.segs[i].xRot += Mth.sin(age * 0.05F - i * 0.5F) * 0.015F;
            }
            this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.4F;
            this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.3F - hit * 0.2F;
            this.jaw.xRot += Mth.sin(age * 0.05F) * 0.06F + hit * 0.45F;
            for (int i = 0; i < this.chains.size(); i++) {
                this.chains.get(i).xRot += Mth.sin(age * 0.1F + i * 1.3F) * 0.15F;
                this.chains.get(i).zRot += Mth.sin(age * 0.07F + i) * 0.08F;
            }
        }
    }

    /** Reliquary Warden: a floating shrine. The tiers turn against each other, the halos wheel and the hands drift. */
    public static final class Reliquary extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("reliquary_warden");
        private final ModelPart body, t1, t2, t3, head, halo, haloIn, handL, handR;
        private final ModelPart[] lamps = new ModelPart[4];

        public Reliquary(ModelPart root) {
            super(root);
            this.body = root.getChild("root").getChild("body");
            this.t1 = this.body.getChild("t1");
            this.t2 = this.body.getChild("t2");
            this.t3 = this.body.getChild("t3");
            this.head = this.body.getChild("head");
            this.halo = this.head.getChild("halo");
            this.haloIn = this.head.getChild("halo_in");
            this.handL = this.body.getChild("hand_l");
            this.handR = this.body.getChild("hand_r");
            for (int i = 0; i < 4; i++) {
                this.lamps[i] = this.t2.getChild("lamp" + i).getChild("lamp" + i + "_l");
            }
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks, spd = speed(s);
            this.body.y += Mth.sin(age * 0.05F) * 1.5F;
            this.body.xRot += spd * 0.08F;
            this.t1.yRot += age * 0.01F;
            this.t2.yRot -= age * 0.008F;
            this.t3.yRot += age * 0.012F;
            this.halo.zRot += age * 0.03F;
            this.haloIn.zRot -= age * 0.045F;
            look(this.head, s, 0.5F);
            this.handL.y += Mth.sin(age * 0.07F) * 1.5F;
            this.handR.y += Mth.sin(age * 0.07F + 1.6F) * 1.5F;
            this.handL.zRot += Mth.sin(age * 0.05F) * 0.05F;
            this.handR.zRot -= Mth.sin(age * 0.05F) * 0.05F;
            for (int i = 0; i < 4; i++) {
                this.lamps[i].xRot += Mth.sin(age * 0.08F + i) * 0.08F;
            }
        }
    }

    /** Husk Knight: a long-legged hollow knight with a sword in its right hand. */
    public static final class HuskKnight extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("husk_knight");
        private final ModelPart hips, legL, legR, torso, head, armL, armR;

        public HuskKnight(ModelPart root) {
            super(root);
            this.hips = root.getChild("root").getChild("hips");
            this.legL = this.hips.getChild("leg_l");
            this.legR = this.hips.getChild("leg_r");
            this.torso = this.hips.getChild("torso");
            this.head = this.torso.getChild("head");
            this.armL = this.torso.getChild("arm_l");
            this.armR = this.torso.getChild("arm_r");
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks, walk = s.walkAnimationPos * 0.6F, spd = speed(s), hit = swing(s);
            float step = Mth.cos(walk) * 0.8F * spd;
            this.legL.xRot += step;
            this.legR.xRot -= step;
            this.hips.y += -Math.abs(Mth.sin(walk)) * 1.0F * spd + Mth.sin(age * 0.07F) * 0.3F;
            this.torso.xRot += Mth.sin(age * 0.07F) * 0.03F;
            this.armL.xRot += -step * 0.6F + Mth.sin(age * 0.07F) * 0.04F;
            this.armR.xRot += step * 0.3F - hit * 1.4F;
            this.armR.zRot += hit * 0.2F;
            look(this.head, s, 0.8F);
        }
    }

    /** Chained Thrall: a hunched prisoner under a yoke, dragging a ball on a chain. */
    public static final class Thrall extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("chained_thrall");
        private final ModelPart hips, legL, legR, torso, yoke, head;

        public Thrall(ModelPart root) {
            super(root);
            this.hips = root.getChild("root").getChild("hips");
            this.legL = this.hips.getChild("leg_l");
            this.legR = this.hips.getChild("leg_r");
            this.torso = this.hips.getChild("torso");
            this.yoke = this.torso.getChild("yoke");
            this.head = this.yoke.getChild("head");
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks, walk = s.walkAnimationPos * 0.6F, spd = speed(s), hit = swing(s);
            float step = Mth.cos(walk) * 0.6F * spd;
            this.legL.xRot += step;
            this.legR.xRot -= step;
            this.hips.y += -Math.abs(Mth.sin(walk)) * 0.6F * spd;
            this.torso.xRot += Mth.sin(age * 0.08F) * 0.04F + hit * 0.35F;
            this.torso.zRot += Mth.sin(walk) * 0.08F * spd;
            this.yoke.zRot += Mth.sin(walk) * 0.05F * spd;
            look(this.head, s, 0.5F);
        }
    }

    /** Gloomshell: an armoured crawler. Eight legs step in two alternating sets, the mandibles work. */
    public static final class Gloomshell extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("gloomshell");
        private final ModelPart body, head, mandL, mandR, tail;
        private final ModelPart[] legs = new ModelPart[8];

        public Gloomshell(ModelPart root) {
            super(root);
            this.body = root.getChild("root").getChild("body");
            this.head = this.body.getChild("head");
            this.mandL = this.head.getChild("mand_l");
            this.mandR = this.head.getChild("mand_r");
            this.tail = this.body.getChild("tail");
            for (int i = 0; i < 8; i++) {
                this.legs[i] = this.body.getChild("leg" + i);
            }
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks, walk = s.walkAnimationPos * 1.2F, spd = speed(s), hit = swing(s);
            for (int i = 0; i < 8; i++) {
                // even legs sit on +x; sets alternate so each side ripples front to back
                boolean right = i % 2 == 0;
                float phase = ((i / 2) % 2 == 0) == right ? 0.0F : Mth.PI;
                float c = Mth.cos(walk + phase), sn = Mth.sin(walk + phase);
                this.legs[i].yRot += c * 0.35F * spd;
                float lift = Math.max(0.0F, sn) * 0.3F * spd;
                this.legs[i].zRot += right ? lift : -lift;
            }
            this.body.y += Mth.sin(age * 0.09F) * 0.2F;
            this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.3F;
            float jaw = Mth.sin(age * 0.12F) * 0.08F + hit * 0.5F;
            this.mandL.yRot -= jaw;
            this.mandR.yRot += jaw;
            this.tail.xRot += Mth.sin(age * 0.06F) * 0.05F;
        }
    }

    /** Orrery: a core inside four spiked rings. Each ring turns in its own plane at its own speed; the flames ride the spikes. */
    public static final class Orrery extends EntityModel<CitadelState> {
        public static final ModelLayerLocation LAYER = layer("orrery");
        private static final String[] RINGS = {"inner", "mid", "outer", "grand"};
        private static final float[] SPIN = {0.03F, -0.022F, 0.016F, -0.011F};
        private final ModelPart core;
        private final List<List<ModelPart>> parts = new ArrayList<>();
        private final List<float[]> rest = new ArrayList<>();

        public Orrery(ModelPart root) {
            super(root);
            this.core = root.getChild("root").getChild("core");
            for (String name : RINGS) {
                ModelPart ring = this.core.getChild("ring_" + name);
                List<ModelPart> list = new ArrayList<>();
                for (String kind : new String[] {"_s", "_x"}) {
                    for (int i = 0; ring.hasChild("ring_" + name + kind + i); i++) {
                        list.add(ring.getChild("ring_" + name + kind + i));
                    }
                }
                float[] z = new float[list.size()];
                for (int i = 0; i < z.length; i++) {
                    z[i] = list.get(i).zRot;
                }
                this.parts.add(list);
                this.rest.add(z);
            }
        }

        @Override
        public void setupAnim(CitadelState s) {
            super.setupAnim(s);
            float age = s.ageInTicks;
            this.core.y += Mth.sin(age * 0.05F) * 2.0F;
            for (int r = 0; r < RINGS.length; r++) {
                float turn = age * SPIN[r];
                List<ModelPart> list = this.parts.get(r);
                float[] z = this.rest.get(r);
                for (int i = 0; i < z.length; i++) {
                    list.get(i).zRot = z[i] + turn;
                }
            }
        }
    }
}
