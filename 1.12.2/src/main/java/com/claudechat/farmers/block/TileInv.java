package com.claudechat.farmers.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/** Tile entity with an item inventory (pipes see {@link #pipes(EnumFacing)}). */
public abstract class TileInv extends TileEntity {
    public final ItemStackHandler inv;

    protected TileInv(int size) {
        inv = new ItemStackHandler(size) {
            @Override public boolean isItemValid(int slot, ItemStack s) { return valid(slot, s); }
            @Override public ItemStack insertItem(int slot, ItemStack s, boolean sim) { return s.func_190926_b() || valid(slot, s) ? super.insertItem(slot, s, sim) : s; }
            @Override protected void onContentsChanged(int slot) { func_70296_d(); }
        };
    }

    public abstract boolean valid(int slot, ItemStack s);
    /** What pipes / hoppers on a side see (default: the whole inventory). */
    protected IItemHandler pipes(EnumFacing f) { return inv; }

    public boolean usableBy(EntityPlayer p) { return func_145831_w().func_175625_s(field_174879_c) == this && p.func_174831_c(field_174879_c) <= 64; }

    @Override public void func_145839_a(NBTTagCompound t) {
        super.func_145839_a(t);
        if (t.func_74764_b("Inv")) { NBTTagCompound c = t.func_74775_l("Inv").func_74737_b(); c.func_74768_a("Size", inv.getSlots()); inv.deserializeNBT(c); }
    }
    @Override public NBTTagCompound func_189515_b(NBTTagCompound t) { super.func_189515_b(t); t.func_74782_a("Inv", inv.serializeNBT()); return t; }

    @Override public boolean hasCapability(Capability<?> c, EnumFacing f) { return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(c, f); }
    @Override public <T> T getCapability(Capability<T> c, EnumFacing f) {
        return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(f == null ? inv : pipes(f)) : super.getCapability(c, f);
    }
}
