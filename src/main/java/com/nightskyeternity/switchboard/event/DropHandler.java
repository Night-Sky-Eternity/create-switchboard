package com.nightskyeternity.switchboard.event;

import com.nightskyeternity.switchboard.CreateSwitchboard;
import com.nightskyeternity.switchboard.api.SwitchboardPanelHolder;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import java.util.Iterator;

@EventBusSubscriber(modid = CreateSwitchboard.MODID)
public class DropHandler {

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!AllBlocks.FACTORY_GAUGE.has(event.getState())) return;

        BlockEntity be = event.getBlockEntity();
        if (!(be instanceof FactoryPanelBlockEntity fpbe)) return;

        if (!(fpbe instanceof SwitchboardPanelHolder holder)) return;

        int create = fpbe.activePanels();
        int custom = holder.switchboard$activePanels();

        StringBuilder drops = new StringBuilder();
        for (ItemEntity drop : event.getDrops()) {
            drops.append(drop.getItem()).append("; ");
        }
        CreateSwitchboard.LOGGER.info("Gauge broken: create={} switchboard={} drops=[{}]", create, custom, drops);

        if (!(create == 0 && custom > 0)) return;

        Iterator<ItemEntity> it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            if (AllBlocks.FACTORY_GAUGE.isIn(drop.getItem())) {
                it.remove();
                CreateSwitchboard.LOGGER.info("Removed one extra Factory Gauge from drops");
                break;
            }
        }

    }
}