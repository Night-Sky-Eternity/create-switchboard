package com.nightskyeternity.switchboard.panel;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class PanelOccupancy {
    private PanelOccupancy() {
    }

    // primary: the real logic
    public static boolean isOccupied(SmartBlockEntity be, PanelSlot slot) {
        if (be instanceof FactoryPanelBlockEntity fpbe) {
            FactoryPanelBehaviour vanilla = fpbe.panels.get(slot);
            if (vanilla != null && vanilla.isActive()) return true;
        }
        CustomPanelBehaviour sidecar = be.getBehaviour(CustomPanelBehaviour.TYPE);
        return sidecar != null && sidecar.isTaken(slot);
    }

    // convenience: delegates to the one above
    public static boolean isOccupied(FactoryPanelBehaviour panel) {
        return isOccupied(panel.blockEntity, panel.slot);
    }

    public static boolean isCustomSlotTaken(Level level, BlockPos pos, PanelSlot slot) {
        CustomPanelBehaviour sidecar = BlockEntityBehaviour.get(level, pos, CustomPanelBehaviour.TYPE);
        return sidecar != null && sidecar.isTaken(slot);
    }
}
