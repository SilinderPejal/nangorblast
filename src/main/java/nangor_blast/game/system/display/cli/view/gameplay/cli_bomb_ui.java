
package nangor_blast.game.system.display.cli.view.gameplay;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.system.game_session;

public class cli_bomb_ui {

    public void render(
        Screen screen,
        game_session session,
        int start_x,
        int start_y
    ) {

        if (session == null || session.get_player() == null) {
            return;
        }

        TextGraphics graphics = screen.newTextGraphics();

        int ui_x = start_x;
        int ui_y = start_y - 1;

        graphics.setForegroundColor(
            new TextColor.RGB(100, 100, 100)
        );

        int available_bombs = Math.max(
            0,
            session.get_player().get_bomb_capacity()
                - session.get_player().get_active_bombs()
        );

        String symbol = switch (
            session.get_bomb_manager().get_selected_type()
        ) {
            case normal -> "o ";
            case pumped -> "\u2738 ";
            case remote -> "R";
        };

        for (int i = 0; i < available_bombs; i++) {

            graphics.putString(
                ui_x + (i * 2),
                ui_y,
                symbol
            );
        }
    }
}
