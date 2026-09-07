package io.github.xfacthd.advtech.common.data.machine.enhancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;

import java.util.Locale;

public record EnhancementInstance(Enhancement enhancement, int level) {
    public static final Codec<EnhancementInstance> CODEC = RecordCodecBuilder.<EnhancementInstance>create(inst -> inst.group(
            Enhancement.CODEC.fieldOf("enhancement").forGetter(EnhancementInstance::enhancement),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("level").forGetter(EnhancementInstance::level)
    ).apply(inst, EnhancementInstance::new)).validate(EnhancementInstance::validate);
    public static final StreamCodec<ByteBuf, EnhancementInstance> STREAM_CODEC = StreamCodec.composite(
            Enhancement.STREAM_CODEC,
            EnhancementInstance::enhancement,
            ByteBufCodecs.VAR_INT,
            EnhancementInstance::level,
            EnhancementInstance::new
    );

    private static DataResult<EnhancementInstance> validate(EnhancementInstance value) {
        if (value.level >= value.enhancement.getLevels()) {
            return DataResult.error(() -> String.format(
                    Locale.ROOT,
                    "Invalid level %d for enhancement %s, must be < %d",
                    value.level,
                    value.enhancement,
                    value.enhancement.getLevels()
            ));
        }
        return DataResult.success(value);
    }
}
