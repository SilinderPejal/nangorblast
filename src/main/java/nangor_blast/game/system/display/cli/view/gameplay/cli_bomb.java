
package nangor_blast.game.system.display.cli.view.gameplay;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.system.game_session;
import nangor_blast.game.entities.bomb.bomb;
import nangor_blast.game.entities.bomb.explosion;
import nangor_blast.game.entities.bomb.blast_tile;

public class cli_bomb {

    public void render(
        Screen screen,
        game_session session,
        int start_x,
        int start_y
    ) {

        TextGraphics graphics = screen.newTextGraphics();

        //render bomb
        for (bomb b : session.get_bomb_manager().get_bombs()) {

            graphics.setForegroundColor(
                new TextColor.RGB(100, 100, 100)
            );

            String symbol = switch (b.get_type()) {
                case normal -> "o ";
                case pumped -> "\u2738 ";
                case remote -> "R ";
            };

            graphics.putString(
                start_x + b.get_x() * 2,
                start_y + b.get_y(),
                symbol
            );
        }

        //render explosion
        for (explosion e : session.get_bomb_manager().get_explosions()) {

            graphics.setForegroundColor(
                TextColor.ANSI.YELLOW
            );

            for (blast_tile tile : e.get_area()) {

                graphics.putString(
                    start_x + tile.x() * 2,
                    start_y + tile.y(),
                    "* "
                );
            }
        }
    }
}
