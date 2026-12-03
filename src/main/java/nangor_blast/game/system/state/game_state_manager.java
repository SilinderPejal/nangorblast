
package nangor_blast.game.system.state;

import nangor_blast.interfaces.game_state;

import nangor_blast.game.system.audio.audio_manager;
import nangor_blast.game.system.audio.audio_bgm;

public class game_state_manager {

    private game_state current_state;

    private final audio_manager audio =
        audio_manager.get_instance();

    public void change_state(game_state new_state) {

        if (current_state != null) {
            current_state.exit();
        }

        current_state = new_state;

        current_state.enter();

        update_bgm(current_state.get_type());
    }

    public void restore_state(game_state previous_state) {

        current_state = previous_state;

        if (current_state != null) {

            if (
                current_state.get_type()
                == game_state.game_state_type.playing
            ) {
                audio.resume_bgm();

            } else {
                update_bgm(current_state.get_type());
            }
        }
    }

    private void update_bgm(
        game_state.game_state_type state_type
    ) {

        switch (state_type) {

            case menu:
                audio.play_bgm(audio_bgm.menu);
                break;

            case playing:
                audio.play_bgm(audio_bgm.gameplay);
                break;

            case pause:
                audio.pause_bgm();
                break;

            case win:
                audio.play_bgm(audio_bgm.win);
                break;

            case lose:
                audio.play_bgm(audio_bgm.lose);
                break;

            default:
                break;
        }
    }

    public void update() {

        if (current_state != null) {
            current_state.update();
        }
    }

    public game_state get_current_state() {
        return current_state;
    }

    public game_state.game_state_type get_current_state_type() {

        if (current_state == null) {
            return null;
        }

        return current_state.get_type();
    }
}
