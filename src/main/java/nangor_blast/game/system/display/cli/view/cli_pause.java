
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

        TextColor orange = new TextColor.RGB(230, 145, 70);

        String title = "Pause";

        graphics.setForegroundColor(orange);

        int title_x = center_x - title.length() / 2;
        int title_y = menu_start_y - 4;

        if (
            title_x >= 0 &&
            title_y >= 0 &&
            title_x + title.length() <= width &&
            title_y < height
        ) {
            graphics.putString(
                title_x,
                title_y,
                title,
                SGR.BOLD
            );
        }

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
