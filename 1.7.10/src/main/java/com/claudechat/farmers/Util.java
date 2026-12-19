package com.claudechat.farmers;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public final class Util {
    private Util() {}

    public static boolean same(ItemStack a, ItemStack b) {
        return a != null && b != null && a.func_77973_b() == b.func_77973_b() && a.func_77960_j() == b.func_77960_j() && ItemStack.func_77970_a(a, b);
    }

    /** Insert into slots [from, to) of an inventory. Returns what did not fit (null when everything fit). */
    public static ItemStack insert(IInventory inv, ItemStack st, int from, int to) {
        if (st == null) return null;
        st = st.func_77946_l();
        for (int i = from; i < to && st.field_77994_a > 0; i++) {
            ItemStack c = inv.func_70301_a(i);
            if (c == null || !same(c, st)) continue;
            int max = Math.min(c.func_77976_d(), inv.func_70297_j_());
            int n = Math.min(max - c.field_77994_a, st.field_77994_a);
            if (n > 0) { c.field_77994_a += n; st.field_77994_a -= n; }
        }
        for (int i = from; i < to && st.field_77994_a > 0; i++) {
            if (inv.func_70301_a(i) != null || !inv.func_94041_b(i, st)) continue;
            int n = Math.min(st.func_77976_d(), st.field_77994_a);
            ItemStack put = st.func_77946_l(); put.field_77994_a = n;
            inv.func_70299_a(i, put); st.field_77994_a -= n;
        }
        inv.func_70296_d();
        return st.field_77994_a > 0 ? st : null;
    }

    public static void drop(World w, double x, double y, double z, ItemStack st) {
        if (st == null || st.field_77994_a <= 0) return;
        EntityItem e = new EntityItem(w, x, y, z, st);
        e.field_145804_b = 10;
        w.func_72838_d(e);
    }

    public static void dropAll(World w, int x, int y, int z, IInventory inv) {
        for (int i = 0; i < inv.func_70302_i_(); i++) {
            ItemStack s = inv.func_70304_b(i);
            if (s != null) drop(w, x + 0.5, y + 0.5, z + 0.5, s);
        }
    }

    public static NBTTagList save(ItemStack[] inv) {
        NBTTagList l = new NBTTagList();
        for (int i = 0; i < inv.length; i++) {
            if (inv[i] == null) continue;
            NBTTagCompound t = new NBTTagCompound();
            t.func_74774_a("Slot", (byte) i);
            inv[i].func_77955_b(t);
            l.func_74742_a(t);
        }
        return l;
    }

    public static void load(ItemStack[] inv, NBTTagList l) {
        java.util.Arrays.fill(inv, null);
        for (int i = 0; i < l.func_74745_c(); i++) {
            NBTTagCompound t = l.func_150305_b(i);
            int s = t.func_74771_c("Slot") & 255;
            if (s < inv.length) inv[s] = ItemStack.func_77949_a(t);
        }
    }

    public static String fmt(long v) { return String.format("%,d", v); }
}
