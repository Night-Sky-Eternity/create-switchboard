package com.nightskyeternity.switchboard.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nightskyeternity.switchboard.panel.CustomPanelBehaviour;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

public class RemoveFreeGaugeModifier extends LootModifier {
    public static final MapCodec<RemoveFreeGaugeModifier> CODEC = RecordCodecBuilder.mapCodec(
            instance -> codecStart(instance).apply(instance, RemoveFreeGaugeModifier::new));

    public RemoveFreeGaugeModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(@NotNull ObjectArrayList<ItemStack> loot, LootContext context) {
        BlockEntity be = context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        if (!(be instanceof FactoryPanelBlockEntity fpbe)) return loot;

        CustomPanelBehaviour sidecar = fpbe.getBehaviour(CustomPanelBehaviour.TYPE);
        if (sidecar == null) return loot;

        int custom = sidecar.count();
        int vanilla = fpbe.activePanels() - custom;

        if (vanilla == 0 && custom > 0) {
            loot.removeIf(AllBlocks.FACTORY_GAUGE::isIn);
        }

        return loot;
    }

    @Override
    public @NotNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
