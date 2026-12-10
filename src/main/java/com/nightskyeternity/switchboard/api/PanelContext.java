package com.nightskyeternity.switchboard.api;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public record PanelContext(Level level, BlockPos pos, PanelSlot slot) {

    public boolean isClientSide() {
        return level.isClientSide();
    }
}
