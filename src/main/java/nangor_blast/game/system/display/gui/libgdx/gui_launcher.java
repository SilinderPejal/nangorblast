
package nangor_blast.game.system.display.gui.libgdx;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class gui_launcher {

    public static void launch() {

        Lwjgl3ApplicationConfiguration config =
            new Lwjgl3ApplicationConfiguration();

        config.setTitle("Nangor Blast");
        config.setWindowedMode(960, 720);
        config.setForegroundFPS(60);
        config.setResizable(false);

        new Lwjgl3Application(
            new nangor_blast_game(),
            config
        );
    }

    public static void main(String[] args) {
        launch();
    }
}
