package com.nightskyeternity.switchboard.content.gauge;

import com.nightskyeternity.switchboard.api.PanelInstance;
import com.nightskyeternity.switchboard.api.PanelType;

public class BlankPanelInstance implements PanelInstance {
    @Override
    public PanelType getType() {
        return SwitchboardPanelTypes.BLANK.get();
    }
}