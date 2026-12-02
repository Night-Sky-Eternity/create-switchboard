package com.nightskyeternity.switchboard.panels;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.NotImplementedException;


public class SwitchboardPanelBehaviour extends FilteringBehaviour {
    private final PanelSlot slot;
    public boolean active;


    public SwitchboardPanelBehaviour(SmartBlockEntity be, PanelSlot slot) {
        super(be, new SwitchboardPanelSlotPositioning(slot));
        this.slot = slot;
    }

    public PanelSlot getSlot() {
        return slot;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public BehaviourType<?> getType() {
        return null;
    }

    public void remove() {
        throw new NotImplementedException("TODO: implement remove");
    }

    public ItemStack getItemStack(PanelSlot slot) {
        throw new NotImplementedException("TODO: implement item stack retrieval");
    }
}
