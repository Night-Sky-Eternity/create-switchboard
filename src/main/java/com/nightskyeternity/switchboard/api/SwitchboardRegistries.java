package com.nightskyeternity.switchboard.api;

import com.nightskyeternity.switchboard.CreateSwitchboard;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

@EventBusSubscriber(modid = CreateSwitchboard.MODID)
public class SwitchboardRegistries {
    public static final ResourceLocation PANEL_TYPE_ID = ResourceLocation.fromNamespaceAndPath(CreateSwitchboard.MODID, "panel_type");
    public static final ResourceKey<Registry<PanelType>> PANEL_TYPE_KEY = ResourceKey.createRegistryKey(PANEL_TYPE_ID);

    public static final Registry<PanelType> PANEL_TYPES = new RegistryBuilder<>(PANEL_TYPE_KEY).sync(true).create();

    @SubscribeEvent
    public static void onNewRegistry(NewRegistryEvent event) {
        event.register(PANEL_TYPES);
    }
}

/*
 Example usage (didn't want to put it in that class, since it's content, not api work) :
 ```java
 public static final DeferredRegister<PanelType> OWN_PANEL_TYPES =
         DeferredRegister.create(PANEL_TYPE_KEY, CreateSwitchboard.MODID);

 public static final DeferredHolder<PanelType, PanelType> BLANK =
         OWN_PANEL_TYPES.register("blank", () -> new BlankPanelType());
 ```
*/
