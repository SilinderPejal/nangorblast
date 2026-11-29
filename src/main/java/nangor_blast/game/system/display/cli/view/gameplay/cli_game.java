package nangor_blast.game.system.display.cli.view.gameplay;

import java.io.IOException;

import com.googlecode.lanterna.screen.Screen;

import nangor_blast.game.system.game_session;

public class cli_game {

    private final cli_map map_view;
    private final cli_player player_view;
    private final cli_life_ui life_view;
    private final cli_enemy enemy_view;
    private final cli_bomb bomb_view;
    private final cli_bomb_ui bomb_ui;
    private final cli_powerup powerup_view;
    private final cli_timer_ui timer_view;

    public cli_game() {
        map_view = new cli_map();
        player_view = new cli_player();
        life_view = new cli_life_ui();
        enemy_view = new cli_enemy();
        bomb_view = new cli_bomb();
        bomb_ui = new cli_bomb_ui();
        powerup_view = new cli_powerup();
        timer_view = new cli_timer_ui();
    }

    public void render(
        Screen screen,
        game_session session
    ) throws IOException {

        screen.clear();

        map_view.render(
            screen,
            session.get_current_map()
        );

        int start_x = map_view.get_start_x(
            screen,
            session.get_current_map()
        );

        int start_y = map_view.get_start_y(
            screen,
            session.get_current_map()
        );

        //power up
        powerup_view.render(
            screen,
            session.get_current_map(),
            start_x,
            start_y
        );

        //enemy
        enemy_view.render(
            screen,
            session,
            session.get_current_map(),
            start_x,
            start_y
        );

        //bomb and explosion
        bomb_view.render(
            screen,
            session,
            start_x,
            start_y
        );

        //player life
        life_view.render(
            screen,
            session.get_player(),
            session.get_current_map()
        );

        //player
        player_view.render(
            screen,
            session.get_player(),
            session.get_current_map()
        );

        bomb_ui.render(screen, session, start_x, start_y);
        timer_view.render(screen, session);

        int score_y = start_y + session.get_current_map().get_height();

        if (score_y >= 0 && score_y < screen.getTerminalSize().getRows()) {
            screen.newTextGraphics().putString(
                Math.max(0, start_x),
                score_y,
                "Score: " + session.get_score_tracker().get_score()
            );
        }
        
        screen.refresh();
    }
}