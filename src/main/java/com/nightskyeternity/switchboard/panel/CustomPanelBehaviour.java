package com.nightskyeternity.switchboard.panel;

import com.nightskyeternity.switchboard.api.PanelInstance;
import com.nightskyeternity.switchboard.api.PanelType;
import com.nightskyeternity.switchboard.api.SwitchboardRegistries;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.nightskyeternity.switchboard.Reporter.reportBadData;

public class CustomPanelBehaviour extends BlockEntityBehaviour {
    public static final BehaviourType<CustomPanelBehaviour> TYPE = new BehaviourType<>();
    private static final String NBT_KEY = "SwitchboardGauges";
    private final Map<PanelSlot, PanelInstance> panels = new EnumMap<>(PanelSlot.class);

    public CustomPanelBehaviour(SmartBlockEntity be) {
        super(be);
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    public boolean put(PanelSlot slot, PanelInstance gauge) {
        if (PanelOccupancy.isOccupied(blockEntity, slot)) return false;
        panels.put(slot, gauge);
        notifyUpdate();
        return true;
    }

    public int count() {
        return panels.size();
    }

    public void remove(PanelSlot slot) {
        if (panels.remove(slot) != null) notifyUpdate();
    }

    @Nullable
    public PanelInstance get(PanelSlot slot) {
        return panels.get(slot);
    }

    public boolean isTaken(PanelSlot slot) {
        return panels.containsKey(slot);
    }

    private void notifyUpdate() {
        if (blockEntity instanceof FactoryPanelBlockEntity fpbe) {
            fpbe.redraw = true;
            fpbe.lastShape = null;
        }
        blockEntity.setChanged();
        blockEntity.sendData();
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        ListTag list = new ListTag();
        panels.forEach((slot, gauge) -> {
            // safe: It can return null if the type isn't registered.
            ResourceLocation typeId = Objects.requireNonNull(SwitchboardRegistries.PANEL_TYPES.getKey(gauge.getType()));

            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("Slot", slot.name());
            entryTag.putString("Type", typeId.toString());

            CompoundTag data = new CompoundTag();
            gauge.save(data, registries);
            entryTag.put("Data", data);

            list.add(entryTag);
        });
        nbt.put(NBT_KEY, list);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        panels.clear();

        ListTag list = nbt.getList(NBT_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entryTag = list.getCompound(i);

            String slotName = entryTag.getString("Slot");
            PanelSlot slot;
            try {
                slot = PanelSlot.valueOf(slotName);
            } catch (IllegalArgumentException e) {
                reportBadData(blockEntity, "Unknown slot '" + slotName + "'");
                continue;
            }

            String typeName = entryTag.getString("Type");
            ResourceLocation typeId = ResourceLocation.tryParse(typeName);
            Optional<PanelType> type = typeId == null ? Optional.empty() : SwitchboardRegistries.PANEL_TYPES.getOptional(typeId);
            if (type.isEmpty()) {
                reportBadData(blockEntity, "Unknown gauge type '" + typeName + "'");
                continue;
            }

            PanelInstance gauge = type.get().createInstance();
            gauge.load(entryTag.getCompound("Data"), registries);
            panels.put(slot, gauge);
        }
    }


}
