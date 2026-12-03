package nangor_blast.game.system.menu;

public class pause_controller {

    private int selected_index;

    public pause_controller() {
        selected_index = 0;
    }

    public void move_selection(int direction) {

        int option_count = pause_option.values().length;

        selected_index = Math.floorMod(
            selected_index + direction,
            option_count
        );
    }

    public pause_option select() {
        return pause_option.values()[selected_index];
    }

    public int get_selected_index() {
        return selected_index;
    }
}