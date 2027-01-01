package de.ellpeck.naturesaura.api.aura.item;

import de.ellpeck.naturesaura.api.aura.container.IAuraContainer;
import net.minecraft.world.entity.EquipmentSlot;

public interface IAuraRecharge {

    boolean rechargeFromContainer(IAuraContainer container, int inventorySlot, EquipmentSlot slot);

}
