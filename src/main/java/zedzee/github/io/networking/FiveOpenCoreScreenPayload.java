package zedzee.github.io.networking;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

public record FiveOpenCoreScreenPayload(BlockPos fiveCoreBlockPos, String teamName) implements CustomPayload {
    public static final CustomPayload.Id<FiveOpenCoreScreenPayload> ID = new CustomPayload.Id<>(
            FiveNetworkingConstants.FIVE_OPEN_CORE_SCREEN_ID);
    public static final PacketCodec<RegistryByteBuf, FiveOpenCoreScreenPayload> CODEC = PacketCodec.tuple(
            BlockPos.PACKET_CODEC, FiveOpenCoreScreenPayload::fiveCoreBlockPos,
            PacketCodecs.STRING, FiveOpenCoreScreenPayload::teamName,
            FiveOpenCoreScreenPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
