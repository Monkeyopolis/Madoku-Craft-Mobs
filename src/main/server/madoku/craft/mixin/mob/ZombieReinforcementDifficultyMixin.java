package madoku.craft.mixin.mob;

import madoku.craft.java.mob.MobEntityManager;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Zombie.class)
public abstract class ZombieReinforcementDifficultyMixin {
	@Redirect(
		method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;getDifficulty()Lnet/minecraft/world/Difficulty;"
		)
	)
	private Difficulty madokuCraft$allowConfiguredReinforcementsOnAllNonPeacefulDifficulties(Level level) {
		Difficulty difficulty = level.getDifficulty();
		if (MobEntityManager.shouldAllowConfiguredZombieReinforcementsOnDifficulty(
			(Zombie) (Object) this,
			difficulty
		)) {
			return Difficulty.HARD;
		}
		return difficulty;
	}
}
