package madoku.craft.java.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.resources.ResourceLocation;

/** Spider eyes layer that can select a configured texture per render state. */
public final class SpiderVariantEyesLayer extends EyesLayer<Spider, SpiderModel<Spider>> {
	private static final ResourceLocation DEFAULT_EYES = ResourceLocation.withDefaultNamespace("textures/entity/spider_eyes.png");
	private static final RenderType DEFAULT_RENDER_TYPE = RenderType.eyes(DEFAULT_EYES);

	public SpiderVariantEyesLayer(RenderLayerParent<Spider, SpiderModel<Spider>> parent) {
		super(parent);
	}

	@Override
	public void render(
		PoseStack poseStack,
		MultiBufferSource buffer,
		int packedLight,
		Spider entity,
		float limbSwing,
		float limbSwingAmount,
		float ageInTicks,
		float netHeadYaw,
		float headPitch,
		float partialTick
	) {
		ResourceLocation eyes = resolveEyes(entity);
		if (eyes == null) return;
		getParentModel().prepareMobModel(entity, limbSwing, limbSwingAmount, ageInTicks);
		getParentModel().setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		getParentModel().renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(eyes)), packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F), 0xFFFFFFFF);
	}

	@Override
	public RenderType renderType() {
		return DEFAULT_RENDER_TYPE;
	}

	private static ResourceLocation resolveEyes(Spider entity) {
		return MobAppearanceRenderManager.eyes("minecraft:spider", MobVariantClient.getVariantKey(entity.getUUID()));
	}
}
