package com.nightskyeternity.switchboard.api;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public interface PanelInstance {
    PanelType getType();

    default void tick() {
    }

    default void save(CompoundTag tag, HolderLookup.Provider registries) {
    }

    default void load(CompoundTag tag, HolderLookup.Provider registries) {
    }
}