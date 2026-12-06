package com.nightskyeternity.switchboard.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.nightskyeternity.switchboard.api.SwitchboardPanelHolder;
import com.nightskyeternity.switchboard.panels.SwitchboardPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;

@Mixin(FactoryPanelBlockEntity.class)
public abstract class FactoryPanelBlockEntityMixin implements SwitchboardPanelHolder {

    @Shadow
    public EnumMap<PanelSlot, FactoryPanelBehaviour> panels;
    // Set in addBehaviours(), which SmartBlockEntity's constructor calls.
    // Reminder: Don't add an initializer: it would run AFTER the super constructor and wipe the map.
    @Unique
    private EnumMap<PanelSlot, SwitchboardPanelBehaviour> switchboard$panels;

    // shape cache
    @Unique
    private VoxelShape switchboard$cachedShape;
    @Unique
    private VoxelShape switchboard$cachedFrom;
    @Unique
    private boolean switchboard$redraw;

    // Interface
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

    @Override
    public void switchboard$invalidateShape() {
        switchboard$cachedShape = null;
        switchboard$cachedFrom = null;
        switchboard$redraw = true;
        ((FactoryPanelBlockEntity) (Object) this).sendData();
    }

    // TEMP : only until we have proper place/remouve hooks
    @Override
    public void switchboard$enablePanel(PanelSlot slot) {
        switchboard$panel(slot).enable();
        switchboard$invalidateShape();
    }

    @Override
    public void switchboard$disablePanel(PanelSlot slot) {
        switchboard$panel(slot).disable();
        switchboard$invalidateShape();
    }

    // Injections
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

    @ModifyReturnValue(method = "getShape", at = @At("RETURN"))
    private VoxelShape switchboard$getShape(VoxelShape original) {
        // 1. cache hit? return cachedShape
        if (switchboard$panels == null) return original;
        if (switchboard$cachedShape != null && switchboard$cachedFrom == original) return switchboard$cachedShape;

        // 2. build "mine" from the active panels
        var self = (FactoryPanelBlockEntity) (Object) this;
        BlockState state = self.getBlockState();

        VoxelShape mine = Shapes.empty();
        for (var b : switchboard$panels.values()) {
            if (!b.isActive()) continue;
            mine = Shapes.or(mine, b.getShape(state));
        }

        // 3. store cachedFrom / cachedShape
        switchboard$cachedFrom = original; // stores the pointer
        switchboard$cachedShape = mine.isEmpty() ? original : Shapes.or(original, mine);

        // 4. return the merged shape (or original if mine is empty)
        return switchboard$cachedShape;
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void switchboard$write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (clientPacket && switchboard$redraw) {
            tag.putBoolean("SwitchboardRedraw", true);
            switchboard$redraw = false;
        }
    }

    @Inject(method = "read", at = @At("TAIL"))
    private void switchboard$read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (clientPacket && tag.contains("SwitchboardRedraw")) {
            switchboard$cachedShape = null;
            switchboard$cachedFrom = null;

            var self = (FactoryPanelBlockEntity) (Object) this;
            Level level = self.getLevel();

            if (level == null) return;

            BlockState state = self.getBlockState();
            level.sendBlockUpdated(self.getBlockPos(), state, state, Block.UPDATE_KNOWN_SHAPE);
        }
    }

}
