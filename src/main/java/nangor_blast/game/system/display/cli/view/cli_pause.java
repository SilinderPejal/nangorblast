package nangor_blast.game.system.display.cli.view;

import java.io.IOException;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.system.state.pause_state;
import nangor_blast.game.system.menu.pause_option;

public class cli_pause {

    public void render(
        Screen screen,
        pause_state pause_state
    ) throws IOException {

        screen.clear();

        TextGraphics graphics = screen.newTextGraphics();

        int width = screen.getTerminalSize().getColumns();
        int height = screen.getTerminalSize().getRows();

        int center_x = width / 2;
        int menu_start_y = height / 2 - 1;

        String title = pause_state.is_showing_instructions()
            ? "HOW TO PLAY"
            : "PAUSED";

        graphics.setForegroundColor(TextColor.ANSI.YELLOW);

        if (center_x - title.length() / 2 >= 0) {
            graphics.putString(
                center_x - title.length() / 2,
                menu_start_y - 4,
                title,
                SGR.BOLD
            );
        }

        if (pause_state.is_showing_instructions()) {

            String[] instructions = {
                "W / A / S / D  - Move",
                "SPACE / B       - Place Bomb",
                "1               - Normal Bomb",
                "2               - Pumped Bomb",
                "3               - Remote Bomb",
                "Q               - Detonate Remote Bombs",
                "ESC             - Return to Pause Menu"
            };

            graphics.setForegroundColor(TextColor.ANSI.WHITE);

            for (int i = 0; i < instructions.length; i++) {

                String line = instructions[i];
                int x = center_x - line.length() / 2;
                int y = menu_start_y + i;

                if (
                    x >= 0 &&
                    y >= 0 &&
                    x + line.length() <= width &&
                    y < height
                ) {
                    graphics.putString(x, y, line);
                }
            }

        } else {

            pause_option[] options = pause_option.values();

            for (int i = 0; i < options.length; i++) {

                String label = options[i].get_label();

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

                if (i == pause_state.get_selected_index()) {

                    graphics.setForegroundColor(TextColor.ANSI.YELLOW);

                    graphics.putString(
                        label_x,
                        option_y,
                        "> " + label + " <",
                        SGR.BOLD
                    );

                } else {

                    graphics.setForegroundColor(TextColor.ANSI.WHITE);

                    graphics.putString(
                        label_x,
                        option_y,
                        label
                    );
                }
            }
        }

        String controls = pause_state.is_showing_instructions()
            ? "ESC to return"
            : "UP / DOWN to navigate | ENTER to select";

        int controls_x = center_x - controls.length() / 2;
        int controls_y = height - 2;

        if (
            controls_y >= 0 &&
            controls_x >= 0 &&
            controls_x + controls.length() <= width
        ) {

            graphics.setForegroundColor(TextColor.ANSI.CYAN);

            graphics.putString(
                controls_x,
                controls_y,
                controls
            );
        }

        screen.refresh();
    }
}