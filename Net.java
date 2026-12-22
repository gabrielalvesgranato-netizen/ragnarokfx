package com.ragnarok.fx;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class Net {
    public record Msg(String kind, int ticks, int power, String title, String text) implements CustomPacketPayload {
        static final CustomPacketPayload.Type<Msg> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(RagnarokMod.ID, "fx"));
        static final StreamCodec<FriendlyByteBuf, Msg> CODEC = CustomPacketPayload.codec(Msg::write, Msg::read);

        private void write(FriendlyByteBuf b) {
            b.writeUtf(kind); b.writeInt(ticks); b.writeInt(power); b.writeUtf(title); b.writeUtf(text);
        }
        private static Msg read(FriendlyByteBuf b) {
            return new Msg(b.readUtf(), b.readInt(), b.readInt(), b.readUtf(), b.readUtf());
        }
        @Override
        public CustomPacketPayload.Type<Msg> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent e) {
        e.registrar("1").playToClient(Msg.TYPE, Msg.CODEC,
                (m, ctx) -> ctx.enqueueWork(() -> ClientFx.receive(m)));
    }

    static void send(ServerPlayer p, Msg m) { PacketDistributor.sendToPlayer(p, m); }
}
