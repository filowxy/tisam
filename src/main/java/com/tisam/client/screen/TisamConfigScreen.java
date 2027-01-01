package com.tisam.client.screen;

import com.tisam.TisamConstants;
import com.tisam.config.ConfigManager;
import com.tisam.config.PreferencesModel;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.LabelOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * TISAM's in-game settings screen, built with Yet Another Config Lib.
 *
 * <p><b>Soft dependency:</b> YACL is compiled against only ({@code compileOnly});
 * players install it themselves. Every class here imports {@code dev.isxander.yacl3.*},
 * so this class is only ever loaded after the runtime {@code ModList} check in
 * {@link com.tisam.Tisam} has confirmed {@code yet_another_config_lib_v3} is present.
 * Do not reference it from mod-load-time code.
 *
 * <p>The screen edits {@link com.tisam.config.PreferencesData} through
 * {@link PreferencesModel}; the modpack author's {@code modules.json} is left
 * untouched so a player cannot rewrite the pack's recommendation list by accident.
 */
public final class TisamConfigScreen {
    private TisamConfigScreen() {}

    /**
     * Builds a fresh YACL screen parented to {@code parent}. YACL binds one screen
     * per generated instance, so callers must build a new one every time.
     */
    public static Screen create(Screen parent) {
        // Same PreferencesData instance the reminder gate reads, so a toggle takes
        // effect on the next title-screen pass instead of after a restart.
        PreferencesModel model = new PreferencesModel(
                ConfigManager.get().getPreferences(),
                ConfigManager.get()::savePreferences);

        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("tisam.config.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("tisam.config.category.reminders"))
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("tisam.config.reminders_enabled"))
                                .description(OptionDescription.of(
                                        Component.translatable("tisam.config.reminders_enabled.desc")))
                                .binding(true, model::remindersEnabled, model::setRemindersEnabled)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .option(ButtonOption.createBuilder()
                                .name(Component.translatable("tisam.config.reset_counters"))
                                .description(OptionDescription.of(
                                        Component.translatable("tisam.config.reset_counters.desc")))
                                .text(Component.translatable("tisam.config.reset_counters.button"))
                                // Actions in YACL run on click, outside the save flow, so
                                // this one writes the file itself — a reset the player then
                                // cancels would otherwise leave memory and disk disagreeing.
                                .action((screen, option) -> {
                                    model.resetCounters();
                                    model.save();
                                    TisamConstants.LOG.info("[tisam] Reminder counters reset from config screen");
                                })
                                .build())
                        .option(LabelOption.create(Component.translatable("tisam.config.storage_hint")))
                        .build())
                // YACL applies every pending option value first, then runs this — the
                // single place where the screen persists preferences.json.
                .save(model::save)
                .build()
                .generateScreen(parent);
    }
}
