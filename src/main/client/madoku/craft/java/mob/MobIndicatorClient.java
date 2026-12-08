package madoku.craft.java.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.Camera;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Renders the server-authoritative health, armor, and vulnerability rows. */
public final class MobIndicatorClient {
	private static final ResourceLocation MADOKU_PET_ENTITY_ID =
		ResourceLocation.fromNamespaceAndPath("madoku-craft", "pet");
	private static final Map<UUID, Float> DAMAGE_BY_ENTITY = new ConcurrentHashMap<>();
	private static final Map<UUID, Float> VULNERABILITY_BY_ENTITY = new ConcurrentHashMap<>();
	private static final double MAX_INDICATOR_DISTANCE = 24.0D;
	private static final float INDICATOR_SCALE = 0.8F;
	private static final double ROW_SPACING = 0.22D;
	private static final ResourceLocation INDICATOR_FONT_ID = ResourceLocation.fromNamespaceAndPath("madoku-craft", "mob_indicator");
	private static final ResourceLocation INDICATOR_FONT = INDICATOR_FONT_ID;
	private static final ResourceLocation INDICATOR_SPACING_FONT_ID = ResourceLocation.fromNamespaceAndPath("madoku-craft", "mob_indicator_spacing");
	private static final ResourceLocation INDICATOR_SPACING_FONT = INDICATOR_SPACING_FONT_ID;
	private static final ResourceLocation HEALTH_ICON = ResourceLocation.fromNamespaceAndPath("madoku-craft", "icons/health.png");
	private static final ResourceLocation ARMOR_ICON = ResourceLocation.fromNamespaceAndPath("madoku-craft", "icons/armor.png");
	private static final ResourceLocation DAMAGE_ICON = ResourceLocation.fromNamespaceAndPath("madoku-craft", "icons/damage.png");
	private static final ResourceLocation VULNERABILITY_ICON = ResourceLocation.fromNamespaceAndPath("madoku-craft", "icons/vulnerability.png");
	private static final char HEALTH_ICON_CHARACTER = '\uE000';
	private static final char ARMOR_ICON_CHARACTER = '\uE001';
	private static final char DAMAGE_ICON_CHARACTER = '\uE004';
	private static final char VULNERABILITY_ICON_CHARACTER = '\uE002';
	private static final char INDICATOR_SPACING_CHARACTER = '\uE003';
	private static boolean initialized;
	private static volatile boolean enabled = true;

	private MobIndicatorClient() {
	}

	public static void initialize() {
		if (initialized) {
			return;
		}
		initialized = true;
		ClientPlayNetworking.registerGlobalReceiver(MobIndicatorPayloadManager.TYPE, (payload, context) -> {
			if (payload.entityUuid() == null) {
				return;
			}
			if (payload.damage() <= 0.0F) {
				DAMAGE_BY_ENTITY.remove(payload.entityUuid());
			} else {
				DAMAGE_BY_ENTITY.put(payload.entityUuid(), payload.damage());
			}
			if (payload.vulnerabilityPercent() <= 0.0F) {
				VULNERABILITY_BY_ENTITY.remove(payload.entityUuid());
			} else {
				VULNERABILITY_BY_ENTITY.put(payload.entityUuid(), payload.vulnerabilityPercent());
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(MobIndicatorSettingsPayloadManager.TYPE,
			(payload, context) -> enabled = payload.enabled());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			DAMAGE_BY_ENTITY.clear();
			VULNERABILITY_BY_ENTITY.clear();
			enabled = true;
		});
	}

	public static boolean isManagedMob(LivingEntity entity) {
		return entity instanceof Mob
			&& !(entity instanceof Player)
			&& !MADOKU_PET_ENTITY_ID.equals(EntityType.getKey(entity.getType()));
	}

	public static void render(
		LivingEntity entity,
		PoseStack poseStack,
		MultiBufferSource buffer,
		int packedLight
	) {
		if (!enabled || entity == null || poseStack == null || buffer == null) {
			return;
		}

		Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		UUID entityUuid = entity.getUUID();
		boolean inRange = entity.distanceToSqr(camera.getPosition()) <= MAX_INDICATOR_DISTANCE * MAX_INDICATOR_DISTANCE;
		if (!isManagedMob(entity) || entity.isInvisible() || !inRange || !hasLineOfSight(entity, camera)) {
			return;
		}

		float health = Math.max(0.0F, entity.getHealth());
		float maxHealth = Math.max(0.0F, entity.getMaxHealth());
		if (maxHealth <= 0.0F) {
			return;
		}

		float armor = Math.max(0.0F, entity.getArmorValue());
		float damage = Math.max(0.0F,
			DAMAGE_BY_ENTITY.getOrDefault(entityUuid, 0.0F));
		float vulnerability = Math.max(0.0F,
			VULNERABILITY_BY_ENTITY.getOrDefault(entityUuid, 0.0F));
		int indicatorLight = packedLight;
		List<Row> rows = new ArrayList<>();
		rows.add(new Row(HEALTH_ICON_CHARACTER, HEALTH_ICON, formatHealth(health), 0xFFFF5555));
		if (damage > 0.01F) rows.add(new Row(DAMAGE_ICON_CHARACTER, DAMAGE_ICON, formatNumber(damage), 0xFFFFAA55));
		if (armor > 0.01F) rows.add(new Row(ARMOR_ICON_CHARACTER, ARMOR_ICON, formatNumber(armor), 0xFFAAAAAA));
		if (vulnerability > 0.01F) rows.add(new Row(VULNERABILITY_ICON_CHARACTER, VULNERABILITY_ICON, formatPercent(vulnerability), 0xFFFFAA00));

		for (int index = 0; index < rows.size(); index++) {
			Row row = rows.get(index);
			int displayIndex = rows.size() - 1 - index;
			poseStack.pushPose();
			poseStack.translate(0.0D, entity.getBbHeight() + 0.35D + (displayIndex * ROW_SPACING), 0.0D);
			poseStack.mulPose(camera.rotation());
			poseStack.scale(-INDICATOR_SCALE, -INDICATOR_SCALE, INDICATOR_SCALE);
			int width = Minecraft.getInstance().font.width(row.component());
			Minecraft.getInstance().font.drawInBatch(row.component(), -width / 2.0F, 0.0F, row.color() & 0xFFFFFF, false,
				poseStack.last().pose(), buffer, net.minecraft.client.gui.Font.DisplayMode.NORMAL, 0, indicatorLight);
			poseStack.popPose();
		}
	}

	private static String formatHealth(float value) {
		return formatNumber(value);
	}

	private static String formatPercent(float value) {
		return formatNumber(value) + "%";
	}

	private static String formatNumber(float value) {
		String formatted = String.format(Locale.ROOT, "%.1f", value);
		if (formatted.endsWith(".0")) return formatted.substring(0, formatted.length() - 2);
		return formatted;
	}

	private static boolean hasLineOfSight(LivingEntity entity, Camera camera) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null) return true;

		Vec3 target = new Vec3(
			entity.getX(),
			entity.getY() + Math.max(entity.getBbHeight() * 0.5D, 0.5D),
			entity.getZ()
		);
		BlockHitResult hitResult = minecraft.level.clip(new ClipContext(
			camera.getPosition(),
			target,
			ClipContext.Block.VISUAL,
			ClipContext.Fluid.NONE,
			CollisionContext.empty()
		));
		return hitResult.getType() == HitResult.Type.MISS;
	}

	private record Row(char iconCharacter, ResourceLocation icon, String text, int color) {
		private Component component() {
			return Component.literal(String.valueOf(iconCharacter))
				.withStyle(style -> style.withFont(INDICATOR_FONT))
				.append(Component.literal(String.valueOf(INDICATOR_SPACING_CHARACTER))
					.withStyle(style -> style.withFont(INDICATOR_SPACING_FONT)))
				.append(Component.literal(text).withStyle(style -> style
					.withColor(color & 0xFFFFFF)));
		}
	}
}
