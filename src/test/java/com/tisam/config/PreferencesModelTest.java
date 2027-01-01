package com.tisam.config;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Behaviour of the settings model behind the in-game config screen. The screen
 * must edit {@code preferences.json} semantics — never re-define them — so these
 * tests pin the field mapping, the reset result and the persisted JSON shape.
 */
class PreferencesModelTest {

    @Test
    void freshPreferencesShowReminders() {
        PreferencesModel model = new PreferencesModel(new PreferencesData(), () -> { });
        assertTrue(model.remindersEnabled());
    }

    @Test
    void disablingRemindersSetsPermanentlySkipped() {
        PreferencesData data = new PreferencesData();
        PreferencesModel model = new PreferencesModel(data, () -> { });

        model.setRemindersEnabled(false);

        assertTrue(data.permanentlySkipped);
        assertFalse(model.remindersEnabled());
    }

    @Test
    void enablingRemindersKeepsDecayCounters() {
        PreferencesData data = new PreferencesData();
        data.permanentlySkipped = true;
        data.reminderCount = 4;
        data.launchesSinceReminder = 2;
        PreferencesModel model = new PreferencesModel(data, () -> { });

        model.setRemindersEnabled(true);

        assertFalse(data.permanentlySkipped);
        // Re-enabling resumes the decay table instead of restarting it; only the
        // explicit reset action may zero these.
        assertEquals(4, data.reminderCount);
        assertEquals(2, data.launchesSinceReminder);
    }

    @Test
    void resetCountersRestoresFreshDecayState() {
        PreferencesData data = new PreferencesData();
        data.reminderCount = 6;
        data.launchesSinceReminder = 5;
        data.lastReminderDate = "2026-12-31";
        data.permanentlySkipped = true;
        PreferencesModel model = new PreferencesModel(data, () -> { });

        model.resetCounters();

        assertEquals(0, data.reminderCount);
        assertEquals(0, data.launchesSinceReminder);
        assertEquals("", data.lastReminderDate);
        // Reset is about the decay only — the skip flag is the toggle's business.
        assertTrue(data.permanentlySkipped);
    }

    @Test
    void saveDelegatesToPreferencesWriter() {
        AtomicInteger saves = new AtomicInteger();
        PreferencesModel model = new PreferencesModel(new PreferencesData(), saves::incrementAndGet);

        model.save();

        assertEquals(1, saves.get());
    }

    @Test
    void persistedJsonKeepsExistingKeys() {
        // The screen writes through ConfigManager, which serializes PreferencesData
        // with this exact Gson. The key set is the file format promised to players
        // and modpack authors, so it must not drift.
        String json = ModuleEntry.lenientGson().toJson(new PreferencesData());

        assertTrue(json.contains("\"permanently_skipped\": false"), json);
        assertTrue(json.contains("\"reminder_count\": 0"), json);
        assertTrue(json.contains("\"last_reminder_date\": \"\""), json);
        assertTrue(json.contains("\"launches_since_reminder\": 0"), json);
    }
}
