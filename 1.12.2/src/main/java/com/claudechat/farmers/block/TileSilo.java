package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.Util;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

/**
 * Slot 0: input (absorbed into the storage at once). Slot 1: output view of the storage (up to one
 * stack; taking from it takes from the storage).
 */
public class TileSilo extends TileEntity {
    public ItemStack stored = ItemStack.field_190927_a;
    public ItemStack input = ItemStack.field_190927_a;
    public int count;

    public boolean accepts(ItemStack s) {
        return !s.func_190926_b() && count < Farmers.SILO_CAPACITY && (stored.func_190926_b() || count == 0 || Util.same(s, stored));
    }

    private int add(ItemStack s, int max, boolean sim) {
        if (!accepts(s)) return 0;
        int n = Math.min(max, Farmers.SILO_CAPACITY - count);
        if (!sim && n > 0) {
            if (stored.func_190926_b() || count == 0) { stored = s.func_77946_l(); stored.func_190920_e(1); }
            count += n;
            func_70296_d();
        }
        return n;
    }

    /** Put all items of the held kind from the player's inventory. */
    public void putFrom(EntityPlayer p, ItemStack held) {
        ItemStack kind = held.func_77946_l();
        for (int i = 0; i < p.field_71071_by.func_70302_i_() && count < Farmers.SILO_CAPACITY; i++) {
            ItemStack s = p.field_71071_by.func_70301_a(i);
            if (!Util.same(s, kind)) continue;
            s.func_190918_g(add(s, s.func_190916_E(), false));
        }
        p.field_71069_bz.func_75142_b();
    }

    private ItemStack view() {
        if (stored.func_190926_b() || count <= 0) return ItemStack.field_190927_a;
        ItemStack s = stored.func_77946_l();
        s.func_190920_e(Math.min(count, s.func_77976_d()));
        return s;
    }

    private ItemStack take(int n, boolean sim) {
        if (stored.func_190926_b() || count <= 0 || n <= 0) return ItemStack.field_190927_a;
        int k = Math.min(n, Math.min(count, stored.func_77976_d()));
        ItemStack s = stored.func_77946_l();
        s.func_190920_e(k);
        if (!sim) { count -= k; func_70296_d(); }
        return s;
    }

    /** What a GUI slot sees: slot 0 input, slot 1 output view. */
    public final IItemHandlerModifiable gui = new IItemHandlerModifiable() {
        public int getSlots() { return 2; }
        public ItemStack getStackInSlot(int i) { return i == 0 ? input : view(); }
        public ItemStack insertItem(int i, ItemStack s, boolean sim) {
            if (i != 0 || s.func_190926_b()) return s;
            int n = add(s, s.func_190916_E(), sim);
            ItemStack r = s.func_77946_l(); r.func_190918_g(n);
            return r;
        }
        public ItemStack extractItem(int i, int n, boolean sim) { return i == 1 ? take(n, sim) : ItemStack.field_190927_a; }
        public int getSlotLimit(int i) { return 64; }
        public void setStackInSlot(int i, ItemStack s) {
            if (i == 0) {
                input = s;
                if (!s.func_190926_b()) { int n = add(s, s.func_190916_E(), false); input = s.func_77946_l(); input.func_190918_g(n); }
                return;
            }
            int shown = view().func_190916_E();
            if (!s.func_190926_b() && (stored.func_190926_b() || count == 0)) { stored = s.func_77946_l(); stored.func_190920_e(1); }
            count = Math.max(0, count - shown + s.func_190916_E());
            func_70296_d();
        }
    };

    private final IItemHandler pipeIn = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int i) { return ItemStack.field_190927_a; }
        public ItemStack insertItem(int i, ItemStack s, boolean sim) { return gui.insertItem(0, s, sim); }
        public ItemStack extractItem(int i, int n, boolean sim) { return ItemStack.field_190927_a; }
        public int getSlotLimit(int i) { return 64; }
    };
    private final IItemHandler pipeOut = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int i) { return view(); }
        public ItemStack insertItem(int i, ItemStack s, boolean sim) { return s; }
        public ItemStack extractItem(int i, int n, boolean sim) { return take(n, sim); }
        public int getSlotLimit(int i) { return 64; }
    };

    public boolean usableBy(EntityPlayer p) { return func_145831_w().func_175625_s(field_174879_c) == this && p.func_174831_c(field_174879_c) <= 64; }

    public void writeContents(NBTTagCompound c) {
        if (!stored.func_190926_b() && count > 0) { c.func_74782_a("Item", stored.func_77955_b(new NBTTagCompound())); c.func_74768_a("Count", count); }
    }

    public void readContents(NBTTagCompound c) {
        stored = c.func_74764_b("Item") ? new ItemStack(c.func_74775_l("Item")) : ItemStack.field_190927_a;
        count = stored.func_190926_b() ? 0 : Math.max(0, c.func_74762_e("Count"));
        if (!stored.func_190926_b()) stored.func_190920_e(1);
    }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); readContents(t); }
    @Override public NBTTagCompound func_189515_b(NBTTagCompound t) { super.func_189515_b(t); writeContents(t); return t; }

    @Override public boolean hasCapability(Capability<?> c, EnumFacing f) { return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(c, f); }
    @Override public <T> T getCapability(Capability<T> c, EnumFacing f) {
        if (c != CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return super.getCapability(c, f);
        IItemHandler h = f == null ? gui : f == EnumFacing.DOWN ? pipeOut : pipeIn;
        return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(h);
    }
}
