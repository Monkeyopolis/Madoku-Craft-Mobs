package madoku.craft.java.mob;

import madoku.craft.java.core.module.MadokuClientRuntime;
import madoku.craft.java.core.module.MadokuModule;
import madoku.craft.java.core.module.MadokuModuleIds;
import net.fabricmc.api.ClientModInitializer;

/** Fabric client entrypoint for the standalone Mobs jar. */
public final class MadokuMobsClientInitializer implements ClientModInitializer, MadokuModule {
	@Override public net.minecraft.resources.ResourceLocation id() { return MadokuModuleIds.MOBS; }
	@Override public void onInitializeClient() { MadokuClientRuntime.initialize(this); }
	@Override public void initialize() {
		MobVariantClient.initialize();
		MobClientAPIManager.initialize();
	}
}
