package de.ellpeck.naturesaura.data;

import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.compat.Compat;
import de.ellpeck.naturesaura.items.ModItems;
import de.ellpeck.naturesaura.items.tools.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagCopyingItemTagProvider;

import java.util.concurrent.CompletableFuture;

public class ItemTagProvider extends BlockTagCopyingItemTagProvider {

    public static final TagKey<Item> REPAIRS_INFUSED_ARMOR = ItemTags.create(Identifier.fromNamespaceAndPath(NaturesAura.MOD_ID, "repairs_infused_armor"));
    public static final TagKey<Item> REPAIRS_SKY_ARMOR = ItemTags.create(Identifier.fromNamespaceAndPath(NaturesAura.MOD_ID, "repairs_sky_armor"));
    public static final TagKey<Item> REPAIRS_DEPTH_ARMOR = ItemTags.create(Identifier.fromNamespaceAndPath(NaturesAura.MOD_ID, "repairs_depth_armor"));

    public ItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags) {
        super(output, lookupProvider, blockTags, NaturesAura.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.copy(BlockTags.LOGS, ItemTags.LOGS);
        this.copy(BlockTags.PLANKS, ItemTags.PLANKS);
        this.copy(BlockTags.STAIRS, ItemTags.STAIRS);
        this.copy(BlockTags.LEAVES, ItemTags.LEAVES);
        this.copy(BlockTags.RAILS, ItemTags.RAILS);
        this.copy(BlockTags.SLABS, ItemTags.SLABS);

        this.tag(Tags.Items.RODS_WOODEN).add(ModItems.ANCIENT_STICK);

        this.tag(ItemTagProvider.REPAIRS_INFUSED_ARMOR).add(ModItems.INFUSED_IRON);
        this.tag(ItemTagProvider.REPAIRS_SKY_ARMOR).add(ModItems.SKY_INGOT);
        this.tag(ItemTagProvider.REPAIRS_DEPTH_ARMOR).add(ModItems.DEPTH_INGOT);
        this.tag(Tags.Items.INGOTS).add(ModItems.DEPTH_INGOT, ModItems.SKY_INGOT, ModItems.INFUSED_IRON);

        ModData.getAllModItems().filter(i -> i instanceof Item).map(i -> (Item) i).forEach(i -> {
            if (i instanceof ItemPickaxe) {
                this.tag(ItemTags.CLUSTER_MAX_HARVESTABLES).add(i);
                this.tag(ItemTags.PICKAXES).add(i);
            } else if (i instanceof ItemAxe) {
                this.tag(ItemTags.AXES).add(i);
            } else if (i instanceof ItemHoe) {
                this.tag(ItemTags.HOES).add(i);
            } else if (i instanceof ItemSword) {
                this.tag(ItemTags.SWORDS).add(i);
            } else if (i instanceof ItemShovel) {
                this.tag(ItemTags.SHOVELS).add(i);
            } else if (i instanceof ItemArmor a) {
                var tag = switch (a.getType()) {
                    case HELMET -> ItemTags.HEAD_ARMOR;
                    case CHESTPLATE -> ItemTags.CHEST_ARMOR;
                    case LEGGINGS -> ItemTags.LEG_ARMOR;
                    case BOOTS -> ItemTags.FOOT_ARMOR;
                    default -> null;
                };
                if (tag != null)
                    this.tag(tag).add(i);
            }
        });

        Compat.addItemTags(this);
    }

    @Override
    public TagAppender<Item, Item> tag(TagKey<Item> tag) {
        // super is protected, but CuriosCompat needs this
        return super.tag(tag);
    }
}
