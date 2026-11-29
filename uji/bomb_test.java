import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import nangor_blast.game.entities.bomb.blast_tile;
import nangor_blast.game.entities.bomb.bomb;
import nangor_blast.game.entities.bomb.bomb_type;
import nangor_blast.game.entities.bomb.explosion;
import nangor_blast.game.entities.bomb.explosion_resolver;
import nangor_blast.game.entities.bomb.normal_bomb;
import nangor_blast.game.entities.bomb.pumped_bomb;
import nangor_blast.game.entities.bomb.remote_bomb;
import nangor_blast.game.entities.player.player;
import nangor_blast.game.entities.player.player1;
import nangor_blast.interfaces.blast_block;
import nangor_blast.interfaces.blast_world;

// Dijalankan lewat terminal (bukan gradle), sesuai catatan di documentation.md.
// Koordinat 0-based seperti game_map Erin: x 0..13, y 0..9. Memakai player1 asli milik Erin.
public class bomb_test {

    // ---- stub block F04 (hanya untuk tes) ----
    enum kind {
        indestructible, destructible, reinforced
    }

    static class test_block implements blast_block {
        final kind kind;
        boolean active = true;

        test_block(kind kind) {
            this.kind = kind;
        }

        @Override
        public boolean is_destroyed_by(bomb source) {
            return switch (kind) {
                case indestructible -> false;
                case destructible -> true;
                case reinforced -> source.can_break_reinforced();
            };
        }

        @Override
        public void destroy() {
            active = false;
        }
    }

    // ---- stub peta F07: Map D (White Glacier), 14 x 10, indeks 0-based ----
    static class test_world implements blast_world {
        final Map<blast_tile, test_block> blocks = new HashMap<>();

        test_world(String[] rows) {
            for (int y = 0; y < 10; y++) {
                for (int x = 0; x < 14; x++) {
                    char c = rows[y].charAt(x);
                    blast_tile t = new blast_tile(x, y);
                    if (c == '#')
                        blocks.put(t, new test_block(kind.indestructible));
                    else if (c == 'D')
                        blocks.put(t, new test_block(kind.destructible));
                    else if (c == 'R')
                        blocks.put(t, new test_block(kind.reinforced));
                }
            }
        }

        @Override
        public boolean is_out_of_bounds(int x, int y) {
            return x < 0 || x >= 14 || y < 0 || y >= 10;
        }

        @Override
        public boolean is_walkable(int x, int y) {
            return !is_out_of_bounds(x, y) && get_block_at(x, y).isEmpty();
        }

        @Override
        public Optional<blast_block> get_block_at(int x, int y) {
            test_block b = blocks.get(new blast_tile(x, y));
            return (b != null && b.active) ? Optional.of(b) : Optional.empty();
        }

        boolean block_active(int x, int y) {
            return blocks.get(new blast_tile(x, y)).active;
        }
    }

    static final String[] map_d = {
            "##############",
            "#P..I...D...X#",
            "#.##I##.##.E.#",
            "#.E.I....I...#",
            "###.###.###..#",
            "#D..I...D.E..#",
            "#.##.###.##..#",
            "#...I....B...#",
            "#E..D....I..E#",
            "##############"
    };

    static int pass = 0;
    static int fail = 0;

    static void check(String name, boolean ok) {
        if (ok)
            pass++;
        else
            fail++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    // player asli Erin dengan blast_range tertentu (default 1, maksimum 5)
    static player pl(int range) {
        player1 p = new player1(1, 1);
        for (int i = 1; i < range; i++)
            p.increase_blast_range();
        return p;
    }

    static blast_tile t(int x, int y) {
        return new blast_tile(x, y);
    }

    static Set<blast_tile> set(blast_tile... ts) {
        return new LinkedHashSet<>(Arrays.asList(ts));
    }

    static Set<blast_tile> area_of(List<explosion> ex, bomb b) {
        for (explosion e : ex) {
            if (e.get_source() == b)
                return e.get_area();
        }
        return Set.of();
    }

    public static void main(String[] args) {
        // ---------- layout ----------
        test_world w0 = new test_world(map_d);
        long ind = w0.blocks.values().stream().filter(b -> b.kind == kind.indestructible).count();
        long des = w0.blocks.values().stream().filter(b -> b.kind == kind.destructible).count();
        check("layout Map D: 65 Indestructible dan 4 Destructible", ind == 65 && des == 4);

        // ---------- fuse ----------
        normal_bomb nb = new normal_bomb(2, 1, pl(3));
        nb.update(2.5);
        check("Normal: setelah 2.5 detik belum meledak", !nb.is_triggered());
        nb.update(0.5);
        check("Normal: tepat 3.0 detik -> triggered", nb.is_triggered());

        pumped_bomb pb = new pumped_bomb(2, 1, pl(3));
        pb.update(4.0);
        check("Pumped: 4.0 detik belum meledak", !pb.is_triggered());
        pb.update(0.5);
        check("Pumped: 4.5 detik -> triggered", pb.is_triggered());

        remote_bomb rb = new remote_bomb(2, 1, pl(3));
        rb.update(1000);
        check("Remote: tidak pernah meledak sendiri", !rb.is_triggered());
        rb.trigger();
        check("Remote: meledak lewat trigger() (DETONATE)", rb.is_triggered());

        normal_bomb paused = new normal_bomb(2, 1, pl(3));
        paused.update(1.0);
        double before = paused.get_fuse_time();
        check("Pause membekukan fuse (tanpa update, sisa waktu tetap)", paused.get_fuse_time() == before);

        // ---------- atribut bom (range diambil dari player asli) ----------
        check("Normal memakai blast_range player", new normal_bomb(1, 1, pl(4)).get_blast_range() == 4);
        check("Remote memakai blast_range player", new remote_bomb(1, 1, pl(4)).get_blast_range() == 4);
        check("Pumped range = player + 2", new pumped_bomb(1, 1, pl(1)).get_blast_range() == 3);
        check("Pumped range maksimum 7 (player range 5 + 2)", new pumped_bomb(1, 1, pl(5)).get_blast_range() == 7);
        check("damage boss: Normal 1, Remote 1, Pumped 2",
                new normal_bomb(1, 1, pl(1)).damage_to_boss() == 1
                        && new remote_bomb(1, 1, pl(1)).damage_to_boss() == 1
                        && new pumped_bomb(1, 1, pl(1)).damage_to_boss() == 2);
        check("hanya Pumped yang bisa menghancurkan Reinforced",
                !new normal_bomb(1, 1, pl(1)).can_break_reinforced()
                        && !new remote_bomb(1, 1, pl(1)).can_break_reinforced()
                        && new pumped_bomb(1, 1, pl(1)).can_break_reinforced());
        check("get_type sesuai jenis",
                new normal_bomb(1, 1, pl(1)).get_type() == bomb_type.normal
                        && new pumped_bomb(1, 1, pl(1)).get_type() == bomb_type.pumped
                        && new remote_bomb(1, 1, pl(1)).get_type() == bomb_type.remote);
        check("bom mewarisi entity: posisi dan is_active",
                new normal_bomb(6, 2, pl(1)).get_x() == 6 && new normal_bomb(6, 2, pl(1)).is_active());

        // ---------- 1. berhenti di Indestructible, Ice Tile tidak menghalangi
        // ----------
        test_world w = new test_world(map_d);
        bomb a = new normal_bomb(2, 1, pl(3));
        List<explosion> ex = explosion_resolver.detonate(w, List.of(a), a);
        Set<blast_tile> area = area_of(ex, a);
        check("range 3 di (2,1): pusat + (1,1) + (3,1),(4,1),(5,1)",
                area.equals(set(t(2, 1), t(3, 1), t(4, 1), t(5, 1), t(1, 1))));
        check("tile Indestructible (0,1) bukan area", !area.contains(t(0, 1)));
        check("Ice Tile (4,1) dilewati ledakan", area.contains(t(4, 1)));

        // ---------- 2. Destructible ----------
        w = new test_world(map_d);
        a = new normal_bomb(5, 1, pl(5));
        ex = explosion_resolver.detonate(w, List.of(a), a);
        area = area_of(ex, a);
        check("Destructible (8,1) hancur", !w.block_active(8, 1));
        check("tile Destructible (8,1) bukan area", !area.contains(t(8, 1)));
        check("ledakan tidak menembus Destructible: (9,1) bukan area", !area.contains(t(9, 1)));
        check("sebelum Destructible masuk area: (6,1),(7,1)", area.containsAll(set(t(6, 1), t(7, 1))));

        // ---------- 3. Reinforced ----------
        String[] with_r = map_d.clone();
        with_r[1] = "#P..IR..D...X#";
        w = new test_world(with_r);
        a = new normal_bomb(2, 1, pl(5));
        ex = explosion_resolver.detonate(w, List.of(a), a);
        check("Normal TIDAK menghancurkan Reinforced (5,1)", w.block_active(5, 1));
        check("Normal berhenti di Reinforced: (6,1) bukan area", !area_of(ex, a).contains(t(6, 1)));

        w = new test_world(with_r);
        a = new remote_bomb(2, 1, pl(5));
        explosion_resolver.detonate(w, List.of(a), a);
        check("Remote TIDAK menghancurkan Reinforced", w.block_active(5, 1));

        w = new test_world(with_r);
        a = new pumped_bomb(2, 1, pl(1));
        ex = explosion_resolver.detonate(w, List.of(a), a);
        check("Pumped menghancurkan Reinforced (5,1)", !w.block_active(5, 1));
        check("Pumped tetap berhenti di Reinforced: (6,1) bukan area", !area_of(ex, a).contains(t(6, 1)));
        check("tile Reinforced bukan area", !area_of(ex, a).contains(t(5, 1)));

        // ---------- 4. rantai A -> B -> C ----------
        w = new test_world(map_d);
        bomb ca = new normal_bomb(2, 1, pl(3));
        bomb cb = new normal_bomb(5, 1, pl(3));
        bomb cc = new normal_bomb(7, 1, pl(2));
        ex = explosion_resolver.detonate(w, List.of(ca, cb, cc), ca);
        check("rantai: A memicu B, B memicu C (3 explosion)", ex.size() == 3);
        check("rantai: semua bom tercatat meledak", ca.is_exploded() && cb.is_exploded() && cc.is_exploded());

        // ---------- 5. siklus ----------
        w = new test_world(map_d);
        bomb x = new normal_bomb(2, 1, pl(3));
        bomb y = new normal_bomb(4, 1, pl(3));
        ex = explosion_resolver.detonate(w, List.of(x, y), x);
        check("siklus X<->Y selesai, tepat 1 explosion per bom", ex.size() == 2);

        // ---------- 6. di luar jangkauan ----------
        w = new test_world(map_d);
        bomb near = new normal_bomb(2, 1, pl(1));
        bomb far = new normal_bomb(7, 1, pl(1));
        ex = explosion_resolver.detonate(w, List.of(near, far), near);
        check("bom di luar jangkauan tidak ikut meledak", ex.size() == 1 && !far.is_triggered());

        // ---------- 7. bom di balik block ----------
        w = new test_world(map_d);
        bomb p1 = new normal_bomb(7, 1, pl(1));
        bomb p2 = new normal_bomb(9, 1, pl(2));
        ex = explosion_resolver.detonate(w, List.of(p1, p2), p1);
        check("bom di balik Destructible tidak ikut terpicu", ex.size() == 1);

        // ---------- 8. batas peta ----------
        w = new test_world(map_d);
        a = new pumped_bomb(1, 8, pl(5));
        ex = explosion_resolver.detonate(w, List.of(a), a);
        final test_world fw = w;
        check("range 7 di dekat tepi tidak melewati batas peta",
                area_of(ex, a).stream().noneMatch(tl -> fw.is_out_of_bounds(tl.x(), tl.y())));

        // ---------- 9. satu bom, satu explosion ----------
        w = new test_world(map_d);
        bomb once = new normal_bomb(2, 1, pl(3));
        bomb nearby = new normal_bomb(4, 1, pl(1));
        List<bomb> both = List.of(once, nearby);
        explosion_resolver.detonate(w, both, once);
        List<explosion> again = explosion_resolver.detonate(w, both, nearby);
        check("bom yang sudah meledak karena rantai tidak meledak lagi", again.isEmpty());

        w = new test_world(map_d);
        bomb t1 = new normal_bomb(2, 1, pl(3));
        bomb t2 = new normal_bomb(4, 1, pl(3));
        t1.update(3.0);
        t2.update(3.0);
        List<bomb> pair = List.of(t1, t2);
        int total = 0;
        for (bomb b : pair)
            total += explosion_resolver.detonate(w, pair, b).size();
        check("dua bom habis fuse bersamaan: total tepat 2 explosion", total == 2);

        // ---------- 10. durasi explosion 0.5 detik ----------
        w = new test_world(map_d);
        a = new normal_bomb(2, 1, pl(1));
        ex = explosion_resolver.detonate(w, List.of(a), a);
        explosion e = ex.get(0);
        e.update(0.4);
        check("explosion masih aktif di 0.4 detik", e.is_active());
        e.update(0.1);
        check("explosion selesai di 0.5 detik", !e.is_active());
        check("bom nonaktif setelah meledak", !a.is_active());

        // ---------- 11. terhubung ke player asli Erin ----------
        player owner = pl(3);
        owner.place_bomb();
        check("place_bomb() menaikkan active_bombs player", owner.get_active_bombs() == 1);
        w = new test_world(map_d);
        a = new normal_bomb(2, 1, owner);
        explosion_resolver.detonate(w, List.of(a), a);
        check("bom meledak -> active_bombs player kembali 0 (bomb_exploded)", owner.get_active_bombs() == 0);

        // ---------- 12. damage ke damageable ----------
        w = new test_world(map_d);
        player1 victim = new player1(3, 1);
        a = new normal_bomb(2, 1, pl(3));
        ex = explosion_resolver.detonate(w, List.of(a), a);
        explosion_resolver.apply_damage(List.of(victim), ex.get(0));
        check("player di area ledakan kehilangan 1 nyawa (3 -> 2)", victim.get_lives() == 2);
        explosion_resolver.apply_damage(List.of(victim), ex.get(0));
        check("player yang sedang kebal tidak terkena lagi", victim.get_lives() == 2);

        player1 safe = new player1(10, 1);
        explosion_resolver.apply_damage(List.of(safe), ex.get(0));
        check("player di luar area tidak terkena", safe.get_lives() == 3);

        player1 gone = new player1(3, 1);
        gone.set_active(false);
        explosion_resolver.apply_damage(List.of(gone), ex.get(0));
        check("entity nonaktif tidak terkena damage", gone.get_lives() == 3);

        w = new test_world(map_d);
        player1 self = new player1(2, 1);
        bomb own = new normal_bomb(2, 1, self);
        ex = explosion_resolver.detonate(w, List.of(own), own);
        explosion_resolver.apply_damage(List.of(self), ex.get(0));
        check("player terkena bomnya sendiri", self.get_lives() == 2);

        System.out.println("\nHASIL: " + pass + " lulus, " + fail + " gagal");
        System.exit(fail == 0 ? 0 : 1);
    }
}
