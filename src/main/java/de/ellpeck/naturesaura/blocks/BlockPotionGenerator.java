package de.ellpeck.naturesaura.blocks;

import de.ellpeck.naturesaura.blocks.tiles.BlockEntityPotionGenerator;
import de.ellpeck.naturesaura.reg.ICustomBlockState;
import de.ellpeck.naturesaura.reg.IPickaxeBreakable;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.model.TexturedModel;

public class BlockPotionGenerator extends BlockContainerImpl implements ICustomBlockState, IPickaxeBreakable {

    public BlockPotionGenerator() {
        super("potion_generator", BlockEntityPotionGenerator.class, Properties.of().strength(5F));
    }

    @Override
    public void generateCustomBlockState(BlockModelGenerators blockModels) {
        blockModels.createTrivialBlock(this, TexturedModel.CUBE_TOP_BOTTOM);
    }

}
