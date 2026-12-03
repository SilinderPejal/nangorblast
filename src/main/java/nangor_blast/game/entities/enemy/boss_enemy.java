package nangor_blast.game.entities.enemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import nangor_blast.game.entities.entity;
import nangor_blast.game.entities.player.player;
import nangor_blast.game.system.event.game_event;
import nangor_blast.game.system.event.game_event.event_type;
import nangor_blast.game.system.event.game_event_manager;
import nangor_blast.interfaces.blast_world;
import nangor_blast.interfaces.damageable;

public abstract class boss_enemy extends enemy {

    protected static final double warning_duration = 1.0;
    protected static final double cooldown_duration = 5.0;
    protected static final double vulnerable_window = 4.0;
    protected static final int attack_damage = 1;

    protected final List<boss_attack> attacks = new ArrayList<>();

    private final List<enemy> pending_spawns = new ArrayList<>();
    private final List<hatchling> spawned_hatchlings = new ArrayList<>();

    private final Random random = new Random();

    private game_event_manager event_manager;

    protected int current_phase;
    protected int facing_dx;
    protected int facing_dy;

    private attack_phase attack_state;
    private boss_attack current_attack;
    private boss_attack last_attack;

    private double timer;
    private boolean vulnerable;
    private boolean vulnerable_eligible;
    private boolean hit_applied;
    private boolean activated;

    protected boss_enemy(
        int x,
        int y,
        int max_health,
        double speed,
        int score_value
    ) {
        super(x, y, max_health, speed, score_value);

        current_phase = 1;
        facing_dx = 0;
        facing_dy = 1;
        attack_state = attack_phase.ready;
        activated = false;
    }

    public void set_event_manager(game_event_manager event_manager) {
        this.event_manager = event_manager;
    }

    @Override
    public void update(
        double delta_time,
        blast_world world,
        entity target
    ) {

        if (!is_active()) {
            return;
        }

        switch (attack_state) {

            case ready -> {

                if (!activated && is_player_nearby(target)) {
                    activated = true;
                }

                if (activated) {
                    start_next_attack(world, target);
                }
            }

            case warning -> {

                timer -= delta_time;

                if (timer <= 0) {

                    attack_state = attack_phase.active;

                    timer = current_attack.get_active_duration(current_phase);

                    hit_applied = false;

                    current_attack.on_active_start(
                        this,
                        target,
                        world
                    );
                }
            }

            case active -> {

                current_attack.on_active_tick(
                    this,
                    delta_time,
                    world
                );

                apply_attack_damage(target);

                timer -= delta_time;

                if (timer <= 0) {

                    current_attack.on_active_end(this, world);

                    boss_attack follow_up =
                        current_attack.get_follow_up(this);

                    if (follow_up != null) {

                        last_attack = current_attack;

                        current_attack.get_affected_tiles().clear();

                        begin_attack(follow_up, world, target);

                    } else {

                        finish_attack();
                    }
                }
            }

            case cooldown -> {

                timer -= delta_time;

                vulnerable = vulnerable_eligible
                    && timer > cooldown_duration - vulnerable_window;

                if (timer <= 0) {

                    vulnerable = false;

                    attack_state = attack_phase.ready;
                }
            }
        }
    }

    private boolean is_player_nearby(entity target) {

        if (target == null || !target.is_active()) {
            return false;
        }

        int dx = Math.abs(target.get_x() - get_x());
        int dy = Math.abs(target.get_y() - get_y());

        return dx <= 1 && dy <= 1 && (dx + dy > 0);
    }

    private void start_next_attack(
        blast_world world,
        entity target
    ) {

        List<boss_attack> candidates = new ArrayList<>();

        for (boss_attack attack : attacks) {

            if (attack.can_use(this, target, world)) {
                candidates.add(attack);
            }
        }

        if (candidates.size() > 1 && last_attack != null) {
            candidates.remove(last_attack);
        }

        if (candidates.isEmpty()) {
            return;
        }

        begin_attack(
            candidates.get(random.nextInt(candidates.size())),
            world,
            target
        );
    }

    private void begin_attack(
        boss_attack attack,
        blast_world world,
        entity target
    ) {

        current_attack = attack;

        current_attack.get_affected_tiles().clear();

        current_attack.prepare(this, target, world);

        attack_state = attack_phase.warning;

        timer = warning_duration;
    }

    private void apply_attack_damage(entity target) {

        if (
            hit_applied
            || target == null
            || !target.is_active()
        ) {
            return;
        }

        if (
            target instanceof damageable d
            && current_attack.covers(
                target.get_x(),
                target.get_y()
            )
            && d.can_be_damaged()
        ) {

            d.take_damage(attack_damage);

            hit_applied = true;

            if (target instanceof player p && event_manager != null) {

                event_manager.notify_event(
                    new game_event(
                        event_type.player_damaged,
                        this,
                        p,
                        p.get_x(),
                        p.get_y(),
                        attack_damage
                    )
                );
            }
        }
    }

    private void finish_attack() {

        vulnerable_eligible =
            current_attack.grants_vulnerability();

        last_attack = current_attack;

        current_attack.get_affected_tiles().clear();

        current_attack = null;

        attack_state = attack_phase.cooldown;

        timer = cooldown_duration;

        vulnerable = vulnerable_eligible;
    }

    @Override
    public boolean can_be_damaged() {
        return is_active() && vulnerable;
    }

    @Override
    public void take_damage(int damage) {

        if (!can_be_damaged() || damage <= 0) {
            return;
        }

        health -= damage;

        if (current_phase == 1 && health <= max_health / 2) {
            current_phase = 2;
        }

        if (health <= 0) {

            health = 0;

            vulnerable = false;

            set_active(false);
        }
    }

    public boolean can_spawn_hatchlings() {

        for (hatchling current_hatchling : spawned_hatchlings) {

            if (current_hatchling.is_alive()) {
                return false;
            }
        }

        return true;
    }

    public void request_spawn(enemy spawned) {

        if (spawned == null) {
            return;
        }

        if (spawned instanceof hatchling h) {
            spawned_hatchlings.add(h);
        }

        pending_spawns.add(spawned);
    }

    public List<enemy> drain_pending_spawns() {

        List<enemy> result =
            new ArrayList<>(pending_spawns);

        pending_spawns.clear();

        return result;
    }

    public List<int[]> get_danger_tiles() {

        if (current_attack == null) {
            return List.of();
        }

        return current_attack.get_affected_tiles();
    }

    public attack_phase get_attack_state() {
        return attack_state;
    }

    public boolean is_vulnerable() {
        return vulnerable;
    }

    public int get_current_phase() {
        return current_phase;
    }

    public int get_facing_dx() {
        return facing_dx;
    }

    public int get_facing_dy() {
        return facing_dy;
    }

    public void set_facing(int dx, int dy) {
        this.facing_dx = dx;
        this.facing_dy = dy;
    }

    public boolean is_activated() {
        return activated;
    }
}
