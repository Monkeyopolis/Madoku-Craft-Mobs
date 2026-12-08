package madoku.craft.java.mob;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

/** Central relationship policy for configured neutral and hostile entities. */
public final class EntityRelationshipManager {
	private static final ThreadLocal<Boolean> FORCED_TARGET_CHANGE = ThreadLocal.withInitial(() -> false);

	private EntityRelationshipManager() {
	}

	public static boolean canSetTarget(Mob attacker, LivingEntity target) {
		if (Boolean.TRUE.equals(FORCED_TARGET_CHANGE.get())) {
			return true;
		}
		if (attacker == null || target == null || attacker == target || !target.isAlive()) {
			return target == null;
		}
		Player lastHurtByPlayer = attacker.getLastHurtByMob() instanceof Player player ? player : null;
		if (MobEntityManager.isConfiguredEntityType(target, MobConfigManager.ENTITY_TYPE_NEUTRAL)
			&& isHostile(attacker)
			&& target != attacker.getLastHurtByMob()
			&& target != lastHurtByPlayer) {
			return false;
		}
		if (!MobEntityManager.isConfiguredEntityType(attacker, MobConfigManager.ENTITY_TYPE_NEUTRAL)) {
			return true;
		}
		if (!(target instanceof net.minecraft.world.entity.player.Player)) {
			return true;
		}
		Boolean configuredPlayerTarget = EntityGoalsManager.resolvePlayerTargetGoal(attacker);
		if (Boolean.TRUE.equals(configuredPlayerTarget)
			&& EntityGoalsManager.arePlayerTargetConditionsSatisfied(attacker, target)) {
			return true;
		}
		return EntityGoalsManager.isGoalEnabledForRuntime(attacker, "hurt-by-target")
			&& (target == attacker.getLastHurtByMob() || target == lastHurtByPlayer);
	}

	/**
	 * Shared policy for selecting a target through proactive AI acquisition.
	 * Direct retaliation still uses {@link #canSetTarget(Mob, LivingEntity)} so
	 * configured target-player conditions do not disable hurt-by-target behavior.
	 */
	public static boolean canAcquireTarget(Mob attacker, LivingEntity target) {
		return canSetTarget(attacker, target)
			&& !EntityGoalsManager.shouldIgnorePlayerTarget(attacker, target);
	}

	static void forceSetTargetFromConfiguredAnger(Mob mob, LivingEntity target) {
		if (mob == null) {
			return;
		}
		boolean wasForced = Boolean.TRUE.equals(FORCED_TARGET_CHANGE.get());
		FORCED_TARGET_CHANGE.set(true);
		try {
			mob.setTarget(target);
		} finally {
			if (wasForced) {
				FORCED_TARGET_CHANGE.set(true);
			} else {
				FORCED_TARGET_CHANGE.remove();
			}
		}
	}

	public static void handleDamage(LivingEntity victim, LivingEntity attacker) {
		if (!(victim instanceof Mob mob) || attacker == null || !attacker.isAlive()) {
			return;
		}
		if (!EntityGoalsManager.isGoalEnabledForRuntime(victim, "hurt-by-target")) {
			return;
		}
		if (EntityRelationshipManager.canSetTarget(mob, attacker)) {
			mob.setTarget(attacker);
		}
	}

	static boolean isHostile(LivingEntity entity) {
		if (entity == null || MobEntityManager.isConfiguredEntityType(entity, MobConfigManager.ENTITY_TYPE_NEUTRAL)) {
			return false;
		}
		return MobEntityManager.isConfiguredEntityType(entity, MobConfigManager.ENTITY_TYPE_HOSTILE)
			|| entity instanceof Monster
			|| entity instanceof IronGolem;
	}
}
