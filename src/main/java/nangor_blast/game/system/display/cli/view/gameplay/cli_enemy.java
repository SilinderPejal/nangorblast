
package nangor_blast.game.system.display.cli.view.gameplay;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.entities.enemy.enemy;
import nangor_blast.game.entities.enemy.boss_enemy;
import nangor_blast.game.entities.enemy.chase_enemy;
import nangor_blast.game.entities.enemy.patrol_enemy;
import nangor_blast.game.entities.enemy.hatchling;
import nangor_blast.game.system.game_session;
import nangor_blast.game.environment.game_map;

public class cli_enemy {

    public void render(
        Screen screen,
        game_session session,
        game_map map,
        int start_x,
        int start_y
    ) {

        if (session.get_enemy_manager() == null) {
            return;
        }

        TextGraphics graphics = screen.newTextGraphics();

        // Hilangkan marker spawn yang sudah tidak memiliki enemy hidup.
        for (int y = 0; y < map.get_height(); y++) {

            for (int x = 0; x < map.get_width(); x++) {

                char tile = map.get_tile_at(x, y);

                if (tile != 'E' && tile != 'B') {
                    continue;
                }

                enemy current_enemy =
                    session.get_enemy_manager().get_enemy_at(x, y);

                if (current_enemy == null) {

                    graphics.setForegroundColor(TextColor.ANSI.WHITE);

                    graphics.putString(
                        start_x + x * 2,
                        start_y + y,
                        ". "
                    );
                }
            }
        }

        for (
            enemy current_enemy :
            session.get_enemy_manager().get_active_enemies()
        ) {

            char symbol;
            TextColor color;

            if (current_enemy instanceof boss_enemy) {

                symbol = 'B';
                color = TextColor.ANSI.GREEN;

            } else if (current_enemy instanceof hatchling) {

                symbol = 'h';
                color = TextColor.ANSI.GREEN;

            } else if (current_enemy instanceof chase_enemy) {

                symbol = 'c';
                color = TextColor.ANSI.RED;

            } else if (current_enemy instanceof patrol_enemy) {

                symbol = 'p';
                color = TextColor.ANSI.RED;

            } else {

                symbol = 'e';
                color = TextColor.ANSI.RED;
            }

            graphics.setForegroundColor(color);

            graphics.putString(
                start_x + current_enemy.get_x() * 2,
                start_y + current_enemy.get_y(),
                symbol + " "
            );
        }
    }
}
