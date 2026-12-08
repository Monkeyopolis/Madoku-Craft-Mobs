package madoku.craft.mixin.mob;

import madoku.craft.java.mob.EntityBehaviorsManager;

import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Explosion.class)
public abstract class ServerExplosionBlockRadiusMixin {
	@Shadow
	@Final
	private float radius;

	@Redirect(
		method = "explode",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/world/level/Explosion;radius:F"
		)
	)
	private float madokuCraft$useGriefOnlyRadius(Explosion explosion) {
		if (!(explosion.getDirectSourceEntity() instanceof net.minecraft.world.entity.monster.Creeper creeper)
			|| !EntityBehaviorsManager.CreeperBehavior.shouldUseMobExplodeBehavior(creeper)) {
			return radius;
		}
		return EntityBehaviorsManager.CreeperBehavior.resolveGriefExplosionRadius((Explosion) (Object) this, radius);
	}
}
