package de.ellpeck.naturesaura.reg;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.tuple.Pair;

public interface ITintedItem {

    Pair<Identifier, MapCodec<? extends ItemTintSource>> getTintSource();

}
