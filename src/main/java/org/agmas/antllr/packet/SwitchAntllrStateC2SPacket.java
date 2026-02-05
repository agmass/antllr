package org.agmas.antllr.packet;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import org.agmas.antllr.Antllr;

public record SwitchAntllrStateC2SPacket(boolean enabled) implements CustomPayload {
    public static final Identifier ABILITY_PAYLOAD_ID = Identifier.of(Antllr.MOD_ID, "toggle");
    public static final Id<SwitchAntllrStateC2SPacket> ID = new Id<>(ABILITY_PAYLOAD_ID);
    public static final PacketCodec<RegistryByteBuf, SwitchAntllrStateC2SPacket> CODEC;

    public SwitchAntllrStateC2SPacket(boolean enabled) {
        this.enabled = enabled;
    }

    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public void write(PacketByteBuf buf) {
        buf.writeBoolean(enabled);
    }

    public boolean enabled() {return this.enabled;}

    public static SwitchAntllrStateC2SPacket read(PacketByteBuf buf) {
        return new SwitchAntllrStateC2SPacket(buf.readBoolean());
    }

    static {
        CODEC = PacketCodec.of(SwitchAntllrStateC2SPacket::write, SwitchAntllrStateC2SPacket::read);
    }
}