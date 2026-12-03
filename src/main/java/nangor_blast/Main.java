package nangor_blast;

import java.io.IOException;

import nangor_blast.exception.cli_exception;
import nangor_blast.game.system.display.display_selector;
import nangor_blast.game.system.display.cli.cli_application;
import nangor_blast.game.system.display.gui.libgdx.gui_launcher;

public class Main {

    public static void main(String[] args) {

        try {

            String choice = display_selector.select();

            if (choice == null) {
                return;
            }

            switch (choice) {

                case "CLI":
                    launch_cli();
                    break;

                case "GUI":
                    gui_launcher.launch();
                    break;

                default:
                    break;
            }

        } catch (IOException e) {

            e.printStackTrace();
        }
    }

    private static void launch_cli() {

        cli_application application = new cli_application();

        try {

            application.start();

        } catch (cli_exception e) {

            e.printStackTrace();

        } finally {

            try {

                application.stop();

            } catch (cli_exception e) {

                e.printStackTrace();
            }
        }
    }
}
