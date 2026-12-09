package com.nightskyeternity.switchboard.content.panel;

import com.nightskyeternity.switchboard.CreateSwitchboard;
import com.nightskyeternity.switchboard.api.PanelType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.nightskyeternity.switchboard.api.SwitchboardRegistries.PANEL_TYPE_KEY;

public class SwitchboardPanelTypes {
    public static final DeferredRegister<PanelType> SWITCHBOARD_PANEL_TYPES =
            DeferredRegister.create(PANEL_TYPE_KEY, CreateSwitchboard.MODID);

    public static final DeferredHolder<PanelType, PanelType> BLANK =
            SWITCHBOARD_PANEL_TYPES.register("blank", BlankPanelType::new);

}
