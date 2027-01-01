package de.ellpeck.naturesaura.blocks;

import de.ellpeck.naturesaura.ModConfig;
import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.blocks.tiles.BlockEntityRFConverter;
import de.ellpeck.naturesaura.reg.IPickaxeBreakable;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockRFConverter extends BlockContainerImpl implements IPickaxeBreakable {

    public BlockRFConverter() {
        super("rf_converter", BlockEntityRFConverter.class, BlockRFConverter.makeProperties());
    }

    private static BlockBehaviour.Properties makeProperties() {
        var ret = Properties.of().sound(SoundType.STONE).strength(3);
        if (!ModConfig.instance.rfConverter.get())
            ret.overrideDescription("block." + NaturesAura.MOD_ID + ".rf_converter.disabled");
        return ret;
    }
}
