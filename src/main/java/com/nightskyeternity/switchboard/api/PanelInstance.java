package com.nightskyeternity.switchboard.api;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/**
 * Lifecycle of one panel (both sides unless noted):
 * <p>
 * initialize → onAdded? → (tick | lazyTick)* → onRemoved? | destroy? → unload
 * <p>
 * - initialize: once. On the block entity's first tick, or on arrival if it already ticked.
 * - onAdded / onRemoved: only when the panel arrives / leaves while the block entity is live
 * (put/remove on the server, a sync packet adding/dropping the slot on the client).
 * Never for world load or chunk unload.
 * - destroy: block broken (server). Runs before the drops.
 * - unload: always last, and only if initialize ran. Cleanup goes here.
 */
public interface PanelInstance {
    PanelType getType();

    default void initialize(PanelContext ctx) {
    }

    default void tick(PanelContext ctx) {
    }

    default void lazyTick(PanelContext ctx) {
    }

    default void unload(PanelContext ctx) {
    }

    default void destroy(PanelContext ctx) {
    }

    default void onAdded(PanelContext ctx) {
    }

    default void onRemoved(PanelContext ctx) {
    }

    /**
     * Ticks between lazyTick calls. Re-read every time the counter resets,
     * so a panel may change it while running. Values below 1 count as 1.
     * The first lazyTick fires on the panel's first tick.
     */
    default int lazyTickRate() {
        return 10;
    }

    default void save(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
    }

    default void load(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
    }
}
