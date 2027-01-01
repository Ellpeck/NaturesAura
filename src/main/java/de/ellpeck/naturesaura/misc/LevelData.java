package de.ellpeck.naturesaura.misc;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import com.mojang.serialization.DataResult;
import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.api.misc.ILevelData;
import de.ellpeck.naturesaura.blocks.tiles.BlockEntityPickupStopper;
import de.ellpeck.naturesaura.blocks.tiles.BlockEntitySpawnLamp;
import de.ellpeck.naturesaura.blocks.tiles.ItemStackHandlerNA;
import de.ellpeck.naturesaura.chunk.AuraChunk;
import de.ellpeck.naturesaura.items.ModItems;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

import java.util.*;

public class LevelData extends SavedData implements ILevelData {

    public static final SavedDataType<LevelData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(NaturesAura.MOD_ID, "level_data"), LevelData::new, l -> CompoundTag.CODEC.flatXmap(data -> {
        var reporter = new ProblemReporter.Collector();
        var levelData = new LevelData(l, TagValueInput.create(reporter, l.registryAccess(), data));
        return reporter.isEmpty() ? DataResult.success(levelData) : DataResult.error(() -> "Deserialization error in level data: " + reporter.getReport());
    }, levelData -> {
        var reporter = new ProblemReporter.Collector();
        var data = TagValueOutput.createWithContext(reporter, l.registryAccess());
        levelData.serialize(data);
        return reporter.isEmpty() ? DataResult.success(data.buildResult()) : DataResult.error(() -> "Serialization error in level data: " + reporter.getReport());
    }));
    public static LevelData client;

    public final ListMultimap<Identifier, Tuple<Vec3, Integer>> effectPowders = ArrayListMultimap.create();
    public final Long2ObjectMap<AuraChunk> auraChunksWithSpots = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<>());
    public final List<BlockPos> recentlyConvertedMossStones = new ArrayList<>();
    public final Set<BlockEntitySpawnLamp> spawnLamps = new HashSet<>();
    public final Set<BlockEntityPickupStopper> pickupStoppers = new HashSet<>();
    private final Map<String, ItemStacksResourceHandler> enderStorages = new HashMap<>();

    public final Level level;

    public LevelData(Level level) {
        this.level = level;
    }

    public LevelData(Level level, ValueInput input) {
        this(level);
        for (var base : compound.getList("storages", 10)) {
            var storageComp = (CompoundTag) base;
            var storage = this.getEnderStorage(storageComp.getString("name"));
            storage.deserializeNBT(registries, storageComp);
        }
        for (var base : compound.getList("converted_moss", Tag.TAG_LONG))
            this.recentlyConvertedMossStones.add(BlockPos.of(((LongTag) base).getAsLong()));
    }

    public void serialize(ValueOutput output) {
        var storages = new ListTag();
        for (var entry : this.enderStorages.entrySet()) {
            var handler = entry.getValue();
            if (ResourceHandlerUtil.isEmpty(handler))
                continue;
            var storageComp = handler.serializeNBT(registries);
            storageComp.putString("name", entry.getKey());
            storages.add(storageComp);
        }
        compound.put("storages", storages);

        var moss = new ListTag();
        for (var pos : this.recentlyConvertedMossStones)
            moss.add(LongTag.valueOf(pos.asLong()));
        compound.put("converted_moss", moss);

        return compound;
    }

    @Override
    public boolean isDirty() {
        return true;
    }

    @Override
    public ResourceHandler<ItemResource> getEnderStorage(String name) {
        return this.enderStorages.computeIfAbsent(name, _ -> new ItemStacksResourceHandler(27));
    }

    @Override
    public boolean isEnderStorageLocked(String name) {
        var handler = this.getEnderStorage(name);
        for (var i = 0; i < handler.size(); i++) {
            var res = handler.getResource(i);
            if (!res.isEmpty() && res.getItem() == ModItems.TOKEN_TERROR)
                return true;
        }
        return false;
    }

    public void addMossStone(BlockPos pos) {
        this.recentlyConvertedMossStones.add(pos);
        if (this.recentlyConvertedMossStones.size() > 512)
            this.recentlyConvertedMossStones.removeFirst();
    }

}
