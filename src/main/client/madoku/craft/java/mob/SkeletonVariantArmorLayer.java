package madoku.craft.java.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.resources.ResourceLocation;

/** Renders a configured frost overlay for skeleton variants. */
public final class SkeletonVariantArmorLayer<T extends AbstractSkeleton> extends RenderLayer<T, SkeletonModel<T>> {
	private final SkeletonModel<T> model;
	private final String mobId;

	public SkeletonVariantArmorLayer(
		RenderLayerParent<T, SkeletonModel<T>> parent,
		EntityModelSet modelSet
	) {
		this(parent, modelSet, ModelLayers.SKELETON, "minecraft:skeleton");
	}

	public SkeletonVariantArmorLayer(
		RenderLayerParent<T, SkeletonModel<T>> parent,
		EntityModelSet modelSet,
		ModelLayerLocation modelLayer,
		String mobId
	) {
		super(parent);
		this.model = new SkeletonModel<>(modelSet.bakeLayer(modelLayer));
		this.mobId = mobId;
	}

	@Override
	public void render(
		PoseStack poseStack,
		MultiBufferSource buffer,
		int packedLight,
		T entity,
		float limbSwing,
		float limbSwingAmount,
		float ageInTicks,
		float netHeadYaw,
		float headPitch,
		float partialTick
	) {
		ResourceLocation armor = MobAppearanceRenderManager.armor(mobId, MobVariantClient.getVariantKey(entity.getUUID()));
		if (armor == null) {
			return;
		}
		coloredCutoutModelCopyLayerRender(getParentModel(), model, armor, poseStack, buffer, packedLight, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, partialTick, 0xFFFFFFFF);
	}
}
