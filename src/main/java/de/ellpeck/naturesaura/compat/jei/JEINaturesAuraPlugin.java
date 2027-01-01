package de.ellpeck.naturesaura.compat.jei;

import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import de.ellpeck.naturesaura.blocks.ModBlocks;
import de.ellpeck.naturesaura.items.ItemAuraBottle;
import de.ellpeck.naturesaura.items.ItemEffectPowder;
import de.ellpeck.naturesaura.items.ModItems;
import de.ellpeck.naturesaura.recipes.*;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

@JeiPlugin
public class JEINaturesAuraPlugin implements IModPlugin {

    public static final IRecipeType<TreeRitualRecipe> TREE_RITUAL = IRecipeType.create(NaturesAura.MOD_ID, "tree_ritual", TreeRitualRecipe.class);
    public static final IRecipeType<AltarRecipe> ALTAR = IRecipeType.create(NaturesAura.MOD_ID, "altar", AltarRecipe.class);
    public static final IRecipeType<OfferingRecipe> OFFERING = IRecipeType.create(NaturesAura.MOD_ID, "offering", OfferingRecipe.class);
    public static final IRecipeType<AnimalSpawnerRecipe> SPAWNER = IRecipeType.create(NaturesAura.MOD_ID, "animal_spawner", AnimalSpawnerRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(NaturesAura.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        var helper = registry.getJeiHelpers().getGuiHelper();
        registry.addRecipeCategories(
            new TreeRitualCategory(helper),
            new AltarCategory(helper),
            new OfferingCategory(helper),
            new AnimalSpawnerCategory(helper)
        );
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, ModItems.EFFECT_POWDER, (i, _) -> ItemEffectPowder.getEffect(i));
        registration.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, ModItems.AURA_BOTTLE, (i, _) -> ItemAuraBottle.getType(i).getName());

        ISubtypeInterpreter<ItemStack> auraInterpreter = (i, _) -> {
            var container = i.getCapability(NaturesAuraAPI.AURA_CONTAINER_ITEM_CAPABILITY);
            return container != null ? container.getStoredAura() : null;
        };
        registration.registerSubtypeInterpreter(ModItems.AURA_CACHE, auraInterpreter);
        registration.registerSubtypeInterpreter(ModItems.AURA_TROVE, auraInterpreter);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(JEINaturesAuraPlugin.TREE_RITUAL, new ItemStack(ModBlocks.GOLD_POWDER));
        registration.addCraftingStation(JEINaturesAuraPlugin.TREE_RITUAL, new ItemStack(ModBlocks.WOOD_STAND));
        registration.addCraftingStation(JEINaturesAuraPlugin.ALTAR, new ItemStack(ModBlocks.NATURE_ALTAR));
        registration.addCraftingStation(JEINaturesAuraPlugin.OFFERING, new ItemStack(ModBlocks.OFFERING_TABLE));
        registration.addCraftingStation(JEINaturesAuraPlugin.SPAWNER, new ItemStack(ModBlocks.ANIMAL_SPAWNER));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var manager = Minecraft.getInstance().level.getServer().getRecipeManager().recipeMap();
        registration.addRecipes(JEINaturesAuraPlugin.TREE_RITUAL, manager.byType(ModRecipes.TREE_RITUAL_TYPE).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(JEINaturesAuraPlugin.ALTAR, manager.byType(ModRecipes.ALTAR_TYPE).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(JEINaturesAuraPlugin.OFFERING, manager.byType(ModRecipes.OFFERING_TYPE).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(JEINaturesAuraPlugin.SPAWNER, manager.byType(ModRecipes.ANIMAL_SPAWNER_TYPE).stream().map(RecipeHolder::value).toList());
    }

}
