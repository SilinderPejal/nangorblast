package nangor_blast.game.entities.enemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import nangor_blast.game.entities.player.player;
import nangor_blast.game.environment.game_map;
import nangor_blast.game.system.bomb_manager;
import nangor_blast.game.system.audio.audio_manager;
import nangor_blast.game.system.audio.audio_bgm;
import nangor_blast.game.system.event.game_event;
import nangor_blast.game.system.event.game_event.event_type;
import nangor_blast.game.system.event.game_event_manager;

import nangor_blast.interfaces.blast_block;
import nangor_blast.interfaces.blast_world;

public class enemy_manager {

    private final game_map map;
    private final bomb_manager bomb_manager;
    private final player player;
    private final game_event_manager event_manager;

    private final blast_world enemy_world;

    private final List<enemy> enemies = new ArrayList<>();

    private static final long contact_damage_interval_nanos =
        1_500_000_000L;

    private long next_contact_damage_nanos;
    private long last_update_nanos;

    public enemy_manager(
        game_map map,
        bomb_manager bomb_manager,
        player player
    ) {
        this(map, bomb_manager, player, null);
    }

    public enemy_manager(
        game_map map,
        bomb_manager bomb_manager,
        player player,
        game_event_manager event_manager
    ) {

        this.map = map;
        this.bomb_manager = bomb_manager;
        this.player = player;
        this.event_manager = event_manager;

        next_contact_damage_nanos = 0;
        last_update_nanos = System.nanoTime();

        enemy_world = new blast_world() {

            @Override
            public boolean is_out_of_bounds(int x, int y) {
                return map.is_out_of_bounds(x, y);
            }

            @Override
            public boolean is_walkable(int x, int y) {

                if (!map.is_walkable(x, y)) {
                    return false;
                }

                if (bomb_manager.get_bomb_at(x, y) != null) {
                    return false;
                }

                return !is_enemy_at(x, y);
            }

            @Override
            public Optional<blast_block> get_block_at(
                int x,
                int y
            ) {
                return map.get_block_at(x, y);
            }
        };

        initialize_enemies();
    }

    private void initialize_enemies() {

        int normal_count = 0;

        for (int y = 0; y < map.get_height(); y++) {

            for (int x = 0; x < map.get_width(); x++) {

                char tile = map.get_tile_at(x, y);

                if (tile == 'E') {

                    List<int[]> route = create_route(x, y);

                    enemy spawned;

                    if (normal_count % 2 == 0) {

                        spawned = new patrol_enemy(
                            x,
                            y,
                            1.0,
                            route
                        );

                    } else {

                        spawned = new chase_enemy(
                            x,
                            y,
                            1.0,
                            route
                        );
                    }

                    add_enemy(spawned);
                    normal_count++;
                }

                if (tile == 'B') {
                    add_enemy(new mantis(x, y));
                }
            }
        }
    }

    private List<int[]> create_route(int x, int y) {

        List<int[]> route = new ArrayList<>();

        route.add(new int[] { x, y });

        int[][] directions = {
            { 1, 0 },
            { 0, 1 },
            { -1, 0 },
            { 0, -1 }
        };

        for (int[] direction : directions) {

            int nx = x + direction[0];
            int ny = y + direction[1];

            if (
                map.is_inside(nx, ny)
                && map.is_walkable(nx, ny)
            ) {

                route.add(
                    new int[] { nx, ny }
                );

                break;
            }
        }

        return route;
    }

    private void add_enemy(enemy new_enemy) {

        if (new_enemy == null) {
            return;
        }

        enemies.add(new_enemy);

        bomb_manager.add_target(new_enemy);
    }

    public void update() {

        long now = System.nanoTime();

        double delta_time =
            (now - last_update_nanos) / 1_000_000_000.0;

        last_update_nanos = now;

        delta_time = Math.min(delta_time, 0.25);

        update(delta_time);
    }

    public void update(double delta_time) {

        if (delta_time <= 0) {
            return;
        }

        List<enemy> pending_spawns = new ArrayList<>();

        for (enemy current_enemy : enemies) {

            if (!current_enemy.is_alive()) {
                continue;
            }

            if (current_enemy instanceof boss_enemy boss) {
                boss.set_event_manager(event_manager);
            }

            current_enemy.update(
                delta_time,
                enemy_world,
                player
            );

            if (current_enemy instanceof boss_enemy boss) {

                pending_spawns.addAll(
                    boss.drain_pending_spawns()
                );
            }
        }

        for (enemy spawned_enemy : pending_spawns) {
            add_enemy(spawned_enemy);
        }

        check_player_collision();

        check_boss_bgm();
    }

    private void check_boss_bgm() {

        boolean active_boss_exists = false;

        for (enemy current_enemy : enemies) {

            if (
                current_enemy instanceof boss_enemy boss
                && boss.is_alive()
                && boss.is_activated()
            ) {

                active_boss_exists = true;
                break;
            }
        }

        audio_manager audio = audio_manager.get_instance();

        if (
            !active_boss_exists
            && audio.get_current_bgm() == audio_bgm.boss
        ) {
            audio.play_bgm(audio_bgm.gameplay);
        }
    }

    private void check_player_collision() {

        if (
            player == null
            || !player.is_alive()
            || !player.is_active()
        ) {
            return;
        }

        for (enemy current_enemy : enemies) {

            if (
                current_enemy.is_alive()
                && current_enemy.get_x() == player.get_x()
                && current_enemy.get_y() == player.get_y()
            ) {

                long now = System.nanoTime();

                if (
                    now >= next_contact_damage_nanos
                    && player.can_be_damaged()
                ) {

                    player.take_damage(1);

                    if (event_manager != null) {

                        event_manager.notify_event(
                            new game_event(
                                event_type.player_damaged,
                                current_enemy,
                                player,
                                player.get_x(),
                                player.get_y(),
                                1
                            )
                        );
                    }

                    next_contact_damage_nanos =
                        now + contact_damage_interval_nanos;
                }

                return;
            }
        }
    }

    public boolean is_enemy_at(int x, int y) {

        for (enemy current_enemy : enemies) {

            if (
                current_enemy.is_alive()
                && current_enemy.get_x() == x
                && current_enemy.get_y() == y
            ) {
                return true;
            }
        }

        return false;
    }

    public enemy get_enemy_at(int x, int y) {

        for (enemy current_enemy : enemies) {

            if (
                current_enemy.is_alive()
                && current_enemy.get_x() == x
                && current_enemy.get_y() == y
            ) {
                return current_enemy;
            }
        }

        return null;
    }

    public List<enemy> get_enemies() {
        return enemies;
    }

    public List<enemy> get_active_enemies() {

        List<enemy> active_enemies = new ArrayList<>();

        for (enemy current_enemy : enemies) {

            if (current_enemy.is_alive()) {
                active_enemies.add(current_enemy);
            }
        }

        return active_enemies;
    }

    public boolean are_all_enemies_defeated() {

        for (enemy current_enemy : enemies) {

            if (current_enemy.is_alive()) {
                return false;
            }
        }

        return true;
    }
}
