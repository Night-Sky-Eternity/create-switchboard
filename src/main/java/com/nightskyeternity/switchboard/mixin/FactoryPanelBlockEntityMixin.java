package com.nightskyeternity.switchboard.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.nightskyeternity.switchboard.api.SwitchboardPanelHolder;
import com.nightskyeternity.switchboard.panels.SwitchboardPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;

@Mixin(FactoryPanelBlockEntity.class)
public abstract class FactoryPanelBlockEntityMixin implements SwitchboardPanelHolder {

    // Set in addBehaviours(), which SmartBlockEntity's constructor calls.
    // Reminder: Don't add an initializer: it would run AFTER the super constructor and wipe the map.
    @Unique
    private EnumMap<PanelSlot, SwitchboardPanelBehaviour> switchboard$panels;

    @Override
    public Collection<SwitchboardPanelBehaviour> switchboard$panels() {
        return switchboard$panels.values();
    }

    @Override
    public SwitchboardPanelBehaviour switchboard$panel(PanelSlot slot) {
        return switchboard$panels.get(slot);
    }

    @Override
    public int switchboard$activePanels() {
        int n = 0;
        for (var b : switchboard$panels.values())
            if (b.isActive()) n++;
        return n;
    }

    @Inject(method = "addBehaviours", at = @At("TAIL"))
    private void switchboard$addBehaviours(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
        switchboard$panels = SwitchboardPanelBehaviour.createAll((FactoryPanelBlockEntity) (Object) this);
        behaviours.addAll(switchboard$panels.values());
    }

    @ModifyExpressionValue(method = "lazyTick", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBlockEntity;activePanels()I"))
    private int switchboard$countCustomInLazyTick(int original) {
        return original + switchboard$activePanels();
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void switchboard$remove(CallbackInfo ci) {
        switchboard$panels.values().forEach(SwitchboardPanelBehaviour::onHostRemoved);
    }

    @Inject(method = "destroy", at = @At("TAIL"))
    private void switchboard$destroy(CallbackInfo ci) {
        switchboard$panels.values().forEach(SwitchboardPanelBehaviour::onHostDestroyed);
    }
}
