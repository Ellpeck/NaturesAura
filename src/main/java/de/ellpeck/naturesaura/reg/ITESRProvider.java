package de.ellpeck.naturesaura.reg;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface ITESRProvider {

    @OnlyIn(Dist.CLIENT)
    void registerTESR();
}
