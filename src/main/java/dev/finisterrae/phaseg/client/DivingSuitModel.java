package dev.finisterrae.phaseg.client;

import dev.finisterrae.FinisTerrae;
import dev.finisterrae.phaseg.FTPhaseG;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

public class DivingSuitModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(FinisTerrae.id("void_diving_suit"), "main");
    public static final ModelLayerLocation LAYER_STAND = new ModelLayerLocation(FinisTerrae.id("void_diving_suit"), "armor_stand");

    /** name, bone, piece (0 helmet, 1 chestplate, 2 leggings, 3 boots), origin, size, u, v, mirror */
    private record P(String name, String bone, int piece, float x, float y, float z, float w, float h, float d, int u, int v, boolean mirror) {}

    private static final P[] PARTS = {
        new P("visor_top", "head", 0, -5, -7.75F, -6, 10, 1, 1, 0, 0, false),
        new P("visor_bottom", "head", 0, -5, -2.75F, -6, 10, 1, 1, 0, 2, false),
        new P("visor_right", "head", 0, -5, -6.75F, -6, 1, 4, 1, 22, 0, false),
        new P("visor_left", "head", 0, 4, -6.75F, -6, 1, 4, 1, 26, 0, false),
        new P("port_right", "head", 0, -6, -6, -3.25F, 1, 4, 4, 30, 0, false),
        new P("port_left", "head", 0, 5, -6, -3.25F, 1, 4, 4, 30, 0, true),
        new P("tank_right", "body", 1, -4, 0.5F, 3, 3, 9, 2, 0, 5, false),
        new P("tank_left", "body", 1, 1, 0.5F, 3, 3, 9, 2, 0, 5, true),
        new P("belt", "body", 1, -3.5F, 7.2F, -4, 7, 1, 1, 10, 8, false),
        new P("buckle", "body", 1, -1, 6.7F, -4.5F, 2, 2, 1, 40, 0, false),
        new P("knee_right", "right_leg", 2, -2, 3.8F, -3.5F, 4, 2, 1, 0, 18, false),
        new P("knee_left", "left_leg", 2, -2, 3.8F, -3.5F, 4, 2, 1, 0, 18, true),
        new P("lamp_right", "right_leg", 3, -1, 6.8F, -4, 2, 2, 1, 10, 18, false),
        new P("lamp_left", "left_leg", 3, -1, 6.8F, -4, 2, 2, 1, 10, 18, true),
    };

    private final ModelPart[] parts;

    public DivingSuitModel(ModelPart root) {
        super(root);
        this.parts = new ModelPart[PARTS.length];
        for (int i = 0; i < PARTS.length; i++) {
            this.parts[i] = root.getChild(PARTS[i].bone).getChild(PARTS[i].name);
        }
    }

    /** @param stand armour stand bones (head one pixel lower, legs at 11) */
    public static LayerDefinition createLayer(boolean stand) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0, stand ? 1 : 0, 0));
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0, stand ? 1 : 0, 0));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        PartDefinition rl = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, stand ? 11 : 12, 0));
        PartDefinition ll = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, stand ? 11 : 12, 0));
        for (P p : PARTS) {
            PartDefinition bone = switch (p.bone) {
                case "head" -> head;
                case "body" -> body;
                case "right_leg" -> rl;
                default -> ll;
            };
            CubeListBuilder c = CubeListBuilder.create().texOffs(p.u, p.v);
            if (p.mirror) {
                c = c.mirror();
            }
            bone.addOrReplaceChild(p.name, c.addBox(p.x, p.y, p.z, p.w, p.h, p.d), PartPose.ZERO);
        }
        return LayerDefinition.create(mesh, 64, 32);
    }

    static boolean wearing(LivingEntity e) {
        return is(e, EquipmentSlot.HEAD, FTPhaseG.VOID_DIVING_HELMET.get()) || is(e, EquipmentSlot.CHEST, FTPhaseG.VOID_DIVING_CHESTPLATE.get())
            || is(e, EquipmentSlot.LEGS, FTPhaseG.VOID_DIVING_LEGGINGS.get()) || is(e, EquipmentSlot.FEET, FTPhaseG.VOID_DIVING_BOOTS.get());
    }

    private static boolean is(LivingEntity e, EquipmentSlot slot, Item item) {
        return e.getItemBySlot(slot).is(item);
    }

    /** Poses come from the parent model (copyPropertiesTo, which also carries armour stand poses); this only picks the pieces worn. */
    void showWorn(LivingEntity e) {
        boolean[] on = {
            is(e, EquipmentSlot.HEAD, FTPhaseG.VOID_DIVING_HELMET.get()),
            is(e, EquipmentSlot.CHEST, FTPhaseG.VOID_DIVING_CHESTPLATE.get()),
            is(e, EquipmentSlot.LEGS, FTPhaseG.VOID_DIVING_LEGGINGS.get()),
            is(e, EquipmentSlot.FEET, FTPhaseG.VOID_DIVING_BOOTS.get()),
        };
        for (int i = 0; i < PARTS.length; i++) {
            this.parts[i].visible = on[PARTS[i].piece];
        }
    }
}
