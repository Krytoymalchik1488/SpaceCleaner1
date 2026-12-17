package ru.samsung.spacecleaner;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public final class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Space Cleaner");
        config.setWindowedMode(432, 768);
        config.useVsync(true);
        new Lwjgl3Application(new SpaceCleaner(), config);
    }
}
