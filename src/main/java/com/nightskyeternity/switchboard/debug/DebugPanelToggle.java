package com.nightskyeternity.switchboard.debug;

import com.nightskyeternity.switchboard.CreateSwitchboard;
import com.nightskyeternity.switchboard.api.SwitchboardPanelHolder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * TEMPORARY DEBUG TOOL. Delete this whole file before a real build.
 * <p>
 * Right-click a Factory Gauge with a plain stick to toggle the Switchboard
 * panel in the slot you are pointing at. Use an EMPTY slot for now:
 * slot ownership (Create vs Switchboard) is not handled yet.
 */
@EventBusSubscriber(modid = CreateSwitchboard.MODID)
public class DebugPanelToggle {

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide()) return;
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!event.getItemStack().is(Items.STICK)) return;

        BlockPos clicked = event.getPos();
        BlockState clickedState = level.getBlockState(clicked);

        BlockPos gaugePos;
        if (AllBlocks.FACTORY_GAUGE.has(clickedState)) {
            gaugePos = clicked;
        } else {
            Direction face = event.getFace();
            if (face == null) return;
            gaugePos = clicked.relative(face);
        }

        BlockState gaugeState = level.getBlockState(gaugePos);
        if (!AllBlocks.FACTORY_GAUGE.has(gaugeState)) return;
        if (!(level.getBlockEntity(gaugePos) instanceof SwitchboardPanelHolder holder)) return;

        PanelSlot slot = debugTargetedSlot(gaugePos, gaugeState, event.getHitVec().getLocation(), event.getHitVec().getDirection());

        CreateSwitchboard.LOGGER.info("debug: slot={} hit={} face={}", slot, event.getHitVec().getLocation(), event.getHitVec().getDirection());

        if (event.getEntity().isShiftKeyDown()) {
            if (holder.switchboard$panel(slot).isActive()) holder.switchboard$disablePanel(slot);
        } else {
            if (!holder.switchboard$panel(slot).isActive()) holder.switchboard$enablePanel(slot);
        }

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }


    private static PanelSlot debugTargetedSlot(BlockPos gaugePos, BlockState gaugeState, Vec3 hit, Direction face) {
        Vec3 nudged = hit.add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.1));
        return FactoryPanelBlock.getTargetedSlot(gaugePos, gaugeState, nudged);
    }
}
