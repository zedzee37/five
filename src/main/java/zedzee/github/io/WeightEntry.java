package zedzee.github.io;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

public record WeightEntry(String path, float weight) {
    public final static Codec<WeightEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("item").forGetter(WeightEntry::path),
            Codec.FLOAT.fieldOf("weight").forGetter(WeightEntry::weight)
    ).apply(instance, WeightEntry::new));
    public final static Codec<List<WeightEntry>> WEIGHTS_CODEC = CODEC.listOf();
}
