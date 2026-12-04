
package nangor_blast.game.system.display.gui.libgdx.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import java.util.HashMap;
import java.util.Map;

import nangor_blast.game.system.audio.audio_bgm;
import nangor_blast.game.system.audio.audio_manager;
import nangor_blast.game.environment.game_map;
import nangor_blast.game.entities.bomb.bomb;
import nangor_blast.game.entities.bomb.bomb_type;
import nangor_blast.game.entities.bomb.explosion;
import nangor_blast.game.entities.bomb.blast_tile;
import nangor_blast.game.entities.enemy.enemy;
import nangor_blast.game.entities.enemy.boss_enemy;
import nangor_blast.game.entities.enemy.chase_enemy;
import nangor_blast.game.entities.enemy.patrol_enemy;
import nangor_blast.game.entities.enemy.hatchling;
import nangor_blast.game.entities.player.player;
import nangor_blast.game.entities.player.player_movement;
import nangor_blast.game.entities.power_up.power_up;
import nangor_blast.game.system.game_session;
import nangor_blast.game.system.display.gui.libgdx.nangor_blast_game;
import nangor_blast.interfaces.game_state.game_state_type;

public class gui_gameplay extends ScreenAdapter {

    private static final float TILE_SIZE = 56f;
    private static final float MAP_WIDTH = 14 * TILE_SIZE;
    private static final float MAP_HEIGHT = 10 * TILE_SIZE;

    private final SpriteBatch batch;
    private final ExtendViewport viewport;
    private final game_session session;
    private final player_movement movement;
    private final BitmapFont font = new BitmapFont();
    private final GlyphLayout layout = new GlyphLayout();

    private final Map<String, Texture> textures = new HashMap<>();

    private float map_start_x;
    private float map_start_y;
    private float animation_time;

    private String player_direction = "down";

    private boolean paused;
    private boolean game_finished;
    private boolean game_won;
    private boolean disposed;

    public gui_gameplay(SpriteBatch batch, ExtendViewport viewport) {

        this.batch = batch;
        this.viewport = viewport;

        session = new game_session();

        if (!session.initialize()) {
            throw new IllegalStateException("Map initialization failed.");
        }

        movement = new player_movement(
            session.get_current_map(),
            session.get_bomb_manager(),
            session.get_event_manager(),
            session.get_enemy_manager()
        );

        load_textures();
        set_input();
    }

    @Override
    public void show() {
        audio_manager.get_instance().play_bgm(audio_bgm.gameplay);
    }

    private void load_textures() {

        load("floor", "images/tiles/floor.png");
        load("wall", "images/tiles/wall.png");

        load("wall_horizontal", "images/tiles/wall_horizontal.png");
        load("wall_vertical", "images/tiles/wall_vertical.png");

        load("wall_corner_tl", "images/tiles/wall_corner_tl.png");
        load("wall_corner_tr", "images/tiles/wall_corner_tr.png");
        load("wall_corner_bl", "images/tiles/wall_corner_bl.png");
        load("wall_corner_br", "images/tiles/wall_corner_br.png");

        load("wall_t_up", "images/tiles/wall_t_up.png");
        load("wall_t_down", "images/tiles/wall_t_down.png");
        load("wall_t_left", "images/tiles/wall_t_left.png");
        load("wall_t_right", "images/tiles/wall_t_right.png");

        load("wall_cross", "images/tiles/wall_cross.png");

        load("wall_end_up", "images/tiles/wall_end_up.png");
        load("wall_end_down", "images/tiles/wall_end_down.png");
        load("wall_end_left", "images/tiles/wall_end_left.png");
        load("wall_end_right", "images/tiles/wall_end_right.png");

        load("ice", "images/tiles/ice.png");
        load("exit", "images/tiles/exit.png");
        load("destructible_wall", "images/tiles/destructible_wall.png");

        for (String direction : new String[] {
            "down", "up", "left", "right"
        }) {
            for (int frame = 0; frame < 4; frame++) {
                load(
                    "player_" + direction + "_" + frame,
                    "images/player/player_" + direction + "_" + frame + ".png"
                );
            }
        }

        load("boss", "images/enemies/boss.png");
        load("patrol", "images/enemies/patrol.png");
        load("chase", "images/enemies/chase.png");
        load("hatchling", "images/enemies/hatchling.png");

        load("bomb_normal", "images/bombs/bomb_normal.png");
        load("bomb_pumped", "images/bombs/bomb_pumped.png");
        load("bomb_remote", "images/bombs/bomb_remote.png");

        load("power_bomb_up", "images/powerups/bomb_up.png");
        load("power_fire_up", "images/powerups/fire_up.png");
        load("power_speed_up", "images/powerups/speed_up.png");
        load("power_remote", "images/powerups/remote_detonator.png");
        load("power_heart", "images/powerups/heart.png");

        for (int i = 0; i < 8; i++) {
            load(
                "explosion_" + i,
                "images/explosion/explosion_" + i + ".png"
            );
        }
    }

    private void load(String key, String path) {

        if (Gdx.files.internal(path).exists()) {
            textures.put(key, new Texture(Gdx.files.internal(path)));
        }
    }

    private void set_input() {

        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean keyDown(int keycode) {

                if (game_finished) {

                    if (keycode == Input.Keys.ENTER) {
                        return_to_main_menu();
                    }

                    return true;
                }

                if (keycode == Input.Keys.ESCAPE) {
                    paused = !paused;
                    return true;
                }

                if (paused) {

                    if (
                        keycode == Input.Keys.ENTER ||
                        keycode == Input.Keys.SPACE
                    ) {
                        paused = false;
                    }

                    return true;
                }

                player p = session.get_player();

                switch (keycode) {

                    case Input.Keys.W:
                    case Input.Keys.UP:
                        player_direction = "up";
                        movement.move_player(p, 0, -1);
                        return true;

                    case Input.Keys.S:
                    case Input.Keys.DOWN:
                        player_direction = "down";
                        movement.move_player(p, 0, 1);
                        return true;

                    case Input.Keys.A:
                    case Input.Keys.LEFT:
                        player_direction = "left";
                        movement.move_player(p, -1, 0);
                        return true;

                    case Input.Keys.D:
                    case Input.Keys.RIGHT:
                        player_direction = "right";
                        movement.move_player(p, 1, 0);
                        return true;

                    case Input.Keys.NUM_1:
                        session.get_bomb_manager().select_type(
                            p,
                            bomb_type.normal
                        );
                        return true;

                    case Input.Keys.NUM_2:
                        session.get_bomb_manager().select_type(
                            p,
                            bomb_type.pumped
                        );
                        return true;

                    case Input.Keys.NUM_3:
                        session.get_bomb_manager().select_type(
                            p,
                            bomb_type.remote
                        );
                        return true;

                    case Input.Keys.B:
                    case Input.Keys.SPACE:
                        session.get_bomb_manager().place_selected(p);
                        return true;

                    case Input.Keys.Q:
                        session.get_bomb_manager().detonate_remote(p);
                        return true;

                    case Input.Keys.F:
                        movement.kick_bomb(p);
                        return true;
                }

                return false;
            }
        });
    }

    private void return_to_main_menu() {

        nangor_blast_game game =
            (nangor_blast_game) Gdx.app.getApplicationListener();

        game.setScreen(
            new gui_main_menu(
                game,
                batch,
                viewport
            )
        );
    }

    private void check_game_state() {

        game_state_type state = session.get_game_state();

        if (state == game_state_type.win) {
            game_finished = true;
            game_won = true;
            paused = false;
        } else if (state == game_state_type.lose) {
            game_finished = true;
            game_won = false;
            paused = false;
        }
    }

    @Override
    public void render(float delta) {

        if (disposed) {
            return;
        }

        if (game_finished) {
            render_end_screen();
            return;
        }

        if (!paused) {

            animation_time += delta;

            session.update(delta);

            check_game_state();
        }

        if (game_finished) {
            render_end_screen();
            return;
        }

        Gdx.gl.glClearColor(0.035f, 0.045f, 0.07f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        map_start_x = (viewport.getWorldWidth() - MAP_WIDTH) / 2f;

        map_start_y =
            (viewport.getWorldHeight() - MAP_HEIGHT) / 2f - 10f;

        batch.begin();

        render_map();
        render_powerups();
        render_bombs();
        render_enemies();
        render_player();
        render_hud();

        if (paused) {
            render_pause_text();
        }

        batch.end();
    }

    private void render_end_screen() {

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        batch.begin();

        font.setColor(Color.WHITE);

        String title = game_won ? "YOU WIN" : "YOU LOSE";

        layout.setText(font, title);

        font.draw(
            batch,
            title,
            (viewport.getWorldWidth() - layout.width) / 2f,
            viewport.getWorldHeight() / 2f + 35f
        );

        String instruction = "Press ENTER to return to Main Menu";

        layout.setText(font, instruction);

        font.draw(
            batch,
            instruction,
            (viewport.getWorldWidth() - layout.width) / 2f,
            viewport.getWorldHeight() / 2f - 25f
        );

        batch.end();
    }

    private void render_map() {

        game_map map = session.get_current_map();

        for (int y = 0; y < map.get_height(); y++) {
            for (int x = 0; x < map.get_width(); x++) {

                char tile = map.get_tile_at(x, y);

                String key = switch (tile) {
                    case '#' -> get_wall_texture(map, x, y);
                    case 'I' -> "ice";
                    case 'X', 'x' -> "exit";
                    case 'D' -> map.get_block_at(x, y).isPresent()
                        ? "destructible_wall"
                        : "floor";
                    default -> "floor";
                };

                draw(key, x, y);
            }
        }
    }

    private String get_wall_texture(game_map map, int x, int y) {

        boolean up = is_wall(map, x, y - 1);
        boolean down = is_wall(map, x, y + 1);
        boolean left = is_wall(map, x - 1, y);
        boolean right = is_wall(map, x + 1, y);

        int count =
            (up ? 1 : 0) +
            (down ? 1 : 0) +
            (left ? 1 : 0) +
            (right ? 1 : 0);

        if (count == 4) {
            return texture_or_fallback("wall_cross", "wall");
        }

        if (count == 3) {

            if (!up) {
                return texture_or_fallback("wall_t_up", "wall");
            }

            if (!down) {
                return texture_or_fallback("wall_t_down", "wall");
            }

            if (!left) {
                return texture_or_fallback("wall_t_left", "wall");
            }

            return texture_or_fallback("wall_t_right", "wall");
        }

        if (up && down && !left && !right) {
            return texture_or_fallback("wall_vertical", "wall");
        }

        if (left && right && !up && !down) {
            return texture_or_fallback("wall_horizontal", "wall");
        }

        if (up && right && !down && !left) {
            return texture_or_fallback("wall_corner_bl", "wall");
        }

        if (up && left && !down && !right) {
            return texture_or_fallback("wall_corner_br", "wall");
        }

        if (down && right && !up && !left) {
            return texture_or_fallback("wall_corner_tl", "wall");
        }

        if (down && left && !up && !right) {
            return texture_or_fallback("wall_corner_tr", "wall");
        }

        if (up && !down && !left && !right) {
            return texture_or_fallback("wall_end_up", "wall");
        }

        if (down && !up && !left && !right) {
            return texture_or_fallback("wall_end_down", "wall");
        }

        if (left && !up && !down && !right) {
            return texture_or_fallback("wall_end_left", "wall");
        }

        if (right && !up && !down && !left) {
            return texture_or_fallback("wall_end_right", "wall");
        }

        return "wall";
    }

    private boolean is_wall(game_map map, int x, int y) {

        return map.is_inside(x, y)
            && map.get_tile_at(x, y) == '#';
    }

    private String texture_or_fallback(
        String preferred,
        String fallback
    ) {

        return textures.containsKey(preferred)
            ? preferred
            : fallback;
    }

    private void render_powerups() {

        game_map map = session.get_current_map();

        for (int y = 0; y < map.get_height(); y++) {
            for (int x = 0; x < map.get_width(); x++) {

                power_up item = map.get_power_up_at(x, y).orElse(null);

                if (item == null || !item.is_active()) {
                    continue;
                }

                String key = switch (item.get_type()) {
                    case bomb_up -> "power_bomb_up";
                    case fire_up -> "power_fire_up";
                    case speed_up -> "power_speed_up";
                    case remote_detonator -> "power_remote";
                    case heart -> "power_heart";
                };

                draw(key, x, y);
            }
        }
    }

    private void render_bombs() {

        for (bomb b : session.get_bomb_manager().get_bombs()) {

            String key = switch (b.get_type()) {
                case normal -> "bomb_normal";
                case pumped -> "bomb_pumped";
                case remote -> "bomb_remote";
            };

            draw(key, b.get_x(), b.get_y());
        }

        for (explosion e : session.get_bomb_manager().get_explosions()) {

            int frame = (int) (animation_time * 16f) % 8;
            String key = "explosion_" + frame;

            for (blast_tile tile : e.get_area()) {
                draw(key, tile.x(), tile.y());
            }
        }
    }

    private void render_enemies() {

        for (enemy e : session.get_enemy_manager().get_active_enemies()) {

            String key;

            if (e instanceof boss_enemy) {
                key = "boss";
            } else if (e instanceof patrol_enemy) {
                key = "patrol";
            } else if (e instanceof chase_enemy) {
                key = "chase";
            } else if (e instanceof hatchling) {
                key = "hatchling";
            } else {
                key = "chase";
            }

            draw(key, e.get_x(), e.get_y());
        }
    }

    private void render_player() {

        player p = session.get_player();

        if (p == null || !p.is_active()) {
            return;
        }

        String key = "player_" + player_direction + "_0";

        draw(
            texture_or_fallback(key, "player_down_0"),
            p.get_x(),
            p.get_y()
        );
    }

    private void render_hud() {

        Color old = batch.getColor();

        batch.setColor(Color.WHITE);

        String hud =
            "LIVES: " + session.get_player().get_lives()
            + "     SCORE: " + session.get_score_tracker().get_score()
            + "     TIME: " + session.get_timer().get_remaining_time()
            + "     BOMB: 1 Normal | 2 Pumped | 3 Remote | B Place | Q Detonate";

        font.setColor(Color.WHITE);

        font.draw(
            batch,
            hud,
            18f,
            viewport.getWorldHeight() - 18f
        );

        batch.setColor(old);
    }

    private void render_pause_text() {

        font.setColor(Color.WHITE);

        String text = "PAUSED - Press ESC to resume";

        layout.setText(font, text);

        font.draw(
            batch,
            text,
            (viewport.getWorldWidth() - layout.width) / 2f,
            viewport.getWorldHeight() / 2f
        );
    }

    private void draw(String key, int tile_x, int tile_y) {

        Texture texture = textures.get(key);

        if (texture == null) {
            return;
        }

        batch.setColor(Color.WHITE);

        batch.draw(
            texture,
            map_start_x + tile_x * TILE_SIZE,
            map_start_y
                + (session.get_current_map().get_height() - 1 - tile_y)
                * TILE_SIZE,
            TILE_SIZE,
            TILE_SIZE
        );
    }

    @Override
    public void dispose() {

        if (disposed) {
            return;
        }

        disposed = true;

        for (Texture texture : textures.values()) {
            texture.dispose();
        }

        textures.clear();

        font.dispose();
    }
}
