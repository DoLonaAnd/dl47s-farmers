package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** Breeds grown-up animals around it with the food inside. */
public class TileFeeder extends TileInv {
    public static final int SLOTS = 9;
    public boolean enabled = true;
    public int lastFed;
    private int timer;

    public TileFeeder() { super(SLOTS); }

    @Override
    public void func_145845_h() {
        World w = field_145850_b;
        if (w.field_72995_K) return;
        if (++timer < Farmers.FEEDER[2] * 20) return;
        timer = 0;
        if (!enabled) { lastFed = 0; return; }
        int r = Farmers.FEEDER[0];
        AxisAlignedBB box = AxisAlignedBB.func_72330_a(field_145851_c - r, field_145848_d - 2, field_145849_e - r, field_145851_c + r + 1, field_145848_d + 3, field_145849_e + r + 1);
        @SuppressWarnings("unchecked")
        List<EntityAnimal> list = w.func_72872_a(EntityAnimal.class, box);
        run(list);
        func_70296_d();
    }

    public int secondsLeft() { return Math.max(0, (Farmers.FEEDER[2] * 20 - timer + 19) / 20); }

    /** Number of breeding items for this animal left in the feeder. */
    private int food(EntityAnimal a) {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) { ItemStack s = inv[i]; if (s != null && a.func_70877_b(s)) n += s.field_77994_a; }
        return n;
    }

    private void feed(EntityAnimal a) {
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = inv[i];
            if (s == null || !a.func_70877_b(s)) continue;
            func_70298_a(i, 1);
            a.func_146082_f(null);
            lastFed++;
            return;
        }
    }

    /**
     * Feeds grown-up animals two at a time, so a lone animal never eats without a partner.
     * An animal already in love (fed by a player) gets one partner.
     */
    private void run(List<EntityAnimal> list) {
        lastFed = 0;
        Map<Class<?>, List<EntityAnimal>> ready = new HashMap<Class<?>, List<EntityAnimal>>();
        Map<Class<?>, int[]> stat = new HashMap<Class<?>, int[]>();   // {total, inLove}
        for (EntityAnimal a : list) {
            int[] st = stat.get(a.getClass());
            if (st == null) { st = new int[2]; stat.put(a.getClass(), st); ready.put(a.getClass(), new ArrayList<EntityAnimal>()); }
            st[0]++;
            if (a.func_70874_b() != 0) continue;
            if (a.func_70880_s()) st[1]++;
            else ready.get(a.getClass()).add(a);
        }
        for (Map.Entry<Class<?>, List<EntityAnimal>> e : ready.entrySet()) {
            int[] st = stat.get(e.getKey());
            List<EntityAnimal> r = e.getValue();
            int babies = Farmers.FEEDER[1] - st[0] - st[1] / 2;    // pairs already in love will add babies too
            int k = 0;
            if (st[1] % 2 == 1 && babies > 0 && k < r.size() && food(r.get(k)) >= 1) { feed(r.get(k++)); babies--; }
            while (babies > 0 && k + 1 < r.size() && food(r.get(k)) >= 2) {
                feed(r.get(k++));
                feed(r.get(k++));
                babies--;
            }
        }
    }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); enabled = !t.func_74767_n("Off"); timer = t.func_74762_e("FeedTimer"); lastFed = t.func_74762_e("LastFed"); }
    @Override public void func_145841_b(NBTTagCompound t) { super.func_145841_b(t); t.func_74757_a("Off", !enabled); t.func_74768_a("FeedTimer", timer); t.func_74768_a("LastFed", lastFed); }

    private static final int[] ALL = { 0, 1, 2, 3, 4, 5, 6, 7, 8 };
    @Override public int[] func_94128_d(int side) { return ALL; }
    @Override public boolean func_102007_a(int slot, ItemStack s, int side) { return true; }
    @Override public boolean func_102008_b(int slot, ItemStack s, int side) { return false; }
    @Override public boolean func_94041_b(int slot, ItemStack s) { return true; }
}
