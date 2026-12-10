package com.nightskyeternity.switchboard.mixin;

import com.nightskyeternity.switchboard.panel.PanelOccupancy;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FactoryPanelBehaviour.class)
public abstract class FactoryPanelBehaviourMixin {

    @Inject(method = "moveTo", at = @At("HEAD"), cancellable = true, remap = false)
    private void switchboard$blockMoveOntoCustom(FactoryPanelPosition newPos, ServerPlayer player, CallbackInfo ci) {
        var self = (FactoryPanelBehaviour) (Object) this;

        if (PanelOccupancy.isCustomSlotTaken(self.getWorld(), newPos.pos(), newPos.slot())) {
            ci.cancel();
        }
    }
}
