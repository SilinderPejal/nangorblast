package nangor_blast.game.system.audio;

public enum audio_bgm {

    menu("bgm/menu.mp3"),
    gameplay("bgm/gameplay.mp3"),
    boss("bgm/boss.mp3"),
    win("bgm/win.mp3"),
    lose("bgm/lose.mp3");

    private final String path;

    audio_bgm(String path) {
        this.path = path;
    }

    public String get_path() {
        return path;
    }
}