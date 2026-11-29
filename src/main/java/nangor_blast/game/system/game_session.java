
package nangor_blast.game.system;

import nangor_blast.game.environment.game_map;
import nangor_blast.game.entities.player.player;
import nangor_blast.game.entities.player.player1;
import nangor_blast.game.entities.player.player_respawn;
import nangor_blast.game.entities.enemy.enemy_manager;
import nangor_blast.game.system.event.game_event;
import nangor_blast.game.system.event.game_event.event_type;
import nangor_blast.game.system.event.game_event_manager;
import nangor_blast.interfaces.game_state.game_state_type;
import nangor_blast.game.entities.power_up.remote_detonator;
import nangor_blast.game.entities.block.destructible_block;
import nangor_blast.game.entities.power_up.power_up_drop;
import nangor_blast.game.entities.enemy.enemy;

public class game_session {

    private game_map current_map;
    private player player;
    private game_state_type game_state;
    private final score_tracker score = new score_tracker();

    private final game_event_manager event_manager;
    private final game_timer timer;

    private bomb_manager bomb_manager;
    private player_respawn player_respawn;
    private enemy_manager enemy_manager;

    public game_session() {

        current_map = null;
        player = null;
        game_state = null;

        event_manager = new game_event_manager();
        timer = new game_timer();

        event_manager.add_listener(event -> {
            if (event.get_type() == event_type.block_destroyed
                    && event.get_target() instanceof destructible_block
                    && current_map != null) {

                power_up_drop.try_spawn(
                    current_map,
                    event.get_x(),
                    event.get_y()
                );
            }
        });

        event_manager.add_listener(event -> {
            if (event.get_type() == event_type.entity_damaged
                    && event.get_target() instanceof enemy defeated
                    && !defeated.is_alive()) {
                score.add_enemy_score(defeated.get_score_value());
            }
        });
        
        bomb_manager = null;
        player_respawn = null;
        enemy_manager = null;
    }

    public boolean initialize() {
        return initialize(false);
    }

    private boolean initialize(boolean restarted) {

        current_map = null;
        player = null;
        game_state = null;

        bomb_manager = null;
        player_respawn = null;
        enemy_manager = null;

        timer.reset();
        score.reset();

        current_map = new game_map();

        if (!validate_map()) {

            event_manager.notify_event(
                new game_event(
                    event_type.map_validation_failed,
                    current_map,
                    null,
                    -1,
                    -1,
                    0
                )
            );

            current_map = null;
            return false;
        }

        player = new player1(
            current_map.get_spawn_x(),
            current_map.get_spawn_y()
        );

        current_map.place_power_up(
            new remote_detonator(2, 1)
        );

        bomb_manager = new bomb_manager(
            current_map,
            event_manager
        );

        bomb_manager.add_target(player);

        enemy_manager = new enemy_manager(
            current_map,
            bomb_manager,
            player
        );

        player_respawn = new player_respawn(
            current_map,
            bomb_manager,
            event_manager
        );

        player_respawn.add_player(player);

        game_state = game_state_type.playing;

        timer.start();

        event_manager.notify_event(
            new game_event(
                event_type.map_initialized,
                current_map,
                null,
                -1,
                -1,
                0
            )
        );

        event_manager.notify_event(
            new game_event(
                restarted
                    ? event_type.game_restarted
                    : event_type.game_started,
                this,
                player,
                player.get_x(),
                player.get_y(),
                0
            )
        );

        return true;
    }

    public void update(double delta_time) {

        if (game_state != game_state_type.playing) {
            return;
        }

        // Game over karena waktu habis.
        if (timer.is_time_up()) {
            game_over();
            return;
        }

        if (bomb_manager != null) {
            bomb_manager.update(delta_time);
        }

        if (enemy_manager != null) {
            enemy_manager.update(delta_time);
        }

        if (player_respawn != null) {
            player_respawn.update();
        }

        if (player != null) {
            player.update_invulnerability();

            // Game over jika player kehabisan nyawa.
            if (!player.is_alive()) {
                game_over();
            }
        }
    }

    private void game_over() {

        if (game_state != game_state_type.playing) {
            return;
        }

        game_state = game_state_type.lose;
        timer.stop();

        event_manager.notify_event(
            new game_event(
                event_type.game_over,
                this,
                player,
                player != null ? player.get_x() : -1,
                player != null ? player.get_y() : -1,
                0
            )
        );
    }

    public boolean validate_map() {

        if (current_map == null) {
            return false;
        }

        if (
            current_map.get_width() != 14 ||
            current_map.get_height() != 10
        ) {
            return false;
        }

        if (!current_map.is_inside(
            current_map.get_spawn_x(),
            current_map.get_spawn_y()
        )) {
            return false;
        }

        if (!current_map.is_walkable(
            current_map.get_spawn_x(),
            current_map.get_spawn_y()
        )) {
            return false;
        }

        if (!current_map.is_inside(
            current_map.get_exit_x(),
            current_map.get_exit_y()
        )) {
            return false;
        }

        if (!current_map.is_walkable(
            current_map.get_exit_x(),
            current_map.get_exit_y()
        )) {
            return false;
        }

        return true;
    }

    public boolean restart() {
        return initialize(true);
    }

    public score_tracker get_score_tracker() {
        return score;
    }
    
    public game_map get_current_map() {
        return current_map;
    }

    public player get_player() {
        return player;
    }

    public game_state_type get_game_state() {
        return game_state;
    }

    public void set_game_state(game_state_type game_state) {
        this.game_state = game_state;

        if (game_state != game_state_type.playing) {
            timer.stop();
        }
    }

    public bomb_manager get_bomb_manager() {
        return bomb_manager;
    }

    public player_respawn get_player_respawn() {
        return player_respawn;
    }

    public enemy_manager get_enemy_manager() {
        return enemy_manager;
    }

    public game_event_manager get_event_manager() {
        return event_manager;
    }

    public game_timer get_timer() {
        return timer;
    }
}
