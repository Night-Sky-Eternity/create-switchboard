package com.nightskyeternity.switchboard;

import com.mojang.logging.LogUtils;
import com.nightskyeternity.switchboard.content.panel.SwitchboardPanelTypes;
import com.nightskyeternity.switchboard.loot.SwitchboardLootModifiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod(CreateSwitchboard.MODID)
public class CreateSwitchboard {
    public static final String MODID = "create_switchboard";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateSwitchboard(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        SwitchboardLootModifiers.LOOT_MODIFIERS.register(modEventBus);
        SwitchboardPanelTypes.SWITCHBOARD_PANEL_TYPES.register(modEventBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}
