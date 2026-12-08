package madoku.craft.mixin.mob;

import java.util.List;

import madoku.craft.java.mob.CreeperVariantArmorLayer;
import madoku.craft.java.mob.LivingEntityRendererLayersAccess;
import madoku.craft.java.mob.MobAppearanceRenderManager;
import madoku.craft.java.mob.MobRendererLayerManager;
import madoku.craft.java.mob.MobVariantClient;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreeperRenderer.class)
public abstract class CreeperRendererMixin {
	@Inject(
		method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V",
		at = @At("TAIL")
	)
	private void madokuCraft$addVariantArmorLayer(
		EntityRendererProvider.Context context,
		CallbackInfo callbackInfo
	) {
		@SuppressWarnings("unchecked")
		RenderLayerParent<Creeper, CreeperModel<Creeper>> parent =
			(RenderLayerParent<Creeper, CreeperModel<Creeper>>) (RenderLayerParent<?, ?>) this;
		@SuppressWarnings("unchecked")
		List<RenderLayer<Creeper, CreeperModel<Creeper>>> layers =
			(List<RenderLayer<Creeper, CreeperModel<Creeper>>>) (List<?>)
				((LivingEntityRendererLayersAccess) (Object) this).madokuCraft$getLayers();
		MobRendererLayerManager.addIfAbsent(
			layers,
			CreeperVariantArmorLayer.class,
			new CreeperVariantArmorLayer(parent, context.getModelSet())
		);
	}

	@Inject(
		method = "getTextureLocation",
		at = @At("RETURN"),
		cancellable = true
	)
	private void madokuCraft$useVariantTexture(
		Creeper entity,
		CallbackInfoReturnable<ResourceLocation> callbackInfo
	) {
		ResourceLocation texture = MobAppearanceRenderManager.texture("minecraft:creeper", MobVariantClient.getVariantKey(entity.getUUID()));
		if (texture != null) {
			callbackInfo.setReturnValue(texture);
		}
	}
}
