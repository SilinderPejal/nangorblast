
package nangor_blast.game.system.display.gui.libgdx.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class gui_main_menu extends ScreenAdapter {

    private final SpriteBatch batch;
    private final ShapeRenderer shape;
    private final BitmapFont font;

    private final String[] options = {
        "START GAME",
        "HOW TO PLAY",
        "EXIT"
    };

    private int selected_index = 0;

    private String message = "";

    public gui_main_menu(SpriteBatch batch) {

        this.batch = batch;
        this.shape = new ShapeRenderer();
        this.font = new BitmapFont();

        font.setColor(Color.WHITE);

        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean keyDown(int keycode) {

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
            public boolean touchDown(
                int screen_x,
                int screen_y,
                int pointer,
                int button
            ) {

                float x = screen_x;
                float y = Gdx.graphics.getHeight() - screen_y;

                float center_x = Gdx.graphics.getWidth() / 2f;
                float start_y = Gdx.graphics.getHeight() / 2f + 40f;

                for (int i = 0; i < options.length; i++) {

                    float button_y = start_y - i * 70f;

                    if (
                        x >= center_x - 150 &&
                        x <= center_x + 150 &&
                        y >= button_y - 25 &&
                        y <= button_y + 25
                    ) {

                        selected_index = i;
                        select_option();

                        return true;
                    }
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

    private void select_option() {

        switch (selected_index) {

            case 0:
                message = "Gameplay will be implemented next.";
                break;

            case 1:
                message = "WASD: Move | B: Bomb | Q: Remote Detonate";
                break;

            case 2:
                Gdx.app.exit();
                break;
        }
    }

    @Override
    public void render(float delta) {

        Gdx.gl.glClearColor(0.04f, 0.06f, 0.10f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        float center_x = Gdx.graphics.getWidth() / 2f;
        float start_y = Gdx.graphics.getHeight() / 2f + 40f;

        shape.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < options.length; i++) {

            float button_y = start_y - i * 70f;

            if (i == selected_index) {
                shape.setColor(0.15f, 0.45f, 0.85f, 1f);
            } else {
                shape.setColor(0.12f, 0.16f, 0.23f, 1f);
            }

            shape.rect(
                center_x - 150,
                button_y - 25,
                300,
                50
            );
        }

        shape.end();

        batch.begin();

        font.getData().setScale(2f);

        font.draw(
            batch,
            "NANGOR BLAST",
            center_x - 125,
            Gdx.graphics.getHeight() - 120
        );

        font.getData().setScale(1.3f);

        for (int i = 0; i < options.length; i++) {

            float button_y = start_y - i * 70f;

            font.draw(
                batch,
                options[i],
                center_x - 65,
                button_y + 8
            );
        }

        font.getData().setScale(1f);

        font.draw(
            batch,
            message,
            center_x - 180,
            70
        );

        batch.end();
    }

    @Override
    public void dispose() {

        shape.dispose();
        font.dispose();
    }
}
