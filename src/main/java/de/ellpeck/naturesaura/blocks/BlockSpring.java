package de.ellpeck.naturesaura.blocks;

import de.ellpeck.naturesaura.blocks.tiles.BlockEntitySpring;
import de.ellpeck.naturesaura.reg.ICustomBlockState;
import de.ellpeck.naturesaura.reg.IPickaxeBreakable;
import de.ellpeck.naturesaura.reg.ITintedBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class BlockSpring extends BlockContainerImpl implements ICustomBlockState, ITintedBlock, BucketPickup, IPickaxeBreakable {

    public BlockSpring() {
        super("spring", BlockEntitySpring.class, Properties.ofFullCopy(Blocks.STONE_BRICKS));
    }

    @Override
    public List<BlockTintSource> getTintSources() {
        return List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                var player = Minecraft.getInstance().player;
                if (player == null)
                    return 0;
                return BiomeColors.getAverageWaterColor((ClientLevel) player.level(), player.blockPosition());
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return level == null || pos == null ? -1 : BiomeColors.getAverageWaterColor(level, pos);
            }
        });
    }

    @Override
    public void generateCustomBlockState(BlockModelGenerators blockModels) {
        var existing = ModelLocationUtils.getModelLocation(this);
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(this, BlockModelGenerators.plainVariant(existing)));
    }

    @Override
    public ItemStack pickupBlock(@Nullable LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof BlockEntitySpring spring && spring.tryConsumeAura(2500))
            return new ItemStack(Items.WATER_BUCKET);
        return ItemStack.EMPTY;
    }

    @Override
    @SuppressWarnings({"deprecation", "RedundantSuppression"})
    public Optional<SoundEvent> getPickupSound() {
        return Fluids.WATER.getPickupSound();
    }

}
