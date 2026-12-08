package madoku.craft.mixin.mob;

import madoku.craft.java.mob.MobAppearanceRenderManager;
import madoku.craft.java.mob.MobVariantClient;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractZombieRenderer.class)
public abstract class ZombieRendererMixin {
	@Inject(
		method = "getTextureLocation",
		at = @At("RETURN"),
		cancellable = true
	)
	private void madokuCraft$useVariantTexture(
		Zombie entity,
		CallbackInfoReturnable<ResourceLocation> callbackInfo
	) {
		ResourceLocation texture = MobAppearanceRenderManager.texture("minecraft:zombie", MobVariantClient.getVariantKey(entity.getUUID()));
		if (texture != null) {
			callbackInfo.setReturnValue(texture);
		}
	}
}
