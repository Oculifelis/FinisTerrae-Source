package dev.finisterrae.gear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.gear.RareGearEvents;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * Draws the Veilwing Cape on a player wearing it in the Curios back slot, on the player model's own cloak part with
 * vanilla's cape sway, so it lifts like a skin cape. The texture is laid out like a skin cape (64 x 32), read from
 * textures/entity/equipment/veilwing_cape.png.
 */
public class VeilwingCapeLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public static final ResourceLocation TEXTURE = FinisTerrae.id("textures/entity/equipment/veilwing_cape.png");

    public VeilwingCapeLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float pt, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || !com.fundamentum.slots.Slots.shown(player, "back").is(dev.finisterrae.gear.FTRareGear.VEILWING_CAPE.get())) {
            return;
        }
        pose.pushPose();
        if (!player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            pose.translate(0.0F, -0.053125F, 0.06875F);   // clear of a chestplate
        }
        pose.translate(0.0F, 0.0F, 0.125F + 0.01F);       // vanilla cape offset, a hair behind a skin cape
        double dx = Mth.lerp(pt, player.xCloakO, player.xCloak) - Mth.lerp(pt, player.xo, player.getX());
        double dy = Mth.lerp(pt, player.yCloakO, player.yCloak) - Mth.lerp(pt, player.yo, player.getY());
        double dz = Mth.lerp(pt, player.zCloakO, player.zCloak) - Mth.lerp(pt, player.zo, player.getZ());
        float body = Mth.rotLerp(pt, player.yBodyRotO, player.yBodyRot);
        double sin = Mth.sin(body * Mth.DEG_TO_RAD), cos = -Mth.cos(body * Mth.DEG_TO_RAD);
        float lift = Mth.clamp((float) dy * 10.0F, -6.0F, 32.0F);
        float back = Mth.clamp((float) (dx * sin + dz * cos) * 100.0F, 0.0F, 150.0F);
        float side = Mth.clamp((float) (dx * cos - dz * sin) * 100.0F, -20.0F, 20.0F);
        float bob = Mth.lerp(pt, player.oBob, player.bob);
        lift += Mth.sin(Mth.lerp(pt, player.walkDistO, player.walkDist) * 6.0F) * 32.0F * bob;
        if (player.isCrouching()) {
            lift += 25.0F;
        }
        pose.mulPose(Axis.XP.rotationDegrees(6.0F + back / 2.0F + lift));
        pose.mulPose(Axis.ZP.rotationDegrees(side / 2.0F));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - side / 2.0F));
        this.getParentModel().renderCloak(pose, buffers.getBuffer(RenderType.entityCutout(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
