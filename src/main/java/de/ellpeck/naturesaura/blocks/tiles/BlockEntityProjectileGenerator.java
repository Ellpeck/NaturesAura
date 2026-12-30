package de.ellpeck.naturesaura.blocks.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BlockEntityProjectileGenerator extends BlockEntityImpl {

    public Direction nextSide = Direction.NORTH;

    public BlockEntityProjectileGenerator(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PROJECTILE_GENERATOR, pos, state);
    }

    @Override
    public void serialize(ValueOutput output, SaveType type) {
        super.serialize(output, type);
        if (type != SaveType.BLOCK)
            output.putInt("next_side", this.nextSide.ordinal());
    }

    @Override
    public void deserialize(ValueInput input, SaveType type) {
        super.deserialize(input, type);
        if (type != SaveType.BLOCK)
            this.nextSide = Direction.values()[input.getInt("next_side")];
    }

    @Override
    public boolean wantsLimitRemover() {
        return true;
    }
}
