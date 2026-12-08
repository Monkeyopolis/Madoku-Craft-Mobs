package madoku.craft.java.mob;

import java.util.UUID;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Synchronizes the active damage and vulnerability indicator state for a managed mob. */
public record MobIndicatorPayloadManager(UUID entityUuid, float damage, float vulnerabilityPercent) implements CustomPacketPayload {
	public static final Type<MobIndicatorPayloadManager> TYPE =
		new Type<>(ResourceLocation.fromNamespaceAndPath("madoku-craft", "mob_indicator"));
	public static final StreamCodec<RegistryFriendlyByteBuf, MobIndicatorPayloadManager> CODEC =
		StreamCodec.composite(
			ByteBufCodecs.VAR_LONG,
			payload -> payload.entityUuid().getMostSignificantBits(),
			ByteBufCodecs.VAR_LONG,
			payload -> payload.entityUuid().getLeastSignificantBits(),
			ByteBufCodecs.FLOAT,
			MobIndicatorPayloadManager::damage,
			ByteBufCodecs.FLOAT,
			MobIndicatorPayloadManager::vulnerabilityPercent,
			(mostSignificantBits, leastSignificantBits, damage, vulnerabilityPercent) ->
				new MobIndicatorPayloadManager(new UUID(mostSignificantBits, leastSignificantBits), damage, vulnerabilityPercent)
		);

	@Override
	public Type<MobIndicatorPayloadManager> type() {
		return TYPE;
	}
}
