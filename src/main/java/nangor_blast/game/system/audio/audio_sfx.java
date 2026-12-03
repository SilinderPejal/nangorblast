package nangor_blast.game.system.audio;

public enum audio_sfx {

    bomb_explosion("sfx/bomb_explosion.mp3"),
    ice_slide("sfx/ice_slide.mp3"),
    wall_hit("sfx/wall_hit.mp3"),
    player_damage("sfx/player_damage.mp3"),
    powerup_collect("sfx/powerup_collect.mp3"),
    enemy_damage("sfx/enemy_damage.mp3");

    private final String path;

    audio_sfx(String path) {
        this.path = path;
    }

    public String get_path() {
        return path;
    }
}