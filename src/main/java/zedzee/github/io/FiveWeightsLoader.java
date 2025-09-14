package zedzee.github.io;

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.JsonDataLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.profiler.Profiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class FiveWeightsLoader extends JsonDataLoader<List<WeightEntry>> implements IdentifiableResourceReloadListener {
    public static final Identifier ID = Five.identifier("weights");
    public static List<WeightEntry> weights = new ArrayList<>();
    public static final Random RNG = new Random();

    protected FiveWeightsLoader(RegistryWrapper.WrapperLookup registries) {
        super(
                registries,
                WeightEntry.WEIGHTS_CODEC,
                RegistryKey.ofRegistry(ID)
        );
    }

    @Override
    public Identifier getFabricId() {
        return ID;
    }

    @Override
    protected void apply(Map<Identifier, List<WeightEntry>> prepared, ResourceManager manager, Profiler profiler) {
        weights.clear();
        for (List<WeightEntry> weight : prepared.values()) {
            weights.addAll(weight);
        }
    }

    public static void register() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA)
                .registerReloadListener(
                        ID,
                        FiveWeightsLoader::new
                );
    }

    public static ItemStack pickRandomItem() {
        float totalWeight = (float)weights.stream().mapToDouble(WeightEntry::weight).sum();

        float rand = RNG.nextFloat(0, totalWeight);
        float sum = 0;
        for (WeightEntry weight : weights) {
            sum += weight.weight();

            if (sum >= rand) {
                Identifier id = Identifier.of(weight.path());
                return new ItemStack(Registries.ITEM.get(id));
            }
        }

        return null;
    }
}
