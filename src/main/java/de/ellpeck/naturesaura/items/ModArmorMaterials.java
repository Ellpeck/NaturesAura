package de.ellpeck.naturesaura.items;

import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.data.ItemTagProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

public class ModArmorMaterials {

    public static final ArmorMaterial INFUSED = ModArmorMaterials.create(NaturesAura.MOD_ID + ":infused_iron",
        19, new int[]{2, 5, 6, 2}, 16, SoundEvents.ARMOR_EQUIP_IRON, 0, 0, ItemTagProvider.REPAIRS_INFUSED_EQUIPMENT);
    public static final ArmorMaterial SKY = ModArmorMaterials.create(NaturesAura.MOD_ID + ":sky",
        33, new int[]{3, 6, 8, 3}, 12, SoundEvents.ARMOR_EQUIP_DIAMOND, 2, 0, ItemTagProvider.REPAIRS_SKY_EQUIPMENT);
    public static final ArmorMaterial DEPTH = ModArmorMaterials.create(NaturesAura.MOD_ID + ":depth",
        37, new int[]{3, 6, 8, 3}, 18, SoundEvents.ARMOR_EQUIP_NETHERITE, 3, 1, ItemTagProvider.REPAIRS_DEPTH_EQUIPMENT);

    private static ArmorMaterial create(String nameIn, int durability, int[] damageReductionAmountsIn, int enchantmentValue, Holder<SoundEvent> equipSoundIn, float toughness, float knockbackResistance, TagKey<Item> repairIngredient) {
        var key = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.parse(nameIn));
        var defense = new EnumMap<ArmorType, Integer>(ArmorType.class);
        defense.put(ArmorType.BOOTS, damageReductionAmountsIn[0]);
        defense.put(ArmorType.LEGGINGS, damageReductionAmountsIn[1]);
        defense.put(ArmorType.CHESTPLATE, damageReductionAmountsIn[2]);
        defense.put(ArmorType.HELMET, damageReductionAmountsIn[3]);
        return new ArmorMaterial(durability, defense, enchantmentValue, equipSoundIn, toughness, knockbackResistance, repairIngredient, key);
    }

}
