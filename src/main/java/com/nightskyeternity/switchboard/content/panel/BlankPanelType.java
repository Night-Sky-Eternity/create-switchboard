package com.nightskyeternity.switchboard.content.panel;

import com.nightskyeternity.switchboard.api.PanelInstance;
import com.nightskyeternity.switchboard.api.PanelType;

public class BlankPanelType implements PanelType {

    @Override
    public PanelInstance createInstance() {
        return new BlankPanelInstance();
    }
}
