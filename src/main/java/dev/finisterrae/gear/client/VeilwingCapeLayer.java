package dev.finisterrae.gear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.finisterrae.FinisTerrae;
import dev.finisterrae.gear.RareGearEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Draws the Veilwing Cape on a player or mannequin wearing it in the Curios back slot, on vanilla's own cape model so it
 * sways and lifts like a skin cape. The texture is laid out like a skin cape (64 x 32). It is read straight from
 * textures/entity/equipment/veilwing_cape.png: an equipment asset can't place it there, since 26.1 equipment layers
 * resolve to textures/entity/equipment/&lt;layer type&gt;/&lt;name&gt;.png and no layer type is a cape.
 */
public class VeilwingCapeLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public static final Identifier TEXTURE = FinisTerrae.id("textures/entity/equipment/veilwing_cape.png");
    private final HumanoidModel<AvatarRenderState> model;

    public VeilwingCapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, EntityModelSet models) {
        super(parent);
        this.model = new PlayerCapeModel(models.bakeLayer(ModelLayers.PLAYER_CAPE));
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible || !wearing(state.id)) {
            return;
        }
        pose.pushPose();
        if (!state.chestEquipment.isEmpty()) {
            pose.translate(0.0F, -0.053125F, 0.06875F);   // clear of a chestplate, as vanilla moves a skin cape
        }
        pose.translate(0.0F, 0.0F, 0.01F);                // a hair behind a skin cape, so the two never flicker
        collector.submitModel(this.model, state, pose, RenderTypes.entityCutout(TEXTURE), light, OverlayTexture.NO_OVERLAY,
            state.outlineColor, null);
        pose.popPose();
    }

    private static boolean wearing(int id) {
        Minecraft mc = Minecraft.getInstance();
        Entity entity = mc.level == null ? null : mc.level.getEntity(id);
        if (!(entity instanceof LivingEntity living)) {
            return false;
        }
        return com.fundamentum.slots.Slots.shown(living, "back").is(dev.finisterrae.gear.FTRareGear.VEILWING_CAPE.get());
    }
}
