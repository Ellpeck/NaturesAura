package de.ellpeck.naturesaura.data;

import de.ellpeck.naturesaura.compat.Compat;
import de.ellpeck.naturesaura.gen.ModFeatures;
import de.ellpeck.naturesaura.reg.IModItem;
import de.ellpeck.naturesaura.reg.ModRegistry;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

@EventBusSubscriber
public final class ModData {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        Compat.gatherData(event);

        event.createBlockAndItemTags(BlockTagProvider::new, ItemTagProvider::new);
        event.createProvider((o, l) -> new LootTableProvider(o, Set.of(), List.of(new LootTableProvider.SubProviderEntry(BlockLootProvider::new, LootContextParamSets.BLOCK)), l));
        event.createProvider(ModelProvider::new);

        event.createDatapackRegistryObjects(new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModFeatures.Configured::bootstrap)
            .add(Registries.PLACED_FEATURE, ModFeatures.Placed::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, BiomeModifiers::bootstrap)
            // We need the BIOME registry to be present, so we can use a biome tag, doesn't matter that it's empty
            .add(Registries.BIOME, _ -> {}));
    }

    public static Stream<IModItem> getAllModItems() {
        return ModRegistry.ALL_ITEMS.stream().sorted(Comparator.comparing(IModItem::getBaseName));
    }

}
