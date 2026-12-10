package com.nightskyeternity.switchboard.loot;

import com.mojang.serialization.MapCodec;
import com.nightskyeternity.switchboard.CreateSwitchboard;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class SwitchboardLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, CreateSwitchboard.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<RemoveFreeGaugeModifier>> REMOVE_FREE_GAUGE =
            LOOT_MODIFIERS.register("remove_free_gauge", () -> RemoveFreeGaugeModifier.CODEC);
}
