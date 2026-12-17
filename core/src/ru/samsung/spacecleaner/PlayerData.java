package ru.samsung.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class PlayerData {
    private static final int MAX_RECORDS = 5;
    private final Preferences preferences = Gdx.app.getPreferences("space-cleaner");
    private final List<Integer> records = new ArrayList<>();

    PlayerData() {
        for (int i = 0; i < MAX_RECORDS; i++) {
            int value = preferences.getInteger("record." + i, -1);
            if (value >= 0) records.add(value);
        }
        Collections.sort(records, Collections.reverseOrder());
    }

    boolean music() {
        return preferences.getBoolean("music", true);
    }

    boolean sound() {
        return preferences.getBoolean("sound", true);
    }

    void toggleMusic() {
        preferences.putBoolean("music", !music()).flush();
    }

    void toggleSound() {
        preferences.putBoolean("sound", !sound()).flush();
    }

    List<Integer> records() {
        return Collections.unmodifiableList(records);
    }

    void addScore(int score) {
        records.add(score);
        Collections.sort(records, Collections.reverseOrder());
        if (records.size() > MAX_RECORDS) records.remove(MAX_RECORDS);
        saveRecords();
    }

    void clearRecords() {
        records.clear();
        saveRecords();
    }

    private void saveRecords() {
        for (int i = 0; i < MAX_RECORDS; i++) {
            if (i < records.size()) preferences.putInteger("record." + i, records.get(i));
            else preferences.remove("record." + i);
        }
        preferences.flush();
    }
}
