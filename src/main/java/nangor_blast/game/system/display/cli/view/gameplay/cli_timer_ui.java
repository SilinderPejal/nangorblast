package nangor_blast.game.system.display.cli.view.gameplay;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.system.game_session;
import nangor_blast.game.environment.game_map;

public class cli_timer_ui {

    public void render(
        Screen screen,
        game_session session
    ) {

        int time = session.get_timer().get_remaining_time();

        String timer = "\u23F1\uFE0E" + time;

        game_map map = session.get_current_map();

        int start_y = (screen.getTerminalSize().getRows()
            - map.get_height()) / 2;

        int ui_y = start_y - 2;
        int timer_y = ui_y - 1;

        int x = (screen.getTerminalSize().getColumns()
            - timer.length()) / 2;

        TextGraphics graphics = screen.newTextGraphics();

        graphics.setForegroundColor(
            time <= 30
                ? TextColor.ANSI.RED
                : TextColor.ANSI.WHITE
        );

        graphics.putString(x, timer_y, timer);
    }
}