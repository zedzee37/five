package zedzee.github.io.networking;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public record CoreScreenPayload(String teamName, BlockPos pos, RegistryKey<World> worldKey) implements CustomPayload {
    public static final CustomPayload.Id<CoreScreenPayload> ID = new CustomPayload.Id<>(
            FiveNetworkingConstants.FIVE_OPEN_CORE_SCREEN_ID);
    public static final PacketCodec<RegistryByteBuf, CoreScreenPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, CoreScreenPayload::teamName,
            BlockPos.PACKET_CODEC, CoreScreenPayload::pos,
            RegistryKey.createPacketCodec(RegistryKeys.WORLD), CoreScreenPayload::worldKey,
            CoreScreenPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
