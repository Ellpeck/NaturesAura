package de.ellpeck.naturesaura.api.aura.type;

import de.ellpeck.naturesaura.api.NaturesAuraAPI;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

public class BasicAuraType implements IAuraType {

    private final Identifier name;
    private final int color;
    private final int priority;
    private final Set<Identifier> dimensions = new HashSet<>();

    public BasicAuraType(Identifier name, ResourceKey<Level> dimension, int color, int priority) {
        this.name = name;
        this.color = color;
        this.priority = priority;
        if (dimension != null)
            this.dimensions.add(dimension.identifier());
    }

    public BasicAuraType register() {
        NaturesAuraAPI.AURA_TYPES.put(this.name, this);
        return this;
    }

    @Override
    public Identifier getName() {
        return this.name;
    }

    @Override
    public boolean isPresentInLevel(Level level) {
        return this.dimensions.isEmpty() || this.dimensions.contains(level.dimension().identifier());
    }

    @Override
    public int getColor() {
        return this.color;
    }

    @Override
    public int getPriority() {
        return this.priority;
    }

    public void addDimensionType(Identifier type) {
        this.dimensions.add(type);
    }
}
