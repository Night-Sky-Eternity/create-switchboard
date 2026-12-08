package com.nightskyeternity.switchboard.debug;

import com.nightskyeternity.switchboard.CreateSwitchboard;
import com.nightskyeternity.switchboard.content.gauge.SwitchboardPanelTypes;
import com.nightskyeternity.switchboard.panel.CustomPanelBehaviour;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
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
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * TEMPORARY DEBUG TOOL. Delete this whole file before a real build.
 * <p>
 * Right-click a Factory Gauge with a stick to put a Blank panel in the targeted
 * slot, sneak + right-click to remove it. Use an EMPTY slot for now:
 * slot ownership (Create vs Switchboard) is not handled yet.
 */
@EventBusSubscriber(modid = CreateSwitchboard.MODID)
public class DebugPanelToggle {

    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (FMLEnvironment.production) return;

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

        CustomPanelBehaviour sidecar = BlockEntityBehaviour.get(level, gaugePos, CustomPanelBehaviour.TYPE);
        if (sidecar == null) return;

        PanelSlot slot = debugTargetedSlot(gaugePos, gaugeState, event.getHitVec().getLocation(), event.getHitVec().getDirection());

        boolean wasTaken = sidecar.isTaken(slot);

        if (event.getEntity().isShiftKeyDown()) {
            sidecar.remove(slot);
        } else if (!wasTaken) {
            sidecar.put(slot, SwitchboardPanelTypes.BLANK.get().createInstance());
        }

        CreateSwitchboard.LOGGER.info("debug: pos={} slot={} state=({} to {})", gaugePos, slot, wasTaken, sidecar.isTaken(slot));

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static PanelSlot debugTargetedSlot(BlockPos gaugePos, BlockState gaugeState, Vec3 hit, Direction face) {
        Vec3 nudged = hit.add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.1));
        return FactoryPanelBlock.getTargetedSlot(gaugePos, gaugeState, nudged);
    }
}