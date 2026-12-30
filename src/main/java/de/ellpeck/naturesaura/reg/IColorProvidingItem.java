package de.ellpeck.naturesaura.reg;

import net.minecraft.client.color.item.ItemTintSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface IColorProvidingItem {

    @OnlyIn(Dist.CLIENT)
    ItemTintSource getItemColor();

}
