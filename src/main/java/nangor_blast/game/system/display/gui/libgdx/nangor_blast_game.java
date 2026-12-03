
package nangor_blast.game.system.display.gui.libgdx;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import nangor_blast.game.system.display.gui.libgdx.view.gui_main_menu;

public class nangor_blast_game extends Game {

    private SpriteBatch batch;

    @Override
    public void create() {

        batch = new SpriteBatch();

        setScreen(
            new gui_main_menu(batch)
        );
    }

    public SpriteBatch get_batch() {
        return batch;
    }

    @Override
    public void dispose() {

        if (getScreen() != null) {
            getScreen().dispose();
        }

        batch.dispose();
    }
}
