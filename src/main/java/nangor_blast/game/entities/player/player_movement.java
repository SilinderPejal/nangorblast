package nangor_blast.game.entities.player;

import nangor_blast.game.environment.game_map;
import nangor_blast.game.environment.ice_tile;
import nangor_blast.game.entities.enemy.enemy_manager;
import nangor_blast.game.system.bomb_manager;
import nangor_blast.game.system.event.game_event;
import nangor_blast.game.system.event.game_event.event_type;
import nangor_blast.game.system.event.game_event_manager;

public class player_movement {

    private static final long base_move_interval_nanos = 200_000_000L;

    private final game_map map;
    private final ice_tile ice;

    private final bomb_manager bomb_manager;
    private final game_event_manager event_manager;
    private final enemy_manager enemy_manager;

    private long next_move_nanos = System.nanoTime();

    private int facing_dx = 0;
    private int facing_dy = -1;

    public player_movement(game_map map) {
        this(map, null, null, null);
    }

    public player_movement(
        game_map map,
        bomb_manager bomb_manager,
        game_event_manager event_manager
    ) {
        this(map, bomb_manager, event_manager, null);
    }

    public player_movement(
        game_map map,
        bomb_manager bomb_manager,
        game_event_manager event_manager,
        enemy_manager enemy_manager
    ) {
        this.map = map;
        this.bomb_manager = bomb_manager;
        this.event_manager = event_manager;
        this.enemy_manager = enemy_manager;

        this.ice = new ice_tile(map);
    }

    private boolean can_move_to(int x, int y) {

        if (!map.is_walkable(x, y)) {
            return false;
        }

        if (
            bomb_manager != null &&
            bomb_manager.get_bomb_at(x, y) != null
        ) {
            return false;
        }

        if (
            enemy_manager != null &&
            enemy_manager.is_enemy_at(x, y)
        ) {
            return false;
        }

        return true;
    }

    private void notify_event(
        event_type type,
        player player,
        int value
    ) {

        if (event_manager == null) {
            return;
        }

        event_manager.notify_event(
            new game_event(
                type,
                player,
                null,
                player.get_x(),
                player.get_y(),
                value
            )
        );
    }

    private void notify_wall_hit(player player, int x, int y) {

        if (event_manager == null || !map.is_inside(x, y)) {
            return;
        }

        char tile = map.get_tile_at(x, y);

        if (tile == '#' || tile == 'D') {
            notify_event(event_type.wall_hit, player, 0);
        }
    }

    private void collect_power_up(player player) {

        boolean has_power_up = map.get_power_up_at(
            player.get_x(),
            player.get_y()
        ).isPresent();

        if (!has_power_up) {
            return;
        }

        map.collect_power_up(player);

        boolean still_has_power_up = map.get_power_up_at(
            player.get_x(),
            player.get_y()
        ).isPresent();

        if (!still_has_power_up) {
            notify_event(event_type.power_up_collected, player, 0);
        }
    }

    public boolean move_player(player player, int dx, int dy) {

        if (player == null || !player.is_alive() || !player.is_active()) {
            return false;
        }

        if (Math.abs(dx) + Math.abs(dy) != 1) {
            return false;
        }

        facing_dx = dx;
        facing_dy = dy;

        long now = System.nanoTime();

        if (now - next_move_nanos < 0) {
            return false;
        }

        int new_x = player.get_x() + dx;
        int new_y = player.get_y() + dy;

        if (!can_move_to(new_x, new_y)) {
            notify_wall_hit(player, new_x, new_y);
            return false;
        }

        player.set_position(new_x, new_y);
        collect_power_up(player);

        boolean sliding = false;

        while (ice.is_on_ice(player.get_x(), player.get_y())) {

            int next_x = player.get_x() + dx;
            int next_y = player.get_y() + dy;

            if (!can_move_to(next_x, next_y)) {
                notify_wall_hit(player, next_x, next_y);
                break;
            }

            sliding = true;

            player.set_position(next_x, next_y);
            collect_power_up(player);
        }

        if (sliding) {
            notify_event(event_type.ice_slide, player, 0);
        }

        next_move_nanos = now + (long) (
            base_move_interval_nanos / player.get_speed()
        );

        notify_event(event_type.player_moved, player, 0);

        return true;
    }

    public boolean kick_bomb(player player) {

        if (
            player == null ||
            bomb_manager == null ||
            facing_dx == 0 && facing_dy == 0
        ) {
            return false;
        }

        return bomb_manager.kick_bomb(
            player,
            facing_dx,
            facing_dy
        );
    }
}
