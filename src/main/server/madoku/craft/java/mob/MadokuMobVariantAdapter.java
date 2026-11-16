package madoku.craft.java.mob;

import madoku.craft.java.core.entityvariant.EntityVariantFeatureAdapter;
import madoku.craft.java.core.entityvariant.EntityVariantIdentity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

/** Publishes Madoku Mobs profile identities through the shared Core entity-variant API. */
public final class MadokuMobVariantAdapter implements EntityVariantFeatureAdapter {
	public static final MadokuMobVariantAdapter INSTANCE = new MadokuMobVariantAdapter();

	private MadokuMobVariantAdapter() {
	}

	@Override
	public Optional<EntityVariantIdentity> resolveVariant(LivingEntity entity) {
		return MobEntityManager.resolveVariantIdentityForRuntime(entity);
	}
}
