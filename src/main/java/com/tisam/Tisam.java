package com.tisam;

import com.tisam.client.TisamClientEvents;
import com.tisam.client.screen.TisamConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = TisamConstants.MOD_ID, dist = Dist.CLIENT)
public class Tisam {
    public Tisam(IEventBus modBus, ModContainer modContainer) {
        TisamConstants.LOG.info("[{}] TISAM initialized on client bus.", TisamConstants.MOD_ID);
        // Title-screen button + first prompt are driven by client events
        // (ScreenEvent.Init.Post → button, ClientTick → deferred prompt) registered in
        // TisamClientEvents.TitleEvents — no setup needed here.
        registerConfigScreen(modContainer);
    }

    /**
     * Adds the "Config" button to TISAM's entry in the mods list, backed by a YACL
     * screen.
     *
     * <p>YACL is compile-time only, so the check happens before the factory (and
     * therefore {@link TisamConfigScreen}, whose imports are all YACL classes) is
     * ever resolved: on an install without YACL the mod loads normally and simply
     * has no settings screen, instead of dying with {@code NoClassDefFoundError}.
     */
    private static void registerConfigScreen(ModContainer modContainer) {
        if (!ModList.get().isLoaded(TisamConstants.YACL_MOD_ID)) {
            TisamConstants.LOG.info("[tisam] {} not installed — in-game config screen unavailable",
                    TisamConstants.YACL_MOD_ID);
            return;
        }
        modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (container, parent) -> TisamConfigScreen.create(parent));
        TisamConstants.LOG.info("[tisam] {} detected — in-game config screen registered",
                TisamConstants.YACL_MOD_ID);
    }
}
