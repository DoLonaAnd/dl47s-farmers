package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.Util;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Slot 0: input (absorbed into the storage at once). Slot 1: output view of the storage (up to one
 * stack; taking from it takes from the storage).
 */
public class TileSilo extends TileInv {
    public ItemStack stored;
    public int count;

    public TileSilo() { super(1); }

    public ItemStack inputSlot() { return inv[0]; }

    public boolean accepts(ItemStack s) {
        return s != null && count < Farmers.SILO_CAPACITY && (stored == null || count == 0 || Util.same(s, stored));
    }

    private void absorb() {
        ItemStack in = inv[0];
        if (in == null || !accepts(in)) return;
        if (stored == null || count == 0) { stored = in.func_77946_l(); stored.field_77994_a = 1; }
        int n = Math.min(in.field_77994_a, Farmers.SILO_CAPACITY - count);
        count += n;
        in.field_77994_a -= n;
        if (in.field_77994_a <= 0) inv[0] = null;
    }

    /** Put all items of the held kind from the player's inventory. */
    public void putFrom(EntityPlayer p) {
        ItemStack held = p.func_71045_bC();
        if (!accepts(held)) return;
        ItemStack kind = held.func_77946_l();
        for (int i = 0; i < p.field_71071_by.func_70302_i_() && count < Farmers.SILO_CAPACITY; i++) {
            ItemStack s = p.field_71071_by.func_70301_a(i);
            if (s == null || !(Util.same(s, kind) && accepts(s))) continue;
            if (stored == null || count == 0) { stored = s.func_77946_l(); stored.field_77994_a = 1; }
            int n = Math.min(s.field_77994_a, Farmers.SILO_CAPACITY - count);
            count += n;
            s.field_77994_a -= n;
            if (s.field_77994_a <= 0) p.field_71071_by.func_70299_a(i, null);
        }
        p.field_71069_bz.func_75142_b();
        func_70296_d();
    }

    @Override public int func_70302_i_() { return 2; }

    @Override
    public ItemStack func_70301_a(int i) {
        if (i == 0) return inv[0];
        if (stored == null || count <= 0) return null;
        ItemStack s = stored.func_77946_l();
        s.field_77994_a = Math.min(count, s.func_77976_d());
        return s;
    }

    @Override
    public ItemStack func_70298_a(int i, int n) {
        if (i == 0) return super.func_70298_a(0, n);
        if (stored == null || count <= 0) return null;
        int k = Math.min(n, Math.min(count, stored.func_77976_d()));
        ItemStack s = stored.func_77946_l();
        s.field_77994_a = k;
        count -= k;
        func_70296_d();
        return s;
    }

    @Override public ItemStack func_70304_b(int i) { return i == 0 ? super.func_70304_b(0) : null; }

    @Override
    public void func_70299_a(int i, ItemStack s) {
        if (i == 0) { inv[0] = s; func_70296_d(); return; }
        int shown = stored == null ? 0 : Math.min(count, stored.func_77976_d());
        if (s != null && (stored == null || count == 0)) { stored = s.func_77946_l(); stored.field_77994_a = 1; }
        count = Math.max(0, count - shown + (s == null ? 0 : s.field_77994_a));
        func_70296_d();
    }

    @Override public void func_70296_d() { absorb(); if (count <= 0) { count = 0; } super.func_70296_d(); }

    @Override public void func_145845_h() { if (!field_145850_b.field_72995_K && inv[0] != null) absorb(); }

    @Override public boolean func_94041_b(int i, ItemStack s) { return i == 0 ? accepts(s) : stored != null && Util.same(s, stored); }
    private static final int[] SLOTS = { 0, 1 };
    @Override public int[] func_94128_d(int side) { return SLOTS; }
    @Override public boolean func_102007_a(int slot, ItemStack s, int side) { return slot == 0 && accepts(s); }
    @Override public boolean func_102008_b(int slot, ItemStack s, int side) { return slot == 1 && side == 0; }

    public void writeContents(NBTTagCompound c) {
        if (stored != null && count > 0) { c.func_74782_a("Item", stored.func_77955_b(new NBTTagCompound())); c.func_74768_a("Count", count); }
    }

    public void readContents(NBTTagCompound c) {
        stored = c.func_74764_b("Item") ? ItemStack.func_77949_a(c.func_74775_l("Item")) : null;
        count = stored == null ? 0 : Math.max(0, c.func_74762_e("Count"));
        if (stored != null) stored.field_77994_a = 1;
    }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); readContents(t); }
    @Override public void func_145841_b(NBTTagCompound t) { super.func_145841_b(t); writeContents(t); }
}
