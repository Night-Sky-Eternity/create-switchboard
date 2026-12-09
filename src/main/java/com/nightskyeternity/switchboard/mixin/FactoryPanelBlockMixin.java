package com.nightskyeternity.switchboard.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.nightskyeternity.switchboard.panel.PanelOccupancy;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FactoryPanelBlock.class)
public class FactoryPanelBlockMixin {
    @WrapOperation(method = "canBeReplaced", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;isActive()Z"))
    private boolean switchboard$includeCustomInCanBeReplaced(FactoryPanelBehaviour panel, Operation<Boolean> original) {
        return PanelOccupancy.isOccupied(panel, original.call(panel));
    }
}
