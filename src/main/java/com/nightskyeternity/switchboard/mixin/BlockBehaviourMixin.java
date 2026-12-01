package com.nightskyeternity.switchboard.mixin;

import com.nightskyeternity.switchboard.api.SwitchboardPanelHolder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {

    @Inject(method = "getDrops", at = @At("HEAD"), cancellable = true)
    private void switchboard$suppressGaugeLoot(BlockState state, LootParams.Builder builder,
                                               CallbackInfoReturnable<List<ItemStack>> cir) {
        if (!AllBlocks.FACTORY_GAUGE.has(state))
            return;

        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof FactoryPanelBlockEntity fpbe
                && be instanceof SwitchboardPanelHolder holder
                && fpbe.activePanels() == 0
                && holder.switchboard$activePanels() > 0)
            cir.setReturnValue(List.of());
    }
}