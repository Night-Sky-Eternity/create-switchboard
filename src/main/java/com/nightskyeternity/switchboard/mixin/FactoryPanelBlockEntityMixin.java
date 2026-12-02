package com.nightskyeternity.switchboard.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.nightskyeternity.switchboard.api.SwitchboardPanelHolder;
import com.nightskyeternity.switchboard.panels.SwitchboardPanelBehaviour;
import com.nightskyeternity.switchboard.panels.SwitchboardPanelSlotPositioning;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumMap;
import java.util.List;

@Mixin(FactoryPanelBlockEntity.class)
public class FactoryPanelBlockEntityMixin implements SwitchboardPanelHolder {

    @Unique
    public EnumMap<PanelSlot, SwitchboardPanelBehaviour> switchboard$panels;

    // Shape cache
    @Unique
    private VoxelShape switchboard$cachedShape;
    @Unique
    private VoxelShape switchboard$cachedFrom;
    @Unique
    private boolean switchboard$redraw;

    @Unique
    @Override
    public int switchboard$activePanels() {
        if (switchboard$panels == null) return 0;
        int result = 0;
        for (SwitchboardPanelBehaviour b : switchboard$panels.values())
            if (b.isActive()) result++;
        return result;
    }

    @Inject(method = "addBehaviours", at = @At("TAIL"))
    private void switchboard$addBehaviours(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
        var self = (FactoryPanelBlockEntity) (Object) this;
        switchboard$panels = new EnumMap<>(PanelSlot.class);
        for (PanelSlot slot : PanelSlot.values()) {
            var b = new SwitchboardPanelBehaviour(self, slot);
            switchboard$panels.put(slot, b);
            behaviours.add(b);
        }
    }

    @ModifyExpressionValue(method = "lazyTick", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/logistics/factoryBoard/FactoryPanelBlockEntity;activePanels()I"))
    private int switchboard$countCustomInLazyTick(int original) {
        return original + switchboard$activePanels();
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void switchboard$remove(CallbackInfo ci) {
        if (switchboard$panels == null) return;
        for (SwitchboardPanelBehaviour b : switchboard$panels.values())
            if (b.isActive()) b.remove();
    }

    @Inject(method = "destroy", at = @At("TAIL"))
    private void switchboard$destroy(CallbackInfo ci) {
        if (switchboard$panels == null) return;
        var self = (FactoryPanelBlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide()) return;

        for (var entry : switchboard$panels.entrySet()) {
            SwitchboardPanelBehaviour b = entry.getValue();
            if (!b.isActive()) continue;
            ItemStack stack = b.getItemStack(entry.getKey());
            Block.popResource(level, self.getBlockPos(), stack.copy());
        }
    }

    // ---- Shape ----

    @ModifyReturnValue(method = "getShape", at = @At("RETURN"))
    private VoxelShape switchboard$getShape(VoxelShape original) {
        if (switchboard$panels == null) return original;
        if (switchboard$cachedShape != null && switchboard$cachedFrom == original) return switchboard$cachedShape;

        var self = (FactoryPanelBlockEntity) (Object) this;
        BlockState state = self.getBlockState();

        VoxelShape mine = Shapes.empty();
        for (var entry : switchboard$panels.entrySet()) {
            if (!entry.getValue().isActive()) continue;
            mine = Shapes.or(mine, Shapes.create(SwitchboardPanelSlotPositioning.getBoxOfSlot(state, entry.getKey())));
        }

        switchboard$cachedFrom = original;
        switchboard$cachedShape = mine.isEmpty() ? original : Shapes.or(original, mine);
        return switchboard$cachedShape;
    }

    // Server: call when one of the panels is enabled/disabled
    @Unique
    @Override
    public void switchboard$invalidateShape() {
        var self = (FactoryPanelBlockEntity) (Object) this;
        switchboard$cachedShape = null;
        switchboard$cachedFrom = null;
        switchboard$redraw = true;
        self.sendData();
    }

    // Server -> client: attach the marker
    @Inject(method = "write", at = @At("TAIL"))
    private void switchboard$write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (clientPacket && switchboard$redraw) {
            NBTHelper.putMarker(tag, "SwitchboardRedraw");
            switchboard$redraw = false;
        }
    }

    // Client: react to the marker
    @Inject(method = "read", at = @At("TAIL"))
    private void switchboard$read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (clientPacket && tag.contains("SwitchboardRedraw")) {
            switchboard$cachedShape = null;
            switchboard$cachedFrom = null;

            var self = (FactoryPanelBlockEntity) (Object) this;
            Level level = self.getLevel();
            if (level != null)
                level.sendBlockUpdated(self.getBlockPos(), self.getBlockState(), self.getBlockState(), 16);
        }
    }
}