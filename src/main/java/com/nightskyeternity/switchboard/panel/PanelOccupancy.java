package com.nightskyeternity.switchboard.panel;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class PanelOccupancy {
    private PanelOccupancy() {
    }

    public static boolean isOccupied(FactoryPanelBehaviour panel, boolean vanillaActive) {
        if (vanillaActive) return true;

        CustomPanelBehaviour sidecar = panel.blockEntity.getBehaviour(CustomPanelBehaviour.TYPE);
        return sidecar != null && sidecar.isTaken(panel.slot);
    }

    public static boolean isCustomSlotTaken(Level level, BlockPos pos, PanelSlot slot) {
        CustomPanelBehaviour sidecar = BlockEntityBehaviour.get(level, pos, CustomPanelBehaviour.TYPE);
        return sidecar != null && sidecar.isTaken(slot);
    }
}
