package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;

/** Breeds grown-up animals around it with the food inside. */
public class TileFeeder extends TileInv implements ITickable {
    public static final int SLOTS = 9;
    public boolean enabled = true;
    public int lastFed;
    private int timer;

    public TileFeeder() { super(SLOTS); }

    /** The area a feeder (and a butcher on top of it) works in. */
    public static AxisAlignedBB area(BlockPos feeder) {
        int r = Farmers.FEEDER[0];
        return new AxisAlignedBB(feeder.func_177982_a(-r, -2, -r), feeder.func_177982_a(r + 1, 3, r + 1));
    }
    @Override public boolean valid(int slot, ItemStack s) { return true; }

    /** Pipes may insert but not take out. */
    @Override protected IItemHandler pipes(EnumFacing f) {
        return new RangedWrapper(inv, 0, SLOTS) { @Override public ItemStack extractItem(int slot, int amount, boolean sim) { return ItemStack.field_190927_a; } };
    }

    @Override
    public void func_73660_a() {
        World w = func_145831_w();
        if (w.field_72995_K) return;
        if (++timer < Farmers.FEEDER[2] * 20) return;
        timer = 0;
        if (!enabled) { lastFed = 0; return; }
        run(w.func_72872_a(EntityAnimal.class, area(field_174879_c)));
        func_70296_d();
    }

    public int secondsLeft() { return Math.max(0, (Farmers.FEEDER[2] * 20 - timer + 19) / 20); }

    /** Number of breeding items for this animal left in the feeder. */
    private int food(EntityAnimal a) {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) { ItemStack s = inv.getStackInSlot(i); if (!s.func_190926_b() && a.func_70877_b(s)) n += s.func_190916_E(); }
        return n;
    }

    private void feed(EntityAnimal a) {
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s.func_190926_b() || !a.func_70877_b(s)) continue;
            inv.extractItem(i, 1, false);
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
    @Override public NBTTagCompound func_189515_b(NBTTagCompound t) { super.func_189515_b(t); t.func_74757_a("Off", !enabled); t.func_74768_a("FeedTimer", timer); t.func_74768_a("LastFed", lastFed); return t; }
}
