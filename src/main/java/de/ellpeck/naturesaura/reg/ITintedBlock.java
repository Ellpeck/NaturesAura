package de.ellpeck.naturesaura.reg;

import net.minecraft.client.color.block.BlockTintSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface ITintedBlock {

    @OnlyIn(Dist.CLIENT)
    BlockTintSource getTintSource();

}
