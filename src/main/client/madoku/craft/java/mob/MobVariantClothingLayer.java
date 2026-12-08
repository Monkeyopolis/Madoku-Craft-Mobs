package madoku.craft.java.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;

/** Delegates a vanilla clothing layer unless the active variant supplies custom armor. */
public final class MobVariantClothingLayer<S extends Mob & RangedAttackMob, M extends EntityModel<S>>
		extends RenderLayer<S, M> {
	private final RenderLayer<S, M> vanillaLayer;
	private final String mobId;

	public MobVariantClothingLayer(
		RenderLayerParent<S, M> parent,
		RenderLayer<S, M> vanillaLayer,
		String mobId
	) {
		super(parent);
		this.vanillaLayer = vanillaLayer;
		this.mobId = mobId;
	}

	@Override
	public void render(
		PoseStack poseStack,
		MultiBufferSource buffer,
		int packedLight,
		S state,
		float limbSwing,
		float limbSwingAmount,
		float ageInTicks,
		float netHeadYaw,
		float headPitch,
		float partialTick
	) {
		String variantKey = MobVariantClient.getVariantKey(state.getUUID());
		if (MobAppearanceRenderManager.armor(mobId, variantKey) == null) {
			vanillaLayer.render(poseStack, buffer, packedLight, state, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick);
		}
	}
}
