package de.ellpeck.naturesaura.blocks.tiles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.api.aura.chunk.IAuraChunk;
import de.ellpeck.naturesaura.blocks.ModBlocks;
import de.ellpeck.naturesaura.packet.PacketHandler;
import de.ellpeck.naturesaura.packet.PacketParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemUtil;

public class BlockEntityImpl extends BlockEntity {

    public int redstonePower;

    public BlockEntityImpl(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        this.serialize(output, SaveType.TILE);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        this.deserialize(input, SaveType.TILE);
    }

    public void serialize(ValueOutput output, SaveType type) {
        if (type != SaveType.BLOCK) {
            super.saveAdditional(output);
            output.putInt("redstone", this.redstonePower);
        }
    }

    public void deserialize(ValueInput input, SaveType type) {
        if (type != SaveType.BLOCK) {
            super.loadAdditional(input);
            this.redstonePower = input.getIntOr("redstone", 0);
        }
    }

    public void onRedstonePowerChange(int newPower) {
        this.redstonePower = newPower;
    }

    @Override
    public final ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this, BlockEntity::getUpdateTag);
    }

    @Override
    public final CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        try (var reporter = new ProblemReporter.ScopedCollector(this.problemPath(), NaturesAura.LOGGER)) {
            var output = TagValueOutput.createWithContext(reporter, registries);
            this.serialize(output, SaveType.SYNC);
            return output.buildResult();
        }
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        this.deserialize(input, SaveType.SYNC);
    }

    @Override
    public void onDataPacket(Connection net, ValueInput valueInput) {
        this.deserialize(valueInput, SaveType.SYNC);
    }

    public void sendToClients() {
        var world = (ServerLevel) this.getLevel();
        var entities = world.getChunkSource().chunkMap.getPlayers(ChunkPos.containing(this.getBlockPos()), false);
        var packet = this.getUpdatePacket();
        for (var e : entities)
            e.connection.send(packet);
    }

    public void dropInventory() {
        var handler = this.level.getCapability(Capabilities.Item.BLOCK, this.worldPosition, this.getBlockState(), this, null);
        if (handler != null) {
            for (var i = 0; i < handler.size(); i++) {
                var stack = ItemUtil.getStack(handler, i);
                if (!stack.isEmpty()) {
                    var item = new ItemEntity(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5, stack);
                    this.level.addFreshEntity(item);
                }
            }
        }
    }

    public void modifyDrop(ItemStack regularItem) {
        try (var reporter = new ProblemReporter.ScopedCollector(this.problemPath(), NaturesAura.LOGGER)) {
            var output = TagValueOutput.createWithContext(reporter, this.level.registryAccess());
            this.serialize(output, SaveType.BLOCK);
            var compound = output.buildResult();
            if (!compound.isEmpty())
                regularItem.set(DroppedItemData.TYPE, new DroppedItemData(compound));
        }
    }

    public void loadDataOnPlace(ItemStack stack) {
        if (stack.has(DroppedItemData.TYPE)) {
            var compound = stack.get(DroppedItemData.TYPE).data;
            if (compound != null) {
                try (var reporter = new ProblemReporter.ScopedCollector(this.problemPath(), NaturesAura.LOGGER)) {
                    var input = TagValueInput.create(reporter, this.level.registryAccess(), compound);
                    this.deserialize(input, SaveType.BLOCK);
                }
            }
        }
    }

    public boolean canUseRightNow(int toUse) {
        if (this.allowsLowerLimiter()) {
            for (var dir : Direction.values()) {
                var offset = this.worldPosition.relative(dir);
                if (this.level.getBlockState(offset).getBlock() == ModBlocks.LOWER_LIMITER) {
                    var aura = IAuraChunk.getAuraInArea(this.level, this.worldPosition, 35);
                    return aura - toUse > 0;
                }
            }

        }
        return true;
    }

    public boolean canGenerateRightNow(int toAdd) {
        if (this.wantsLimitRemover()) {
            var below = this.level.getBlockState(this.worldPosition.below());
            if (below.getBlock() == ModBlocks.GENERATOR_LIMIT_REMOVER)
                return true;
        }
        var aura = IAuraChunk.getAuraInArea(this.level, this.worldPosition, 35);
        return aura + toAdd <= IAuraChunk.DEFAULT_AURA * 2;
    }

    public void spawnCannotGenerateParticles() {
        if (this.level.isClientSide())
            return;
        PacketHandler.sendToAllAround(this.level, this.worldPosition, 32, new PacketParticles(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), PacketParticles.Type.CANNOT_GENERATE));
    }

    public boolean wantsLimitRemover() {
        return false;
    }

    public boolean allowsLowerLimiter() {
        return false;
    }

    public void generateAura(int amount) {
        while (amount > 0) {
            var spot = IAuraChunk.getLowestSpot(this.level, this.worldPosition, 35, this.worldPosition);
            amount -= IAuraChunk.getAuraChunk(this.level, spot).storeAura(spot, amount);
        }
    }

    public enum SaveType {
        TILE, SYNC, BLOCK
    }

    public record DroppedItemData(CompoundTag data) {

        public static final Codec<DroppedItemData> CODEC = RecordCodecBuilder.create(i -> i.group(
            CompoundTag.CODEC.fieldOf("data").forGetter(d -> d.data)
        ).apply(i, DroppedItemData::new));
        public static final DataComponentType<DroppedItemData> TYPE = DataComponentType.<DroppedItemData>builder().persistent(DroppedItemData.CODEC).cacheEncoding().build();

    }

}
