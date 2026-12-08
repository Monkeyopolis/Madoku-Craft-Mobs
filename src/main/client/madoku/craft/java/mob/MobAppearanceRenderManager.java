package madoku.craft.java.mob;

import net.minecraft.resources.ResourceLocation;

/** Shared client adapter for configured mob appearance channels. */
public final class MobAppearanceRenderManager {
	private MobAppearanceRenderManager() {
	}

	public static ResourceLocation texture(String mobId, String variantKey) {
		return MobVariantAppearanceManager.resolve(mobId, variantKey).texture();
	}

	public static ResourceLocation eyes(String mobId, String variantKey) {
		return MobVariantAppearanceManager.resolve(mobId, variantKey).eyes();
	}

	public static ResourceLocation armor(String mobId, String variantKey) {
		return MobVariantAppearanceManager.resolve(mobId, variantKey).armor();
	}
}
