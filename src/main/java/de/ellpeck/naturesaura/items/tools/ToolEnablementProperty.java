package de.ellpeck.naturesaura.items.tools;

import com.mojang.serialization.MapCodec;
import de.ellpeck.naturesaura.Helper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class ToolEnablementProperty implements ConditionalItemModelProperty {

    public static final MapCodec<ToolEnablementProperty> CODEC = MapCodec.unit(new ToolEnablementProperty());

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        return Helper.isToolEnabled(itemStack);
    }

    @Override
    public MapCodec<? extends ConditionalItemModelProperty> type() {
        return ToolEnablementProperty.CODEC;
    }

}
