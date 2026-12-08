package madoku.craft.java.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.resources.ResourceLocation;

/** Renders a configured energy-swirl armor texture for creeper variants. */
public final class CreeperVariantArmorLayer extends RenderLayer<Creeper, CreeperModel<Creeper>> {
	private final CreeperModel<Creeper> model;

	public CreeperVariantArmorLayer(
		RenderLayerParent<Creeper, CreeperModel<Creeper>> parent,
		EntityModelSet modelSet
	) {
		super(parent);
		model = new CreeperModel<>(modelSet.bakeLayer(ModelLayers.CREEPER_ARMOR));
	}

	@Override
	public void render(
		PoseStack poseStack,
		MultiBufferSource buffer,
		int packedLight,
		Creeper entity,
		float yRot,
		float xRot,
		float partialTick,
		float ageInTicks,
		float netHeadYaw,
		float headPitch
	) {
		String variantKey = MobVariantClient.getVariantKey(entity.getUUID());
		if (variantKey.isBlank()) {
			return;
		}
		ResourceLocation armor = MobAppearanceRenderManager.armor("minecraft:creeper", variantKey);
		if (armor == null) {
			return;
		}
		model.prepareMobModel(entity, 0.0F, 0.0F, partialTick);
		model.setupAnim(entity, 0.0F, 0.0F, ageInTicks, netHeadYaw, headPitch);
		coloredCutoutModelCopyLayerRender(
			getParentModel(),
			model,
			armor,
			poseStack,
			buffer,
			packedLight,
			entity,
			0.0F,
			0.0F,
			ageInTicks,
			netHeadYaw,
			headPitch,
			partialTick,
			0xFFFFFFFF
		);
	}
}
