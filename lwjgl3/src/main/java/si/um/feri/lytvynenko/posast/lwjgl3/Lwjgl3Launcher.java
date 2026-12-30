package si.um.feri.lytvynenko.posast.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

import si.um.feri.lytvynenko.posast.PosastGame;

public class Lwjgl3Launcher {

    public static void main(String[] args) {
        // na macOS in Windows je vcasih treba ponovno zagnati JVM
        if (StartupHelper.startNewJvmIfRequired()) return;

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Zelatinasta posast");
        config.setWindowedMode(1280, 720);
        config.setBackBufferConfig(8, 8, 8, 8, 16, 0, 4); // 4x glajenje robov
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new PosastGame(), config);
    }
}
