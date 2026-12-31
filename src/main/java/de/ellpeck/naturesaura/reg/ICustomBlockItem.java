package de.ellpeck.naturesaura.reg;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface ICustomBlockItem {
    BlockItem createItem(Block block, Item.Properties properties);
}
