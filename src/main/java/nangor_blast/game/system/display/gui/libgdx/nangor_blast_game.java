
package nangor_blast.game.system.display.gui.libgdx;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

import nangor_blast.game.system.audio.audio_manager;
import nangor_blast.game.system.display.gui.libgdx.view.gui_main_menu;

public class nangor_blast_game extends Game {

    public static final float VIRTUAL_WIDTH = 1280;
    public static final float VIRTUAL_HEIGHT = 720;

    private SpriteBatch batch;
    private OrthographicCamera camera;
    private ExtendViewport viewport;

    @Override
    public void create() {

        batch = new SpriteBatch();

        camera = new OrthographicCamera();

        viewport = new ExtendViewport(
            VIRTUAL_WIDTH,
            VIRTUAL_HEIGHT,
            camera
        );

        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        batch.setProjectionMatrix(camera.combined);

        setScreen(
            new gui_main_menu(this, batch, viewport)
        );
    }

    @Override
    public void render() {

        viewport.apply();

        batch.setProjectionMatrix(camera.combined);

        super.render();
    }

    @Override
    public void resize(int width, int height) {

        viewport.update(width, height, true);

        batch.setProjectionMatrix(camera.combined);

        super.resize(width, height);
    }

    public SpriteBatch get_batch() {
        return batch;
    }

    public OrthographicCamera get_camera() {
        return camera;
    }

    public ExtendViewport get_viewport() {
        return viewport;
    }

    @Override
    public void dispose() {

        if (getScreen() != null) {
            getScreen().dispose();
        }

        batch.dispose();

        audio_manager.get_instance().close();
    }
}
