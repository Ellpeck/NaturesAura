package de.ellpeck.naturesaura.blocks;

import de.ellpeck.naturesaura.reg.ICustomBlockState;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public class BlockDecayedLeaves extends BlockImpl implements ICustomBlockState {

    public BlockDecayedLeaves() {
        super("decayed_leaves", Properties.of().strength(0.2F).sound(SoundType.GRASS).noOcclusion().randomTicks());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    @Override
    public void generateCustomBlockState(BlockModelGenerators blockModels) {
        blockModels.createTintedLeaves(this, TexturedModel.LEAVES, 0xFFFFFF);
    }

}
