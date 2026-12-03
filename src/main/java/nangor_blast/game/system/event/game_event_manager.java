package nangor_blast.game.system.event;

import java.util.ArrayList;
import java.util.List;

import nangor_blast.game.system.audio.audio_manager;
import nangor_blast.game.system.audio.audio_sfx;
import nangor_blast.interfaces.game_event_listener;

public class game_event_manager {

    private final List<game_event_listener> listeners = new ArrayList<>();

    private final audio_manager audio =
        audio_manager.get_instance();

    public void add_listener(game_event_listener listener) {

        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void remove_listener(game_event_listener listener) {
        listeners.remove(listener);
    }

    public void notify_event(game_event event) {

        if (event == null) {
            return;
        }

        play_event_sfx(event);

        for (game_event_listener listener : new ArrayList<>(listeners)) {
            listener.on_game_event(event);
        }
    }

    private void play_event_sfx(game_event event) {

        switch (event.get_type()) {

            case bomb_exploded ->
                audio.play_sfx(audio_sfx.bomb_explosion);

            case player_damaged ->
                audio.play_sfx(audio_sfx.player_damage);

            case boss_damaged ->
                audio.play_sfx(audio_sfx.boss_damage);

            case power_up_collected ->
                audio.play_sfx(audio_sfx.powerup_collect);

            case wall_hit ->
                audio.play_sfx(audio_sfx.wall_hit);

            case ice_slide ->
                audio.play_sfx(audio_sfx.ice_slide);

            default -> {
            }
        }
    }
}
