package d06.itemcom.util;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.function.ValueLists;

import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public enum TickSlots implements StringIdentifiable {
    HEAD(0, "head"),
    MAIN_HAND(1, "mainhand"),
    OFF_HAND(2, "offhand");

    public static final Codec<TickSlots> CODEC = StringIdentifiable.createBasicCodec(TickSlots::values);
    public static final IntFunction<TickSlots> ID_TO_VALUE = ValueLists.createIndexToValueFunction((ToIntFunction<TickSlots>) (value) -> {
        return value.index;
    }, values(), ValueLists.OutOfBoundsHandling.ZERO);
    public static final PacketCodec<ByteBuf, TickSlots> PACKET_CODEC = PacketCodecs.indexed(ID_TO_VALUE, (value) -> {
        return value.index;
    });
    private final int index;
    private final String name;

    private TickSlots(final int index, final String name) {
        this.index = index;
        this.name = name;
    }

    public String asString() {
        return this.name;
    }
}
