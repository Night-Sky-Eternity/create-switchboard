package com.nightskyeternity.switchboard;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

public final class Reporter {
    private Reporter() {
    }

    public static void report(@Nullable BlockEntity be, String problem) {
        report(be, problem, null);
    }

    public static void report(@Nullable BlockEntity be, String problem, @Nullable Throwable cause) {
        String message = be == null ? problem : problem + " at " + be.getBlockPos();

        if (!FMLEnvironment.production) {
            throw new IllegalStateException(message, cause);
        }

        CreateSwitchboard.LOGGER.error(message, cause);
    }
}
