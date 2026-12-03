
package nangor_blast.game.system.display;

import java.io.IOException;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

public class display_selector {

    private static final String[] options = {
        "CLI",
        "GUI"
    };

    private static final TextColor orange =
        new TextColor.RGB(255, 140, 0);

    public static String select() throws IOException {

        Terminal terminal =
            new DefaultTerminalFactory().createTerminal();

        Screen screen = new TerminalScreen(terminal);

        int selected_index = 0;

        try {

            screen.startScreen();
            screen.setCursorPosition(null);

            boolean running = true;

            while (running) {

                render(screen, selected_index);

                KeyStroke key = screen.pollInput();

                if (key != null) {

                    if (key.getKeyType() == KeyType.EOF) {
                        return null;
                    }

                    switch (key.getKeyType()) {

                        case ArrowUp:
                            selected_index =
                                (selected_index - 1 + options.length)
                                % options.length;
                            break;

                        case ArrowDown:
                            selected_index =
                                (selected_index + 1)
                                % options.length;
                            break;

                        case Enter:
                            return options[selected_index];

                        case Escape:
                            return null;

                        default:
                            break;
                    }
                }

                if (screen.doResizeIfNecessary() != null) {
                    render(screen, selected_index);
                }

                try {

                    Thread.sleep(16);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();
                    return null;
                }
            }

        } finally {

            try {

                screen.stopScreen();

            } finally {

                terminal.close();
            }
        }

        return null;
    }

    private static void render(
        Screen screen,
        int selected_index
    ) throws IOException {

        screen.clear();

        TerminalSize size = screen.getTerminalSize();

        int center_x = size.getColumns() / 2;
        int center_y = size.getRows() / 2;

        TextGraphics graphics = screen.newTextGraphics();

        graphics.setBackgroundColor(TextColor.ANSI.BLACK);
        graphics.setForegroundColor(TextColor.ANSI.WHITE);

        String title = "Choose Game Display";

        graphics.putString(
            Math.max(0, center_x - title.length() / 2),
            Math.max(0, center_y - 3),
            title
        );

        for (int i = 0; i < options.length; i++) {

            String option = options[i];

            int x = center_x - option.length() / 2;
            int y = center_y - 1 + i;

            if (i == selected_index) {

                graphics.setBackgroundColor(orange);
                graphics.setForegroundColor(TextColor.ANSI.BLACK);

                graphics.putString(
                    x,
                    y,
                    option,
                    SGR.BOLD
                );

            } else {

                graphics.setBackgroundColor(TextColor.ANSI.BLACK);
                graphics.setForegroundColor(TextColor.ANSI.WHITE);

                graphics.putString(
                    x,
                    y,
                    option
                );
            }
        }

        String instruction =
            "↑ / ↓ to Navigate || ENTER to Select";

        graphics.setBackgroundColor(TextColor.ANSI.BLACK);
        graphics.setForegroundColor(TextColor.ANSI.WHITE);

        graphics.putString(
            Math.max(0, center_x - instruction.length() / 2),
            size.getRows() - 1,
            instruction
        );

        screen.refresh();
    }
}
