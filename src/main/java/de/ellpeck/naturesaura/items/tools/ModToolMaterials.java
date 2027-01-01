package de.ellpeck.naturesaura.items.tools;

import de.ellpeck.naturesaura.data.ItemTagProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

public class ModToolMaterials {

    public static final ToolMaterial INFUSED = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6, 2, 16, ItemTagProvider.REPAIRS_INFUSED_EQUIPMENT);
    public static final ToolMaterial SKY = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1500, 8, 3, 12, ItemTagProvider.REPAIRS_SKY_EQUIPMENT);
    public static final ToolMaterial DEPTH = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 10, 5, 18, ItemTagProvider.REPAIRS_DEPTH_EQUIPMENT);

}
