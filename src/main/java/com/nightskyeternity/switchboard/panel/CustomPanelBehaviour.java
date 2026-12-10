package com.nightskyeternity.switchboard.panel;

import com.nightskyeternity.switchboard.api.PanelContext;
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

import java.util.*;
import java.util.function.BiConsumer;

import static com.nightskyeternity.switchboard.Reporter.reportBadData;

public class CustomPanelBehaviour extends BlockEntityBehaviour {
    public static final BehaviourType<CustomPanelBehaviour> TYPE = new BehaviourType<>();
    private static final String NBT_KEY = "SwitchboardGauges";

    private final Map<PanelSlot, Slotted> panels = new EnumMap<>(PanelSlot.class);
    private boolean initialized = false;

    public CustomPanelBehaviour(SmartBlockEntity be) {
        super(be);
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    // ---------------------------------------------------------------- public API

    public boolean put(PanelSlot slot, PanelInstance panel) {
        if (PanelOccupancy.isOccupied(blockEntity, slot)) return false;
        attach(slot, panel);
        notifyUpdate();
        return true;
    }

    public void remove(PanelSlot slot) {
        if (detach(slot)) notifyUpdate();
    }

    public int count() {
        return panels.size();
    }

    @Nullable
    public PanelInstance get(PanelSlot slot) {
        Slotted s = panels.get(slot);
        return s == null ? null : s.panel;
    }

    public boolean isTaken(PanelSlot slot) {
        return panels.containsKey(slot);
    }

    // ---------------------------------------------------------------- lifecycle

    @Override
    public void initialize() {
        super.initialize();
        initialized = true;
        forEachLive((slot, s) -> s.panel.initialize(ctx(slot)));
    }

    @Override
    public void tick() {
        // No super.tick(): Create keeps one lazy counter per behaviour, we keep one per slot.
        forEachLive((slot, s) -> {
            PanelContext ctx = ctx(slot);
            s.panel.tick(ctx);
            if (!isLive(slot, s)) return; // removed or replaced during its own tick

            if (--s.lazyCounter <= 0) {
                s.lazyCounter = Math.max(1, s.panel.lazyTickRate());
                s.panel.lazyTick(ctx);
            }
        });
    }

    @Override
    public void unload() {
        super.unload();
        if (!initialized) return;
        forEachLive((slot, s) -> s.panel.unload(ctx(slot)));
    }

    @Override
    public void destroy() {
        super.destroy();
        forEachLive((slot, s) -> s.panel.destroy(ctx(slot)));
    }

    // ---------------------------------------------------------------- arrival / departure

    // The panel enters the map first, then hooks run. Hooks only run once the block entity is live.
    private void attach(PanelSlot slot, PanelInstance panel) {
        panels.put(slot, new Slotted(panel));
        if (initialized) {
            PanelContext ctx = ctx(slot);
            panel.initialize(ctx);
            panel.onAdded(ctx);
        }
    }

    // The panel leaves the map first (so hooks can't re-enter on it), then hooks run.
    private boolean detach(PanelSlot slot) {
        Slotted s = panels.remove(slot);
        if (s == null) return false;
        if (initialized) {
            PanelContext ctx = ctx(slot);
            s.panel.onRemoved(ctx);
            s.panel.unload(ctx);
        }
        return true;
    }

    // ---------------------------------------------------------------- NBT

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        ListTag list = new ListTag();
        panels.forEach((slot, s) -> {
            // safe: It can return null if the type isn't registered.
            ResourceLocation typeId = Objects.requireNonNull(SwitchboardRegistries.PANEL_TYPES.getKey(s.panel.getType()));

            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("Slot", slot.name());
            entryTag.putString("Type", typeId.toString());

            CompoundTag data = new CompoundTag();
            s.panel.save(data, registries, clientPacket);
            entryTag.put("Data", data);

            list.add(entryTag);
        });
        nbt.put(NBT_KEY, list);
    }

    // Reconciles instead of rebuilding: a slot keeping the same type keeps its instance
    // (and its state and lazy counter); only real changes create or drop panels.
    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        EnumSet<PanelSlot> seen = EnumSet.noneOf(PanelSlot.class);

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

            if (!seen.add(slot)) {
                reportBadData(blockEntity, "Duplicate slot '" + slotName + "'");
                continue;
            }

            CompoundTag data = entryTag.getCompound("Data");
            Slotted existing = panels.get(slot);
            if (existing != null && existing.panel.getType() == type.get()) {
                existing.panel.load(data, registries, clientPacket);
                continue;
            }

            detach(slot); // a different type sat here: it leaves first
            PanelInstance panel = type.get().createInstance();
            panel.load(data, registries, clientPacket);
            attach(slot, panel);
        }

        // Slots missing from the tag (or with bad entries) lose their panel.
        for (PanelSlot slot : EnumSet.complementOf(seen)) {
            detach(slot);
        }
    }

    // ---------------------------------------------------------------- helpers

    private void notifyUpdate() {
        if (blockEntity instanceof FactoryPanelBlockEntity fpbe) {
            fpbe.redraw = true;
            fpbe.lastShape = null;
        }
        blockEntity.setChanged();
        blockEntity.sendData();
    }

    private PanelContext ctx(PanelSlot slot) {
        return new PanelContext(getWorld(), getPos(), slot);
    }

    private boolean isLive(PanelSlot slot, Slotted s) {
        return panels.get(slot) == s;
    }

    // Iterates a copy (panels may add/remove during hooks) and skips entries
    // removed or replaced earlier in the same loop.
    private void forEachLive(BiConsumer<PanelSlot, Slotted> action) {
        if (panels.isEmpty()) return; // most gauges have no custom panels: no copy per tick
        for (Map.Entry<PanelSlot, Slotted> e : new EnumMap<>(panels).entrySet()) {
            if (isLive(e.getKey(), e.getValue())) action.accept(e.getKey(), e.getValue());
        }
    }

    private static final class Slotted {
        final PanelInstance panel;
        int lazyCounter = 0; // 0 → first lazyTick on the first tick

        Slotted(PanelInstance panel) {
            this.panel = panel;
        }
    }
}
