package madoku.craft.mixin.mob;

import java.util.List;

import madoku.craft.java.mob.EndermanVariantEyesLayer;
import madoku.craft.java.mob.LivingEntityRendererLayersAccess;
import madoku.craft.java.mob.MobAppearanceRenderManager;
import madoku.craft.java.mob.MobRendererLayerManager;
import madoku.craft.java.mob.MobVariantClient;
import net.minecraft.client.model.EndermanModel;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndermanRenderer.class)
public abstract class EndermanRendererMixin {
	@Inject(method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V", at = @At("TAIL"))
	private void madokuCraft$replaceEndermanEyesLayer(
		EntityRendererProvider.Context context,
		CallbackInfo callbackInfo
	) {
		@SuppressWarnings("unchecked")
		RenderLayerParent<EnderMan, EndermanModel<EnderMan>> parent =
			(RenderLayerParent<EnderMan, EndermanModel<EnderMan>>) (RenderLayerParent<?, ?>) this;
		@SuppressWarnings("unchecked")
		List<RenderLayer<EnderMan, EndermanModel<EnderMan>>> layers =
			(List<RenderLayer<EnderMan, EndermanModel<EnderMan>>>) (List<?>)
				((LivingEntityRendererLayersAccess) (Object) this).madokuCraft$getLayers();
		MobRendererLayerManager.replaceFirst(layers, EnderEyesLayer.class, new EndermanVariantEyesLayer(parent));
	}

	@Inject(
		method = "getTextureLocation",
		at = @At("RETURN"),
		cancellable = true
	)
	private void madokuCraft$useVariantTexture(
		EnderMan entity,
		CallbackInfoReturnable<ResourceLocation> callbackInfo
	) {
		ResourceLocation texture = MobAppearanceRenderManager.texture("minecraft:enderman", MobVariantClient.getVariantKey(entity.getUUID()));
		if (texture != null) {
			callbackInfo.setReturnValue(texture);
		}
	}
}
