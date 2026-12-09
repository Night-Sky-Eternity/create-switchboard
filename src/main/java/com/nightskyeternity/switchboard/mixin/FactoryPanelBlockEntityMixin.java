package com.nightskyeternity.switchboard.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.nightskyeternity.switchboard.panel.CustomPanelBehaviour;
import com.nightskyeternity.switchboard.panel.PanelOccupancy;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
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
        var self = (FactoryPanelBlockEntity) (Object) this;

        behaviours.add(new CustomPanelBehaviour(self));
    }

    @ModifyReturnValue(method = "activePanels", at = @At("RETURN"))
    private int switchboard$activePanels(int original) {
        var self = (FactoryPanelBlockEntity) (Object) this;

        CustomPanelBehaviour sidecar = self.getBehaviour(CustomPanelBehaviour.TYPE);
        return sidecar == null ? original : original + sidecar.count();
    }

    // undo our activePanels() addition: only vanilla gauges drop items here
    @WrapOperation(method = "destroy", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBlockEntity;activePanels()I"))
    private int switchboard$vanillaOnlyForDestroy(FactoryPanelBlockEntity instance, Operation<Integer> original) {
        int total = original.call(instance);
        CustomPanelBehaviour sidecar = instance.getBehaviour(CustomPanelBehaviour.TYPE);
        return sidecar == null ? total : total - sidecar.count();
    }

    @WrapOperation(method = "addPanel", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;isActive()Z"))
    private boolean switchboard$includeCustomInAddPanel(FactoryPanelBehaviour panel, Operation<Boolean> original) {
        return PanelOccupancy.isOccupied(panel, original.call(panel));
    }


    @WrapOperation(method = "getShape", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBehaviour;isActive()Z"))
    private boolean switchboard$includeCustomInShape(FactoryPanelBehaviour panel, Operation<Boolean> original) {
        return PanelOccupancy.isOccupied(panel, original.call(panel));
    }
}
