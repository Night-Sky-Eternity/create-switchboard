package com.nightskyeternity.switchboard.mixin;

import com.nightskyeternity.switchboard.panel.CustomPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(FactoryPanelBlockEntity.class)
public abstract class FactoryPanelBlockEntityMixin {

    @Inject(method = "addBehaviours", at = @At("TAIL"), remap = false)
    private void switchboard$addSidecar(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
        behaviours.add(new CustomPanelBehaviour((FactoryPanelBlockEntity) (Object) this));
    }
}
