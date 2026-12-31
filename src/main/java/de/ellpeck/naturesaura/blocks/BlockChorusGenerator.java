package de.ellpeck.naturesaura.blocks;

import de.ellpeck.naturesaura.blocks.tiles.BlockEntityChorusGenerator;
import de.ellpeck.naturesaura.reg.ICustomBlockState;
import de.ellpeck.naturesaura.reg.IPickaxeBreakable;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.world.level.block.Blocks;

public class BlockChorusGenerator extends BlockContainerImpl implements ICustomBlockState, IPickaxeBreakable {

    public BlockChorusGenerator() {
        super("chorus_generator", BlockEntityChorusGenerator.class, Properties.ofFullCopy(Blocks.END_STONE));
    }

    @Override
    public void generateCustomBlockState(BlockModelGenerators blockModels) {
        blockModels.createTrivialBlock(this, TexturedModel.CUBE_TOP_BOTTOM);
    }
}
