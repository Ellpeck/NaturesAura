package de.ellpeck.naturesaura.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

public class AnimalSpawnerRecipe extends ModRecipe {

    public static final MapCodec<AnimalSpawnerRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        Identifier.CODEC.fieldOf("entity").forGetter(r -> r.entity.key().identifier()),
        Codec.INT.fieldOf("aura").forGetter(r -> r.aura),
        Codec.INT.fieldOf("time").forGetter(r -> r.time),
        Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.ingredients)
    ).apply(i, AnimalSpawnerRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, AnimalSpawnerRecipe> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(AnimalSpawnerRecipe.CODEC.codec());

    public final List<Ingredient> ingredients;
    public final Holder.Reference<EntityType<?>> entity;
    public final int aura;
    public final int time;

    public AnimalSpawnerRecipe(Identifier entityType, int aura, int time, List<Ingredient> ingredients) {
        this.ingredients = ingredients;
        this.entity = BuiltInRegistries.ENTITY_TYPE.get(entityType).orElse(null);
        this.aura = aura;
        this.time = time;
    }

    public Entity makeEntity(Level level, BlockPos pos) {
        // passed position is zero on the client, so we don't want to do initialization stuff for the entity
        if (pos == BlockPos.ZERO)
            return this.entity.value().create(level, EntitySpawnReason.SPAWNER);
        return this.entity.value().create((ServerLevel) level, null, pos, EntitySpawnReason.SPAWNER, false, false);
    }

    @Override
    public RecipeSerializer<? extends Recipe<DummyRecipeInput>> getSerializer() {
        return ModRecipes.ANIMAL_SPAWNER_SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<DummyRecipeInput>> getType() {
        return ModRecipes.ANIMAL_SPAWNER_TYPE;
    }
}
