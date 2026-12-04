
package nangor_blast.game.system.display.gui.libgdx.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import nangor_blast.game.system.audio.audio_bgm;
import nangor_blast.game.system.audio.audio_manager;
import nangor_blast.game.system.display.gui.libgdx.nangor_blast_game;

public class gui_main_menu extends ScreenAdapter {

    private static final String BACKGROUND_PATH =
        "images/backgrounds/main_menu.png";

    private static final String HOW_TO_PLAY_BACKGROUND_PATH =
        "images/backgrounds/how_to_play.png";

    private static final float BUTTON_WIDTH = 320f;
    private static final float BUTTON_HEIGHT = 52f;
    private static final float BUTTON_SPACING = 58f;
    private static final float BUTTON_START_OFFSET = -100f;

    private static final float HIGHLIGHT_ALPHA = 0.4f;

    private static final float WINDOW_SIZE = 520f;
    private static final float WINDOW_BUTTON_WIDTH = 180f;
    private static final float WINDOW_BUTTON_HEIGHT = 48f;

    private final nangor_blast_game game;
    private final SpriteBatch batch;
    private final ShapeRenderer shape;
    private final BitmapFont font;
    private final ExtendViewport viewport;
    private final GlyphLayout layout;

    private Texture background;
    private Texture how_to_play_background;

    private final String[] options = {
        "START GAME",
        "HOW TO PLAY",
        "EXIT"
    };

    private final String[] instructions = {
        "Arrow Keys = Navigate the main menu",
        "Enter = Select",
        "Esc = Return or pause",
        "WASD = Move around the map",
        "1 = Change bomb type to normal bomb",
        "2 = Change bomb type to pumped bomb",
        "3 = Change bomb type to remote bomb",
        "B = Place bomb",
        "Q = Detonate remote bomb"
    };

    private int selected_index = 0;

    private String message = "";

    private boolean how_to_play_active = false;

    private final Vector3 mouse_position = new Vector3();

    public gui_main_menu(
        nangor_blast_game game,
        SpriteBatch batch,
        ExtendViewport viewport
    ) {

        this.game = game;
        this.batch = batch;
        this.viewport = viewport;

        this.shape = new ShapeRenderer();
        this.font = new BitmapFont();
        this.layout = new GlyphLayout();

        font.setColor(Color.WHITE);

        if (Gdx.files.internal(BACKGROUND_PATH).exists()) {
            background = new Texture(
                Gdx.files.internal(BACKGROUND_PATH)
            );
        }

        if (Gdx.files.internal(HOW_TO_PLAY_BACKGROUND_PATH).exists()) {
            how_to_play_background = new Texture(
                Gdx.files.internal(HOW_TO_PLAY_BACKGROUND_PATH)
            );
        }

        set_input();
    }

    @Override
    public void show() {
        audio_manager.get_instance().play_bgm(audio_bgm.menu);
    }

    private void set_input() {

        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean keyDown(int keycode) {

                if (how_to_play_active) {

                    if (
                        keycode == Input.Keys.ESCAPE ||
                        keycode == Input.Keys.BACKSPACE
                    ) {
                        close_how_to_play();
                    }

                    return true;
                }

                switch (keycode) {

                    case Input.Keys.UP:
                    case Input.Keys.W:
                        move_selection(-1);
                        return true;

                    case Input.Keys.DOWN:
                    case Input.Keys.S:
                        move_selection(1);
                        return true;

                    case Input.Keys.ENTER:
                    case Input.Keys.SPACE:
                        select_option();
                        return true;
                }

                return false;
            }

            @Override
            public boolean mouseMoved(int screen_x, int screen_y) {

                mouse_position.set(screen_x, screen_y, 0);
                viewport.unproject(mouse_position);

                if (!how_to_play_active) {
                    update_hover(
                        mouse_position.x,
                        mouse_position.y
                    );
                }

                return true;
            }

            @Override
            public boolean touchDown(
                int screen_x,
                int screen_y,
                int pointer,
                int button
            ) {

                mouse_position.set(screen_x, screen_y, 0);
                viewport.unproject(mouse_position);

                if (how_to_play_active) {

                    if (is_back_button(
                        mouse_position.x,
                        mouse_position.y
                    )) {
                        close_how_to_play();
                    }

                    return true;
                }

                int hovered_index = get_button_at(
                    mouse_position.x,
                    mouse_position.y
                );

                if (hovered_index != -1) {

                    selected_index = hovered_index;
                    select_option();

                    return true;
                }

                return false;
            }
        });
    }

    private void move_selection(int direction) {

        selected_index += direction;

        if (selected_index < 0) {
            selected_index = options.length - 1;
        }

        if (selected_index >= options.length) {
            selected_index = 0;
        }
    }

    private void update_hover(float x, float y) {

        int hovered_index = get_button_at(x, y);

        if (hovered_index != -1) {
            selected_index = hovered_index;
        }
    }

    private float get_button_start_y() {

        return viewport.getWorldHeight() / 2f
            + BUTTON_START_OFFSET;
    }

    private float get_button_y(int index) {

        return get_button_start_y()
            - index * BUTTON_SPACING;
    }

    private int get_button_at(float x, float y) {

        float center_x = viewport.getWorldWidth() / 2f;

        for (int i = 0; i < options.length; i++) {

            float button_y = get_button_y(i);

            if (
                x >= center_x - BUTTON_WIDTH / 2f &&
                x <= center_x + BUTTON_WIDTH / 2f &&
                y >= button_y - BUTTON_HEIGHT / 2f &&
                y <= button_y + BUTTON_HEIGHT / 2f
            ) {
                return i;
            }
        }

        return -1;
    }

    private void select_option() {

        switch (selected_index) {

            case 0:
                game.setScreen(new gui_gameplay(batch, viewport));
                break;

            case 1:
                how_to_play_active = true;
                message = "";
                break;

            case 2:
                Gdx.app.exit();
                break;
        }
    }

    private void close_how_to_play() {
        how_to_play_active = false;
    }

    private float get_window_x() {

        return (
            viewport.getWorldWidth() - WINDOW_SIZE
        ) / 2f;
    }

    private float get_window_y() {

        return (
            viewport.getWorldHeight() - WINDOW_SIZE
        ) / 2f;
    }

    private boolean is_back_button(float x, float y) {

        float button_x =
            viewport.getWorldWidth() / 2f
            - WINDOW_BUTTON_WIDTH / 2f;

        float button_y =
            get_window_y() + 25f;

        return (
            x >= button_x &&
            x <= button_x + WINDOW_BUTTON_WIDTH &&
            y >= button_y &&
            y <= button_y + WINDOW_BUTTON_HEIGHT
        );
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0.04f, 0.06f, 0.10f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();

        float world_width = viewport.getWorldWidth();
        float world_height = viewport.getWorldHeight();

        float center_x = world_width / 2f;
        float center_y = world_height / 2f;

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        if (background != null) {

            batch.begin();

            batch.draw(
                background,
                0,
                0,
                world_width,
                world_height
            );

            batch.end();
        }

        shape.setProjectionMatrix(
            viewport.getCamera().combined
        );

        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
            GL20.GL_SRC_ALPHA,
            GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        if (!how_to_play_active) {
            render_menu_highlight(center_x);
        } else {
            render_how_to_play_window();
        }

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();

        if (!how_to_play_active) {
            render_menu_text(center_x, center_y);
        } else {
            render_how_to_play_text(center_x);
        }

        batch.end();
    }

    private void render_menu_highlight(float center_x) {

        shape.begin(ShapeRenderer.ShapeType.Filled);

        float button_y = get_button_y(selected_index);

        shape.setColor(
            0.5f,
            0.5f,
            0.5f,
            HIGHLIGHT_ALPHA
        );

        shape.rect(
            center_x - BUTTON_WIDTH / 2f,
            button_y - BUTTON_HEIGHT / 2f,
            BUTTON_WIDTH,
            BUTTON_HEIGHT
        );

        shape.end();
    }

    private void render_menu_text(
        float center_x,
        float center_y
    ) {

        font.setColor(Color.WHITE);
        font.getData().setScale(1.4f);

        for (int i = 0; i < options.length; i++) {

            float option_y = get_button_y(i);

            layout.setText(font, options[i]);

            font.draw(
                batch,
                options[i],
                center_x - layout.width / 2f,
                option_y + layout.height / 2f
            );
        }

        font.getData().setScale(1f);

        layout.setText(font, message);

        font.draw(
            batch,
            message,
            center_x - layout.width / 2f,
            center_y - 220f
        );
    }

    private void render_how_to_play_window() {

        float window_x = get_window_x();
        float window_y = get_window_y();

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(
            0f,
            0f,
            0f,
            0.65f
        );

        shape.rect(
            0,
            0,
            viewport.getWorldWidth(),
            viewport.getWorldHeight()
        );

        shape.setColor(
            0.08f,
            0.08f,
            0.08f,
            0.95f
        );

        shape.rect(
            window_x,
            window_y,
            WINDOW_SIZE,
            WINDOW_SIZE
        );

        shape.end();

        if (how_to_play_background != null) {

            batch.begin();

            batch.draw(
                how_to_play_background,
                window_x,
                window_y,
                WINDOW_SIZE,
                WINDOW_SIZE
            );

            batch.end();
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);

        shape.begin(ShapeRenderer.ShapeType.Filled);

        shape.setColor(
            0f,
            0f,
            0f,
            0.45f
        );

        shape.rect(
            window_x,
            window_y,
            WINDOW_SIZE,
            WINDOW_SIZE
        );

        shape.setColor(
            0.5f,
            0.5f,
            0.5f,
            HIGHLIGHT_ALPHA
        );

        shape.rect(
            viewport.getWorldWidth() / 2f
                - WINDOW_BUTTON_WIDTH / 2f,
            window_y + 25f,
            WINDOW_BUTTON_WIDTH,
            WINDOW_BUTTON_HEIGHT
        );

        shape.end();
    }

    private void render_how_to_play_text(float center_x) {

        float window_x = get_window_x();
        float window_y = get_window_y();

        font.setColor(Color.WHITE);

        font.getData().setScale(1.6f);

        String title = "Hiyaaa, Mebel here :D!";

        layout.setText(font, title);

        font.draw(
            batch,
            title,
            center_x - layout.width / 2f,
            window_y + WINDOW_SIZE - 48f
        );

        font.getData().setScale(1f);

        String[] introduction = {
            "Uncle Frod told me to write the instruction for you,",
            "so if you feel lost make sure to read it alright?"
        };

        float intro_y = window_y + WINDOW_SIZE - 85f;

        for (String line : introduction) {

            layout.setText(font, line);

            font.draw(
                batch,
                line,
                center_x - layout.width / 2f,
                intro_y
            );

            intro_y -= 24f;
        }

        font.getData().setScale(1.3f);

        String control_title = "Control";

        layout.setText(font, control_title);

        font.draw(
            batch,
            control_title,
            window_x + 35f,
            intro_y - 15f
        );

        font.getData().setScale(0.85f);

        float text_y = intro_y - 48f;

        for (String instruction : instructions) {

            font.draw(
                batch,
                instruction,
                window_x + 35f,
                text_y
            );

            text_y -= 27f;
        }

        font.getData().setScale(1f);

        String ending = "Well that's all! Have a fun journey~";

        layout.setText(font, ending);

        font.draw(
            batch,
            ending,
            center_x - layout.width / 2f,
            window_y + 82f
        );

        String back_text = "BACK";

        font.getData().setScale(1.2f);

        layout.setText(font, back_text);

        font.draw(
            batch,
            back_text,
            center_x - layout.width / 2f,
            window_y + 25f
                + WINDOW_BUTTON_HEIGHT / 2f
                + layout.height / 2f
        );

        font.getData().setScale(1f);
    }

    @Override
    public void dispose() {

        shape.dispose();
        font.dispose();

        if (background != null) {
            background.dispose();
        }

        if (how_to_play_background != null) {
            how_to_play_background.dispose();
        }
    }
}
