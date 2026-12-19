package com.claudechat.farmers;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public final class Util {
    private Util() {}

    public static boolean same(ItemStack a, ItemStack b) { return !a.func_190926_b() && !b.func_190926_b() && ItemHandlerHelper.canItemStacksStack(a, b); }

    /** Insert into slots [from, to). Returns what did not fit (EMPTY when everything fit). */
    public static ItemStack insert(IItemHandler h, ItemStack st, int from, int to) {
        st = st.func_77946_l();
        for (int pass = 0; pass < 2 && !st.func_190926_b(); pass++)
            for (int i = from; i < to && !st.func_190926_b(); i++) {
                boolean empty = h.getStackInSlot(i).func_190926_b();
                if ((pass == 0) == empty) continue; // first fill matching stacks, then empty slots
                st = h.insertItem(i, st, false);
            }
        return st;
    }

    public static void drop(World w, double x, double y, double z, ItemStack st) {
        if (st.func_190926_b()) return;
        EntityItem e = new EntityItem(w, x, y, z, st);
        e.func_174869_p();
        w.func_72838_d(e);
    }

    public static void dropAll(World w, BlockPos p, IItemHandler h) {
        for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            if (!s.func_190926_b()) drop(w, p.func_177958_n() + 0.5, p.func_177956_o() + 0.5, p.func_177952_p() + 0.5, s.func_77946_l());
        }
    }

    public static String fmt(long v) { return String.format("%,d", v); }
}
