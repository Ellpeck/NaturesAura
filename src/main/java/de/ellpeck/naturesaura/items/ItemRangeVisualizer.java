package de.ellpeck.naturesaura.items;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import de.ellpeck.naturesaura.NaturesAura;
import de.ellpeck.naturesaura.api.render.IVisualizable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class ItemRangeVisualizer extends ItemImpl {

    public static final ListMultimap<Identifier, BlockPos> VISUALIZED_BLOCKS = ArrayListMultimap.create();
    public static final ListMultimap<Identifier, Entity> VISUALIZED_ENTITIES = ArrayListMultimap.create();
    public static final ListMultimap<Identifier, BlockPos> VISUALIZED_RAILS = ArrayListMultimap.create();

    public ItemRangeVisualizer() {
        super("range_visualizer", new Properties().stacksTo(1));
        NeoForge.EVENT_BUS.register(new EventHandler());
    }

    public static void clear() {
        if (!ItemRangeVisualizer.VISUALIZED_BLOCKS.isEmpty())
            ItemRangeVisualizer.VISUALIZED_BLOCKS.clear();
        if (!ItemRangeVisualizer.VISUALIZED_ENTITIES.isEmpty())
            ItemRangeVisualizer.VISUALIZED_ENTITIES.clear();
        if (!ItemRangeVisualizer.VISUALIZED_RAILS.isEmpty())
            ItemRangeVisualizer.VISUALIZED_RAILS.clear();
    }

    public static <T> void visualize(Player player, ListMultimap<Identifier, T> map, Identifier dim, T value) {
        if (map.containsEntry(dim, value)) {
            map.remove(dim, value);
            player.sendOverlayMessage(Component.translatable("info." + NaturesAura.MOD_ID + ".range_visualizer.end"));
        } else {
            map.put(dim, value);
            player.sendOverlayMessage(Component.translatable("info." + NaturesAura.MOD_ID + ".range_visualizer.start"));
        }
    }

    @Override
    public InteractionResult use(Level levelIn, Player playerIn, InteractionHand handIn) {
        if (playerIn.isShiftKeyDown()) {
            ItemRangeVisualizer.clear();
            ItemRangeVisualizer.clear();
            playerIn.sendOverlayMessage(Component.translatable("info." + NaturesAura.MOD_ID + ".range_visualizer.end_all"));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        var block = state.getBlock();
        if (block instanceof IVisualizable) {
            if (level.isClientSide())
                ItemRangeVisualizer.visualize(context.getPlayer(), ItemRangeVisualizer.VISUALIZED_BLOCKS, level.dimension().identifier(), pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public class EventHandler {

        @SubscribeEvent
        public void onInteract(PlayerInteractEvent.EntityInteractSpecific event) {
            var stack = event.getItemStack();
            if (stack.isEmpty() || stack.getItem() != ItemRangeVisualizer.this)
                return;
            var entity = event.getTarget();
            if (entity instanceof IVisualizable) {
                if (entity.level().isClientSide()) {
                    var dim = entity.level().dimension().identifier();
                    ItemRangeVisualizer.visualize(event.getEntity(), ItemRangeVisualizer.VISUALIZED_ENTITIES, dim, entity);
                }
                event.getEntity().swing(event.getHand());
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }
    }
}
