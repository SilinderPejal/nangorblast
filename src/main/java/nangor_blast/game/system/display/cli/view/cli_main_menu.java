
package nangor_blast.game.system.display.cli.view;

import java.io.IOException;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.system.menu.menu_state;
import nangor_blast.game.system.menu.main_menu;

public class cli_main_menu {

    public void render(
        Screen screen,
        menu_state menu_state
    ) throws IOException {

        screen.clear();

        TextGraphics graphics = screen.newTextGraphics();

        int width = screen.getTerminalSize().getColumns();
        int height = screen.getTerminalSize().getRows();

        int center_x = width / 2;

        // Logo
        String[] logo = {
            " /$$   /$$  /$$$$$$  /$$   /$$  /$$$$$$   /$$$$$$  /$$$$$$$ ",
            "| $$$ | $$ /$$__  $$| $$$ | $$ /$$__  $$ /$$__  $$| $$__  $$",
            "| $$$$| $$| $$  \\ $$| $$$$| $$| $$  \\__/| $$  \\ $$| $$  \\ $$",
            "| $$ $$ $$| $$$$$$$$| $$ $$ $$| $$ /$$$$| $$  | $$| $$$$$$$/",
            "| $$  $$$$| $$__  $$| $$  $$$$| $$|_  $$| $$  | $$| $$__  $$",
            "| $$\\  $$$| $$  | $$| $$\\  $$$| $$  \\ $$| $$  | $$| $$  \\ $$",
            "| $$ \\  $$| $$  | $$| $$ \\  $$|  $$$$$$/|  $$$$$$/| $$  | $$",
            "|__/  \\__/|__/  |__/|__/  \\__/ \\______/  \\______/ |__/  |__/",
            "",
            "",
            "",
            " /$$$$$$$  /$$        /$$$$$$   /$$$$$$  /$$$$$$$$ /$$      ",
            "| $$__  $$| $$       /$$__  $$ /$$__  $$|__  $$__/| $$      ",
            "| $$  \\ $$| $$      | $$  \\ $$| $$  \\__/   | $$   | $$      ",
            "| $$$$$$$ | $$      | $$$$$$$$|  $$$$$$    | $$   | $$      ",
            "| $$__  $$| $$      | $$__  $$ \\____  $$   | $$   |__/      ",
            "| $$  \\ $$| $$      | $$  | $$ /$$  \\ $$   | $$             ",
            "| $$$$$$$/| $$$$$$$$| $$  | $$|  $$$$$$/   | $$    /$$      ",
            "|_______/ |________/|__/  |__/ \\______/    |__/   |__/      ",
            "",
            "",
            ""
        };

        TextColor orange = new TextColor.RGB(230, 145, 70);
        TextColor faded_green = new TextColor.RGB(140, 170, 120);

        graphics.setBackgroundColor(TextColor.ANSI.DEFAULT);

        main_menu[] options = main_menu.values();

        int selected_index = menu_state.get_selected_index();

        int total_height = logo.length + options.length + 1;
        int start_y = Math.max(0, (height - total_height) / 2);

        // Render logo
        for (int i = 0; i < logo.length; i++) {

            String line = logo[i];

            int x = center_x - line.length() / 2;
            int y = start_y + i;

            if (y < 0 || y >= height) {
                continue;
            }

            if (x < 0) {
                x = 0;
            }

            for (int j = 0; j < line.length(); j++) {

                int char_x = x + j;

                if (char_x >= width) {
                    break;
                }

                char character = line.charAt(j);

                if (character == '$') {
                    graphics.setForegroundColor(faded_green);
                } else {
                    graphics.setForegroundColor(orange);
                }

                graphics.putString(
                    char_x,
                    y,
                    String.valueOf(character)
                );
            }
        }

        // Menu options
        int menu_start_y = start_y + logo.length + 1;

        for (int i = 0; i < options.length; i++) {

            String label = options[i].get_label();

            if (label.equalsIgnoreCase("START GAME")) {
                label = "Start";
            }

            int option_y = menu_start_y + i;

            int label_x = center_x - label.length() / 2;

            if (
                option_y < 0 ||
                option_y >= height ||
                label_x < 0 ||
                label_x + label.length() > width
            ) {
                continue;
            }

            if (i == selected_index) {

                graphics.setBackgroundColor(orange);
                graphics.setForegroundColor(TextColor.ANSI.WHITE);

                graphics.putString(
                    label_x,
                    option_y,
                    label,
                    SGR.BOLD
                );

                graphics.setBackgroundColor(TextColor.ANSI.DEFAULT);

            } else {

                graphics.setForegroundColor(TextColor.ANSI.WHITE);

                graphics.putString(
                    label_x,
                    option_y,
                    label
                );
            }
        }

        screen.refresh();
    }
}
