package com.nightskyeternity.switchboard;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

public final class Reporter {
    private Reporter() {
    }

    public static void reportBadData(@Nullable BlockEntity be, String problem) {
        String message = problem;

        if (be != null) {
            message += " at " + be.getBlockPos();
        }

        if (!FMLEnvironment.production) throw new IllegalStateException(message);
        CreateSwitchboard.LOGGER.error("{}, skipping", message);
    }
}
