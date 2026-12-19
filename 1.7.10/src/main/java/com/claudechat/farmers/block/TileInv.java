package com.claudechat.farmers.block;

import com.claudechat.farmers.Util;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** Tile entity with an item inventory. */
public abstract class TileInv extends TileEntity implements ISidedInventory {
    protected final ItemStack[] inv;

    protected TileInv(int size) { inv = new ItemStack[size]; }

    @Override public int func_70302_i_() { return inv.length; }
    @Override public ItemStack func_70301_a(int i) { return inv[i]; }
    @Override public ItemStack func_70298_a(int i, int n) {
        if (inv[i] == null) return null;
        ItemStack r;
        if (inv[i].field_77994_a <= n) { r = inv[i]; inv[i] = null; }
        else r = inv[i].func_77979_a(n);
        func_70296_d();
        return r;
    }
    @Override public ItemStack func_70304_b(int i) { ItemStack r = inv[i]; inv[i] = null; return r; }
    @Override public void func_70299_a(int i, ItemStack s) { inv[i] = s; func_70296_d(); }
    @Override public String func_145825_b() { return "container.dl47sfarmers"; }
    @Override public boolean func_145818_k_() { return false; }
    @Override public int func_70297_j_() { return 64; }
    @Override public boolean func_70300_a(EntityPlayer p) {
        return field_145850_b.func_147438_o(field_145851_c, field_145848_d, field_145849_e) == this
                && p.func_70092_e(field_145851_c + 0.5, field_145848_d + 0.5, field_145849_e + 0.5) <= 64;
    }
    @Override public void func_70295_k_() {}
    @Override public void func_70305_f() {}

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); Util.load(inv, t.func_150295_c("Items", 10)); }
    @Override public void func_145841_b(NBTTagCompound t) { super.func_145841_b(t); t.func_74782_a("Items", Util.save(inv)); }
}
