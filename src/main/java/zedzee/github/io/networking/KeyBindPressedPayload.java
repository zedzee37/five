package zedzee.github.io.networking;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

import javax.swing.text.JTextComponent;

public record KeyBindPressedPayload() implements CustomPayload {
    public static final CustomPayload.Id<KeyBindPressedPayload> ID = new CustomPayload.Id<>(
            FiveNetworkingConstants.KEY_BIND_PRESSED_ID);
    public static final PacketCodec<RegistryByteBuf, KeyBindPressedPayload> CODEC = PacketCodec.unit(new KeyBindPressedPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
