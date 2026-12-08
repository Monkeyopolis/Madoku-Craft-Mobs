package madoku.craft.java.mob;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/** Registry-agnostic entity-type checks for the Mobs module. */
public final class MobEntityTypeAPIManager {
	public static final EntityType<?> BEE = resolve("minecraft:bee");
	public static final EntityType<?> CAVE_SPIDER = resolve("minecraft:cave_spider");
	public static final EntityType<?> CHICKEN = resolve("minecraft:chicken");
	public static final EntityType<?> CREEPER = resolve("minecraft:creeper");
	public static final EntityType<?> DROWNED = resolve("minecraft:drowned");
	public static final EntityType<?> ELDER_GUARDIAN = resolve("minecraft:elder_guardian");
	public static final EntityType<?> ENDER_DRAGON = resolve("minecraft:ender_dragon");
	public static final EntityType<?> HUSK = resolve("minecraft:husk");
	public static final EntityType<?> PARCHED = resolve("minecraft:parched");
	public static final EntityType<?> PIGLIN = resolve("minecraft:piglin");
	public static final EntityType<?> ZOMBIFIED_PIGLIN = resolve("minecraft:zombified_piglin");
	public static final EntityType<?> PILLAGER = resolve("minecraft:pillager");
	public static final EntityType<?> SKELETON = resolve("minecraft:skeleton");
	public static final EntityType<?> SPIDER = resolve("minecraft:spider");
	public static final EntityType<?> STRAY = resolve("minecraft:stray");
	public static final EntityType<?> WARDEN = resolve("minecraft:warden");
	public static final EntityType<?> WITCH = resolve("minecraft:witch");
	public static final EntityType<?> WITHER = resolve("minecraft:wither");
	public static final EntityType<?> WITHER_SKELETON = resolve("minecraft:wither_skeleton");
	public static final EntityType<?> ZOMBIE = resolve("minecraft:zombie");
	public static final EntityType<?> ZOMBIE_VILLAGER = resolve("minecraft:zombie_villager");
	public static final EntityType<?> BOGGED = resolve("minecraft:bogged");

	private MobEntityTypeAPIManager() {
	}

	private static EntityType<?> resolve(String identifier) {
		ResourceLocation parsed = ResourceLocation.tryParse(identifier);
		return parsed == null ? null : BuiltInRegistries.ENTITY_TYPE.get(parsed);
	}

	public static boolean isType(EntityType<?> type, String identifier) {
		return type != null && identifier != null && identifier.equals(EntityType.getKey(type).toString());
	}

	public static boolean isHag(EntityType<?> type) {
		return isType(type, "madoku-craft:hag");
	}
}
