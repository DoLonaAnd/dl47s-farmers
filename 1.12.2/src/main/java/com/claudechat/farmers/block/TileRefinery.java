package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.Util;
import com.claudechat.farmers.crop.Crops;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.oredict.OreDictionary;

/** Turns plant matter into biofuel. */
public class TileRefinery extends TileInv implements ITickable {
    public static final int IN = 0, CAN_IN = 1, CAN_OUT = 2, TIME = 20;
    public final FluidTank tank = new FluidTank(8000);
    public int progress;

    public TileRefinery() { super(3); tank.setCanFill(false); }

    /** Biofuel (mB) made from one of this item, 0 when it is not plant matter. */
    public static int value(ItemStack s) {
        if (s.func_190926_b()) return 0;
        Item i = s.func_77973_b();
        Block b = Block.func_149634_a(i);
        if (b == Blocks.field_150407_cf) return 540;
        if (b == Blocks.field_150440_ba) return 135;
        if (b == Blocks.field_150423_aK) return 120;
        if (b == Blocks.field_150345_g) return 40;
        if (b == Blocks.field_150362_t || b == Blocks.field_150361_u) return 10;
        if (b == Blocks.field_150434_aF) return 40;
        if (b == Blocks.field_150329_H || b == Blocks.field_150395_bd || b == Blocks.field_150392_bi) return 10;
        if (b == Blocks.field_150338_P || b == Blocks.field_150337_Q) return 30;
        if (i == Items.field_151015_O || i == Items.field_151172_bF || i == Items.field_151174_bG || i == Items.field_151034_e
                || i == Items.field_151170_bI || i == Items.field_185164_cV) return 60;
        if (i == Items.field_151120_aE) return 40;
        if (i == Items.field_151075_bm) return 40;
        if (i == Items.field_151127_ba) return 15;
        if (i == Items.field_151014_N || i == Items.field_151080_bb || i == Items.field_151081_bc || i == Items.field_185163_cU) return 20;
        int mine = Crops.fuelValue(i);
        if (mine > 0) return mine;
        for (int id : OreDictionary.getOreIDs(s)) {
            String n = OreDictionary.getOreName(id);
            if (n.equals("treeSapling")) return 40;
            if (n.equals("treeLeaves")) return 10;
            if (n.startsWith("crop")) return 60;
            if (n.startsWith("seed") || n.equals("listAllseed")) return 20;
        }
        if (i instanceof IPlantable) return 20;
        return 0;
    }

    static boolean emptyContainer(ItemStack s) {
        if (s.func_190926_b()) return false;
        ItemStack one = s.func_77946_l(); one.func_190920_e(1);
        IFluidHandlerItem h = FluidUtil.getFluidHandler(one);
        return h != null && h.fill(new FluidStack(Farmers.biofuel, 1000), false) > 0;
    }

    @Override
    public boolean valid(int slot, ItemStack s) {
        if (slot == IN) return value(s) > 0;
        if (slot == CAN_IN) return emptyContainer(s);
        return true;
    }

    @Override
    public void func_73660_a() {
        if (func_145831_w().field_72995_K) return;
        int v = value(inv.getStackInSlot(IN));
        if (v > 0 && tank.getCapacity() - tank.getFluidAmount() >= v) {
            if (++progress >= TIME) {
                progress = 0;
                tank.fillInternal(new FluidStack(Farmers.biofuel, v), true);
                inv.extractItem(IN, 1, false);
            }
        } else progress = 0;
        fillCan();
    }

    private void fillCan() {
        ItemStack empty = inv.getStackInSlot(CAN_IN);
        if (empty.func_190926_b() || tank.getFluidAmount() <= 0) return;
        ItemStack one = empty.func_77946_l(); one.func_190920_e(1);
        IFluidHandlerItem h = FluidUtil.getFluidHandler(one);
        if (h == null) return;
        int want = h.fill(new FluidStack(Farmers.biofuel, Integer.MAX_VALUE), false);
        if (want <= 0 || want > tank.getFluidAmount()) return;   // only fill whole containers
        h.fill(new FluidStack(Farmers.biofuel, want), true);
        ItemStack full = h.getContainer();
        ItemStack out = inv.getStackInSlot(CAN_OUT);
        if (!out.func_190926_b() && !(Util.same(out, full) && out.func_190916_E() + full.func_190916_E() <= out.func_77976_d())) return;
        tank.drainInternal(want, true);
        inv.extractItem(CAN_IN, 1, false);
        if (out.func_190926_b()) inv.setStackInSlot(CAN_OUT, full);
        else { ItemStack o = out.func_77946_l(); o.func_190917_f(full.func_190916_E()); inv.setStackInSlot(CAN_OUT, o); }
    }

    @Override protected IItemHandler pipes(EnumFacing f) {
        if (f == EnumFacing.DOWN) return new RangedWrapper(inv, CAN_OUT, CAN_OUT + 1);
        return new RangedWrapper(inv, IN, CAN_OUT) { @Override public ItemStack extractItem(int slot, int amount, boolean sim) { return ItemStack.field_190927_a; } };
    }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); tank.readFromNBT(t.func_74775_l("Tank")); progress = t.func_74762_e("Progress"); }
    @Override public NBTTagCompound func_189515_b(NBTTagCompound t) { super.func_189515_b(t); t.func_74782_a("Tank", tank.writeToNBT(new NBTTagCompound())); t.func_74768_a("Progress", progress); return t; }

    @Override public boolean hasCapability(Capability<?> c, EnumFacing f) { return c == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(c, f); }
    @Override public <T> T getCapability(Capability<T> c, EnumFacing f) {
        return c == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY ? CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(tank) : super.getCapability(c, f);
    }
}
