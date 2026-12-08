package madoku.craft.mixin.mob;

import java.util.List;

import madoku.craft.java.mob.LivingEntityRendererLayersAccess;
import madoku.craft.java.mob.MobAppearanceRenderManager;
import madoku.craft.java.mob.MobRendererLayerManager;
import madoku.craft.java.mob.MobVariantClient;
import madoku.craft.java.mob.SpiderVariantEyesLayer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SpiderEyesLayer;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpiderRenderer.class)
public abstract class SpiderRendererMixin {
	@Inject(
		method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;Lnet/minecraft/client/model/geom/ModelLayerLocation;)V",
		at = @At("TAIL")
	)
	private void madokuCraft$replaceSpiderEyesLayer(
		EntityRendererProvider.Context context,
		ModelLayerLocation modelLayerLocation,
		CallbackInfo callbackInfo
	) {
		@SuppressWarnings("unchecked")
		RenderLayerParent<Spider, SpiderModel<Spider>> parent =
			(RenderLayerParent<Spider, SpiderModel<Spider>>) (RenderLayerParent<?, ?>) this;
		@SuppressWarnings("unchecked")
		List<RenderLayer<Spider, SpiderModel<Spider>>> layers =
			(List<RenderLayer<Spider, SpiderModel<Spider>>>) (List<?>)
				((LivingEntityRendererLayersAccess) (Object) this).madokuCraft$getLayers();
		MobRendererLayerManager.replaceFirst(layers, SpiderEyesLayer.class, new SpiderVariantEyesLayer(parent));
	}

	@Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true)
	private void madokuCraft$useVariantTexture(
		Spider entity,
		CallbackInfoReturnable<ResourceLocation> callbackInfo
	) {
		ResourceLocation texture = MobAppearanceRenderManager.texture("minecraft:spider", MobVariantClient.getVariantKey(entity.getUUID()));
		if (texture != null) {
			callbackInfo.setReturnValue(texture);
		}
	}
}
