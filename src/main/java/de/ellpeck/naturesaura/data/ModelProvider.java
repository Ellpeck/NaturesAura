package de.ellpeck.naturesaura.data;

import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.reg.ICustomBlockState;
import de.ellpeck.naturesaura.reg.ICustomItemModel;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModelProvider extends net.minecraft.client.data.models.ModelProvider {

    public ModelProvider(PackOutput output) {
        super(output, NaturesAura.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        ModData.getAllModItems().forEach(i -> {
            // item models
            if (i instanceof ICustomItemModel) {
                ((ICustomItemModel) i).generateCustomItemModel(itemModels);
            } else if (i instanceof Item item) {
                itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
            }

            // block states
            if (i instanceof Block block) {
                if (block instanceof ICustomBlockState custom) {
                    custom.generateCustomBlockState(blockModels);
                } else {
                    blockModels.createTrivialCube(block);
                }
            }
        });
    }

    @Override
    public String getName() {
        return "Nature's Aura Item Models";
    }
}
