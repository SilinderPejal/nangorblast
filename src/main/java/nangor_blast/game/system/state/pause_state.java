
package nangor_blast.game.system.state;

import nangor_blast.interfaces.game_state;

import nangor_blast.game.system.menu.menu_state;
import nangor_blast.game.system.menu.pause_controller;
import nangor_blast.game.system.menu.pause_option;

public class pause_state implements game_state {

    private final game_state_manager state_manager;
    private final game_state previous_state;
    private final menu_state main_menu_state;

    private final pause_controller controller;

    private boolean showing_instructions;

    public pause_state(
        game_state_manager state_manager,
        game_state previous_state,
        menu_state main_menu_state
    ) {

        this.state_manager = state_manager;
        this.previous_state = previous_state;
        this.main_menu_state = main_menu_state;

        controller = new pause_controller();

        showing_instructions = false;

        if (previous_state instanceof playing_state) {
            playing_state playing = (playing_state) previous_state;
            playing.get_session().get_timer().stop();
        }
    }

    @Override
    public void enter() {}

    @Override
    public void update() {}

    @Override
    public void exit() {}

    @Override
    public game_state_type get_type() {
        return game_state_type.pause;
    }

    public void move_selection(int direction) {
        controller.move_selection(direction);
    }

    public pause_option select() {
        return controller.select();
    }

    public int get_selected_index() {
        return controller.get_selected_index();
    }

    public boolean is_showing_instructions() {
        return showing_instructions;
    }

    public void show_instructions() {
        showing_instructions = true;
    }

    public void hide_instructions() {
        showing_instructions = false;
    }

    public void resume_game() {

        if (previous_state instanceof playing_state) {
            playing_state playing = (playing_state) previous_state;
            playing.get_session().get_timer().start();
        }

        state_manager.restore_state(previous_state);
    }

    public void exit_to_menu() {
        state_manager.change_state(main_menu_state);
    }
}
