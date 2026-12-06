package com.nightskyeternity.switchboard.panels;

import com.nightskyeternity.switchboard.CreateSwitchboard;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;


public class SwitchboardPanelBehaviour extends FilteringBehaviour {

    private static final EnumMap<PanelSlot, BehaviourType<SwitchboardPanelBehaviour>> TYPES = new EnumMap<>(PanelSlot.class);

    static {
        for (PanelSlot slot : PanelSlot.values())
            TYPES.put(slot, new BehaviourType<>());
    }

    private final PanelSlot slot;
    private boolean active;

    public SwitchboardPanelBehaviour(SmartBlockEntity be, PanelSlot slot) {
        super(be, new SwitchboardPanelSlotPositioning(slot));
        this.slot = slot;
    }

    public static EnumMap<PanelSlot, SwitchboardPanelBehaviour> createAll(FactoryPanelBlockEntity be) {
        var map = new EnumMap<PanelSlot, SwitchboardPanelBehaviour>(PanelSlot.class);
        for (PanelSlot slot : PanelSlot.values())
            map.put(slot, new SwitchboardPanelBehaviour(be, slot));
        return map;
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPES.get(slot);
    }

    public PanelSlot getSlot() {
        return slot;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        blockEntity.notifyUpdate();
    }

    // ---- Host lifecycle (called from the mixin) ----

    public void onHostRemoved() {
        if (active) removePanel();
    }

    public void onHostDestroyed() {
        if (!active) return;
        Level level = getWorld();
        if (level == null || level.isClientSide()) return;
        Block.popResource(level, getPos(), getItemStack().copy());
    }

    // ---- Shape logic ----
    public VoxelShape getShape(BlockState state) {
        return Shapes.create(SwitchboardPanelSlotPositioning.getBoxOfSlot(state, slot));
    }

    // ---- Panel logic ----

    /**
     * Tear down this panel (links, connections...). Named to avoid clashing with behaviour lifecycle hooks.
     */
    public void removePanel() {
        // TODO: implement panel teardown
        throw new UnsupportedOperationException("TODO: removePanel");
    }

    /**
     * The item this panel drops when the block is broken.
     */
    public ItemStack getItemStack() {
        // TODO: return the panel's item
        throw new UnsupportedOperationException("TODO: getItemStack");
    }

    public void enable() {
        active = true;
        blockEntity.notifyUpdate();
    }

    public void disable() {
        destroy();
        active = false;
        count = 0;
        setFilter(ItemStack.EMPTY);
        blockEntity.notifyUpdate();
    }

    // ---- Persistence: nest under a per-slot key ----

    private String nbtKey() {
        return CreateSwitchboard.MODID + ":" + slot.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        if (!active) return;
        CompoundTag panelTag = new CompoundTag();
        super.write(panelTag, registries, clientPacket);
        nbt.put(nbtKey(), panelTag);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        if (!nbt.contains(nbtKey())) {
            active = false;
            return;
        }
        active = true;
        super.read(nbt.getCompound(nbtKey()), registries, clientPacket);
    }
}
