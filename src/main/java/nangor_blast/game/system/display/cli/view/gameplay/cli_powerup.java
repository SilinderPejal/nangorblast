
package nangor_blast.game.system.display.cli.view.gameplay;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.entities.power_up.bomb_up;
import nangor_blast.game.entities.power_up.fire_up;
import nangor_blast.game.entities.power_up.heart;
import nangor_blast.game.entities.power_up.remote_detonator;
import nangor_blast.game.entities.power_up.speed_up;
import nangor_blast.game.environment.game_map;

public class cli_powerup {

    public void render(
        Screen screen,
        game_map map,
        int start_x,
        int start_y
    ) {

        if (map == null) {
            return;
        }

        TextGraphics graphics = screen.newTextGraphics();

        for (int y = 0; y < map.get_height(); y++) {

            for (int x = 0; x < map.get_width(); x++) {

                var item = map.get_power_up_at(x, y).orElse(null);

                if (item == null || !item.is_active()) {
                    continue;
                }

                String symbol;

                if (item instanceof bomb_up) {
                    symbol = "+ ";
                } else if (item instanceof fire_up) {
                    symbol = "f ";
                } else if (item instanceof heart) {
                    symbol = "h ";
                } else if (item instanceof remote_detonator) {
                    symbol = "r ";
                } else if (item instanceof speed_up) {
                    symbol = "s ";
                } else {
                    continue;
                }

                graphics.setForegroundColor(
                    TextColor.ANSI.YELLOW
                );

                graphics.putString(
                    start_x + x * 2,
                    start_y + y,
                    symbol
                );
            }
        }
    }
}
