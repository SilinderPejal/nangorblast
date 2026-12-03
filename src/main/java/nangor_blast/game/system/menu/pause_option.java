package nangor_blast.game.system.menu;

public enum pause_option {
    back_to_game("Back to Game"),
    how_to_play("How to Play"),
    exit("Exit");

    private final String label;

    pause_option(String label) {
        this.label = label;
    }

    public String get_label() {
        return label;
    }
}