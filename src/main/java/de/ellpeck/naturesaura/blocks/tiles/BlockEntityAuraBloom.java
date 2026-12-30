package de.ellpeck.naturesaura.blocks.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BlockEntityAuraBloom extends BlockEntityImpl implements ITickableBlockEntity {

    public boolean justGenerated;

    public BlockEntityAuraBloom(BlockPos pos, BlockState state) {
        this(ModBlockEntities.AURA_BLOOM, pos, state);
    }

    protected BlockEntityAuraBloom(BlockEntityType<BlockEntityAuraBloom> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // Doing this in validate() creates a loading deadlock for some reason...
    @Override
    public void tick() {
        if (this.level.isClientSide || !this.justGenerated)
            return;
        this.generateAura(150000);
        this.justGenerated = false;
    }

    @Override
    public void serialize(ValueOutput output, SaveType type) {
        super.serialize(output, type);
        if (type == SaveType.TILE)
            output.putBoolean("just_generated", this.justGenerated);
    }

    @Override
    public void deserialize(ValueInput input, SaveType type) {
        super.deserialize(input, type);
        if (type == SaveType.TILE)
            this.justGenerated = input.getBoolean("just_generated");
    }
}
