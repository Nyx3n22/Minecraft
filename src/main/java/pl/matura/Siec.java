package pl.matura;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class Siec {
    public record Widok(String json) implements CustomPacketPayload {
        public static final Type<Widok> TYPE = new Type<>(Mod.id("widok"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Widok> CODEC =
                StreamCodec.composite(ByteBufCodecs.stringUtf8(32767), Widok::json, Widok::new);
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Akcja(String akcja) implements CustomPacketPayload {
        public static final Type<Akcja> TYPE = new Type<>(Mod.id("akcja"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Akcja> CODEC =
                StreamCodec.composite(ByteBufCodecs.stringUtf8(2048), Akcja::akcja, Akcja::new);
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void rejestruj() {
        PayloadTypeRegistry.playS2C().register(Widok.TYPE, Widok.CODEC);
        PayloadTypeRegistry.playC2S().register(Akcja.TYPE, Akcja.CODEC);
    }
}
