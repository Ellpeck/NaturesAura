package de.ellpeck.naturesaura.packet;

import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PacketParticleStream(float startX, float startY, float startZ, float endX, float endY, float endZ, float speed, int color, float scale) implements CustomPacketPayload {

    public static final Type<PacketParticleStream> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NaturesAura.MOD_ID, "particle_stream"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketParticleStream> CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, PacketParticleStream::startX,
        ByteBufCodecs.FLOAT, PacketParticleStream::startY,
        ByteBufCodecs.FLOAT, PacketParticleStream::startZ,
        ByteBufCodecs.FLOAT, PacketParticleStream::endX,
        ByteBufCodecs.FLOAT, PacketParticleStream::endY,
        ByteBufCodecs.FLOAT, PacketParticleStream::endZ,
        ByteBufCodecs.FLOAT, PacketParticleStream::speed,
        ByteBufCodecs.INT, PacketParticleStream::color,
        ByteBufCodecs.FLOAT, PacketParticleStream::scale,
        PacketParticleStream::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PacketParticleStream.TYPE;
    }

    public static void onMessage(PacketParticleStream message, IPayloadContext ctx) {
        NaturesAuraAPI.instance().spawnParticleStream(
            message.startX, message.startY, message.startZ,
            message.endX, message.endY, message.endZ,
            message.speed, message.color, message.scale);
    }

}
