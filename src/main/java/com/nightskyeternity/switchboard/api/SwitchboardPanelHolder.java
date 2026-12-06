package com.nightskyeternity.switchboard.api;

import com.nightskyeternity.switchboard.panels.SwitchboardPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;

import java.util.Collection;

public interface SwitchboardPanelHolder {

    Collection<SwitchboardPanelBehaviour> switchboard$panels();

    SwitchboardPanelBehaviour switchboard$panel(PanelSlot slot);

    int switchboard$activePanels();

    void switchboard$invalidateShape();

    // TEMP : only until we have proper place/remouve hooks
    void switchboard$enablePanel(PanelSlot slot);
    void switchboard$disablePanel(PanelSlot slot);
}
