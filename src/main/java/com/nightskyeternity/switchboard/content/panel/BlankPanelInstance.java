package com.nightskyeternity.switchboard.content.panel;

import com.nightskyeternity.switchboard.CreateSwitchboard;
import com.nightskyeternity.switchboard.api.PanelContext;
import com.nightskyeternity.switchboard.api.PanelInstance;
import com.nightskyeternity.switchboard.api.PanelType;

public class BlankPanelInstance implements PanelInstance {
    private static void log(String hook, PanelContext ctx) {
        CreateSwitchboard.LOGGER.info("[{}] {} {} {}", ctx.isClientSide() ? "C" : "S", hook, ctx.pos(), ctx.slot());
    }

    @Override
    public PanelType getType() {
        return SwitchboardPanelTypes.BLANK.get();
    }

    @Override
    public int lazyTickRate() {
        return 40;
    }

    @Override
    public void initialize(PanelContext ctx) {
        log("initialize", ctx);
    }

    @Override
    public void lazyTick(PanelContext ctx) {
        log("lazyTick", ctx);
    }

    @Override
    public void onAdded(PanelContext ctx) {
        log("onAdded", ctx);
    }

    @Override
    public void onRemoved(PanelContext ctx) {
        log("onRemoved", ctx);
    }

    @Override
    public void destroy(PanelContext ctx) {
        log("destroy", ctx);
    }

    @Override
    public void unload(PanelContext ctx) {
        log("unload", ctx);
    }
}
