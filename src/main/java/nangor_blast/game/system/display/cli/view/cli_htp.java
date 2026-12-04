
package nangor_blast.game.system.display.cli.view;

import java.io.IOException;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

public class cli_htp {

    public void render(Screen screen) throws IOException {

        screen.clear();

        TextGraphics graphics = screen.newTextGraphics();

        int width = screen.getTerminalSize().getColumns();
        int height = screen.getTerminalSize().getRows();

        int center_x = width / 2;
        int start_y = height / 2 - 9;

        graphics.setBackgroundColor(TextColor.ANSI.DEFAULT);

        String[] instructions = {
            "Hiyaaa, Mebel here :D!",
            "Uncle Frod told me to write the instruction for you,",
            "so if you feel lost make sure to read it alright?",
            "",
            "What to do",
            "Defeat all enemies and reach the exit before the timer runs out",
            "",
            "Control",
            "Arrow keys = navigate the main menu",
            "Enter = select",
            "Esc = return or pause",
            "ASWD = move around the map",
            "1 = change bomb type to normal bomb",
            "2 = change bomb type to pumped bomb",
            "3 = change bomb type to remote bomb",
            "Space = place bomb",
            "Q = detonate remote bomb",
            "",
            "Well that's all! Have a fun journey~"
        };

        for (int i = 0; i < instructions.length; i++) {

            String line = instructions[i];

            int x = center_x - line.length() / 2;
            int y = start_y + i;

            if (y < 0 || y >= height) {
                continue;
            }

            if (x < 0) {
                x = 0;
            }

            if (x + line.length() > width) {
                line = line.substring(
                    0,
                    Math.max(0, width - x)
                );
            }

            if (i == 4) {

                graphics.setForegroundColor(TextColor.ANSI.MAGENTA);

                graphics.putString(
                    x,
                    y,
                    line,
                    SGR.BOLD
                );

            } else if (i == 5) {

                graphics.setForegroundColor(TextColor.ANSI.WHITE);

                graphics.putString(
                    x,
                    y,
                    line,
                    SGR.BOLD
                );

            } else if (i == 7) {

                graphics.setForegroundColor(TextColor.ANSI.MAGENTA);

                graphics.putString(
                    x,
                    y,
                    line,
                    SGR.BOLD
                );

            } else if (i >= 8 && i <= 16) {

                int separator = line.indexOf("=");

                if (separator != -1) {

                    String control = line.substring(0, separator + 1);
                    String description = line.substring(separator + 1);

                    graphics.setForegroundColor(TextColor.ANSI.MAGENTA);

                    graphics.putString(
                        x,
                        y,
                        control,
                        SGR.BOLD
                    );

                    graphics.setForegroundColor(TextColor.ANSI.WHITE);

                    graphics.putString(
                        x + control.length(),
                        y,
                        description,
                        SGR.BOLD
                    );

                } else {

                    graphics.setForegroundColor(TextColor.ANSI.WHITE);

                    graphics.putString(
                        x,
                        y,
                        line,
                        SGR.BOLD
                    );
                }

            } else {

                graphics.setForegroundColor(TextColor.ANSI.WHITE);

                graphics.putString(
                    x,
                    y,
                    line,
                    SGR.BOLD
                );
            }
        }

        screen.refresh();
    }
}
