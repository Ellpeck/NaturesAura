package de.ellpeck.naturesaura.blocks;

import de.ellpeck.naturesaura.reg.ICustomBlockItem;
import de.ellpeck.naturesaura.reg.ICustomBlockState;
import de.ellpeck.naturesaura.reg.IModItem;
import de.ellpeck.naturesaura.reg.ModRegistry;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;

import java.util.function.Supplier;

public class BlockFlowerPot extends FlowerPotBlock implements ICustomBlockState, IModItem, ICustomBlockItem {

    public BlockFlowerPot(Supplier<FlowerPotBlock> emptyPot, Supplier<? extends Block> block, Properties props) {
        super(emptyPot, block, props);
        ModRegistry.ALL_ITEMS.add(this);
    }

    @Override
    public void generateCustomBlockState(BlockModelGenerators blockModels) {
        // no-op since the plants create the model themselves
    }

    @Override
    public String getBaseName() {
        return "potted_" + BuiltInRegistries.BLOCK.getKey(this.getPotted()).getPath();
    }

    @Override
    public BlockItem createItem(Block block, Item.Properties properties) {
        return null;
    }
}
