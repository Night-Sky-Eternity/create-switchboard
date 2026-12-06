package com.nightskyeternity.switchboard.api;

import com.nightskyeternity.switchboard.panels.SwitchboardPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock;

import java.util.Collection;

public interface SwitchboardPanelHolder {

    Collection<SwitchboardPanelBehaviour> switchboard$panels();

    SwitchboardPanelBehaviour switchboard$panel(FactoryPanelBlock.PanelSlot slot);

    int switchboard$activePanels();

    void switchboard$invalidateShape();
}
