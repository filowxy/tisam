package com.tisam.config;

import java.util.Objects;

/**
 * Settings model behind TISAM's in-game config screen.
 *
 * <p>It only ever reads/writes the existing {@link PreferencesData} fields, so
 * {@code config/tisam/preferences.json} keeps its current keys, defaults and
 * meaning — the screen is a different way to edit the same file, not a second
 * config format. The modpack author's {@code modules.json} is deliberately out
 * of reach: those values describe the pack, not the player.
 *
 * <p>Kept free of YACL and NeoForge types so the behaviour below is unit-testable
 * without a game runtime; the screen supplies {@code saveAction}.
 */
public final class PreferencesModel {
    private final PreferencesData data;
    private final Runnable saveAction;

    public PreferencesModel(PreferencesData data, Runnable saveAction) {
        this.data = Objects.requireNonNull(data, "data");
        this.saveAction = Objects.requireNonNull(saveAction, "saveAction");
    }

    /**
     * {@code true} while TISAM may show prompts — the inverse of
     * {@code permanently_skipped}, which is the flag the reminder gate in
     * {@link com.tisam.client.TisamClientEvents} already reads.
     */
    public boolean remindersEnabled() {
        return !this.data.permanentlySkipped;
    }

    /**
     * Writes the inverse of {@link #remindersEnabled()} into {@code permanently_skipped}.
     *
     * <p>The decay fields are left alone on purpose: re-enabling reminders resumes
     * where the player left off instead of restarting the frequency table. Players
     * who want to be prompted immediately have the explicit
     * {@link #resetCounters() reset} action.
     */
    public void setRemindersEnabled(boolean enabled) {
        this.data.permanentlySkipped = !enabled;
    }

    /**
     * Restores the fresh-install decay state ({@code reminder_count},
     * {@code launches_since_reminder}, {@code last_reminder_date}), so the next
     * launch prompts again — the in-game equivalent of deleting
     * {@code preferences.json}, which is what the disclaimer text used to tell
     * players to do by hand.
     */
    public void resetCounters() {
        this.data.reminderCount = 0;
        this.data.launchesSinceReminder = 0;
        this.data.lastReminderDate = "";
    }

    /** Persists preferences through the same writer the rest of the mod uses. */
    public void save() {
        this.saveAction.run();
    }
}
