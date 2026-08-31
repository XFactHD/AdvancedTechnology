package io.github.xfacthd.advtech.common.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;

import java.util.function.IntFunction;

public final class ATByteBufCodecs {
    public static <V, B extends ByteBuf> StreamCodec<B, V[]> fixedSizeArray(StreamCodec<? super B, V> valueCodec, int size, IntFunction<V[]> arrayFactory) {
        return new StreamCodec<>() {
            @Override
            public V[] decode(B input) {
                int count = VarInt.read(input);
                if (count != size) {
                    throw new DecoderException("Array size mismatch. Expected " + size + ", got " + count);
                }
                V[] array = arrayFactory.apply(size);
                for (int i = 0; i < size; i++) {
                    array[i] = valueCodec.decode(input);
                }
                return array;
            }

            @Override
            public void encode(B output, V[] value) {
                if (value.length != size) {
                    throw new EncoderException("Array size mismatch. Expected " + size + ", got " + value.length);
                }
                VarInt.write(output, size);
                for (V entry : value) {
                    valueCodec.encode(output, entry);
                }
            }
        };
    }

    private ATByteBufCodecs() { }
}
