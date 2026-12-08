package madoku.craft.mixin.mob;

import java.util.List;

import madoku.craft.java.mob.LivingEntityRendererLayersAccess;
import madoku.craft.java.mob.MobAppearanceRenderManager;
import madoku.craft.java.mob.MobRendererLayerManager;
import madoku.craft.java.mob.MobVariantClothingLayer;
import madoku.craft.java.mob.MobVariantClient;
import madoku.craft.java.mob.SkeletonVariantArmorLayer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.StrayRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StrayRenderer.class)
public abstract class StrayRendererMixin {
	@Inject(
		method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V",
		at = @At("TAIL")
	)
	private void madokuCraft$addVariantArmorLayer(
		EntityRendererProvider.Context context,
		CallbackInfo callbackInfo
	) {
		@SuppressWarnings("unchecked")
		RenderLayerParent<Stray, SkeletonModel<Stray>> parent =
			(RenderLayerParent<Stray, SkeletonModel<Stray>>) (RenderLayerParent<?, ?>) this;
		@SuppressWarnings("unchecked")
		List<RenderLayer<Stray, SkeletonModel<Stray>>> layers =
			(List<RenderLayer<Stray, SkeletonModel<Stray>>>) (List<?>)
				((LivingEntityRendererLayersAccess) (Object) this).madokuCraft$getLayers();
		MobRendererLayerManager.wrapFirst(
			layers,
			SkeletonClothingLayer.class,
			vanillaLayer -> new MobVariantClothingLayer<>(parent, vanillaLayer, "minecraft:stray")
		);
		MobRendererLayerManager.addIfAbsent(
			layers,
			SkeletonVariantArmorLayer.class,
			new SkeletonVariantArmorLayer<>(parent, context.getModelSet(), ModelLayers.STRAY_OUTER_LAYER, "minecraft:stray")
		);
	}

	@Inject(
		method = "getTextureLocation",
		at = @At("RETURN"),
		cancellable = true
	)
	private void madokuCraft$useVariantTexture(
		Stray entity,
		CallbackInfoReturnable<ResourceLocation> callbackInfo
	) {
		ResourceLocation texture = MobAppearanceRenderManager.texture("minecraft:stray", MobVariantClient.getVariantKey(entity.getUUID()));
		if (texture != null) {
			callbackInfo.setReturnValue(texture);
		}
	}
}
