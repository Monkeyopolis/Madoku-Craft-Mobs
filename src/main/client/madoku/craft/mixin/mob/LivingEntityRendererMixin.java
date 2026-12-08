package madoku.craft.mixin.mob;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import madoku.craft.java.mob.MobIndicatorClient;
import madoku.craft.java.mob.LivingEntityRendererLayersAccess;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin implements LivingEntityRendererLayersAccess {
	@Shadow @Final protected List<?> layers;

	@Override
	public List<?> madokuCraft$getLayers() {
		return layers;
	}

	@Inject(
		method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
		at = @At("TAIL")
	)
	private void madokuCraft$submitMobIndicator(
		LivingEntity entity,
		float entityYaw,
		float partialTick,
		PoseStack poseStack,
		MultiBufferSource buffer,
		int packedLight,
		CallbackInfo callbackInfo
	) {
		MobIndicatorClient.render(entity, poseStack, buffer, packedLight);
	}
}
