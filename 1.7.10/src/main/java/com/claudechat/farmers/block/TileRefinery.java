package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.crop.Crops;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import net.minecraftforge.oredict.OreDictionary;

/** Turns plant matter into biofuel. */
public class TileRefinery extends TileInv implements IFluidHandler {
    public static final int IN = 0, CAN_IN = 1, CAN_OUT = 2, TIME = 20;
    public final FluidTank tank = new FluidTank(8000);
    public int progress;

    public TileRefinery() { super(3); }

    /** Biofuel (mB) made from one of this item, 0 when it is not plant matter. */
    public static int value(ItemStack s) {
        if (s == null) return 0;
        Item i = s.func_77973_b();
        Block b = Block.func_149634_a(i);
        if (b == Blocks.field_150407_cf) return 540;                       // hay bale
        if (b == Blocks.field_150440_ba) return 135;                       // melon block
        if (b == Blocks.field_150423_aK) return 120;                       // pumpkin
        if (b == Blocks.field_150345_g) return 40;                         // sapling
        if (b == Blocks.field_150362_t || b == Blocks.field_150361_u) return 10; // leaves
        if (b == Blocks.field_150434_aF) return 40;                        // cactus
        if (b == Blocks.field_150329_H || b == Blocks.field_150395_bd || b == Blocks.field_150392_bi) return 10; // grass, vines, lily pad
        if (b == Blocks.field_150338_P || b == Blocks.field_150337_Q) return 30; // mushrooms
        if (i == Items.field_151015_O || i == Items.field_151172_bF || i == Items.field_151174_bG || i == Items.field_151034_e
                || i == Items.field_151170_bI) return 60;                  // wheat, carrot, potato, apple, poisonous potato
        if (i == Items.field_151120_aE) return 40;                         // sugar cane
        if (i == Items.field_151075_bm) return 40;                         // nether wart
        if (i == Items.field_151127_ba) return 15;                         // melon slice
        if (i == Items.field_151014_N || i == Items.field_151080_bb || i == Items.field_151081_bc) return 20; // seeds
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

    @Override
    public void func_145845_h() {
        if (field_145850_b.field_72995_K) return;
        int v = value(inv[IN]);
        if (v > 0 && tank.getCapacity() - tank.getFluidAmount() >= v) {
            if (++progress >= TIME) {
                progress = 0;
                tank.fill(new FluidStack(Farmers.biofuel, v), true);
                func_70298_a(IN, 1);
            }
        } else progress = 0;
        fillCan();
    }

    private void fillCan() {
        ItemStack empty = inv[CAN_IN];
        if (empty == null || tank.getFluidAmount() <= 0) return;
        ItemStack one = empty.func_77946_l(); one.field_77994_a = 1;
        ItemStack full = FluidContainerRegistry.fillFluidContainer(tank.getFluid(), one);
        if (full == null) return;
        FluidStack f = FluidContainerRegistry.getFluidForFilledItem(full);
        if (f == null || f.amount > tank.getFluidAmount()) return;
        ItemStack out = inv[CAN_OUT];
        if (out != null && !(com.claudechat.farmers.Util.same(out, full) && out.field_77994_a < out.func_77976_d())) return;
        tank.drain(f.amount, true);
        func_70298_a(CAN_IN, 1);
        if (out == null) inv[CAN_OUT] = full; else out.field_77994_a++;
        func_70296_d();
    }

    @Override
    public boolean func_94041_b(int i, ItemStack s) {
        if (i == IN) return value(s) > 0;
        if (i == CAN_IN) return FluidContainerRegistry.isEmptyContainer(s);
        return false;
    }

    private static final int[] TOP = { IN, CAN_IN }, BOTTOM = { CAN_OUT };
    @Override public int[] func_94128_d(int side) { return side == 0 ? BOTTOM : TOP; }
    @Override public boolean func_102007_a(int slot, ItemStack s, int side) { return slot != CAN_OUT && func_94041_b(slot, s); }
    @Override public boolean func_102008_b(int slot, ItemStack s, int side) { return slot == CAN_OUT; }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); tank.readFromNBT(t.func_74775_l("Tank")); progress = t.func_74762_e("Progress"); }
    @Override public void func_145841_b(NBTTagCompound t) { super.func_145841_b(t); t.func_74782_a("Tank", tank.writeToNBT(new NBTTagCompound())); t.func_74768_a("Progress", progress); }

    @Override public int fill(ForgeDirection from, FluidStack f, boolean doFill) { return 0; }
    @Override public FluidStack drain(ForgeDirection from, FluidStack f, boolean doDrain) {
        return f != null && f.getFluid() == Farmers.biofuel ? tank.drain(f.amount, doDrain) : null;
    }
    @Override public FluidStack drain(ForgeDirection from, int max, boolean doDrain) { return tank.drain(max, doDrain); }
    @Override public boolean canFill(ForgeDirection from, Fluid f) { return false; }
    @Override public boolean canDrain(ForgeDirection from, Fluid f) { return f == null || f == Farmers.biofuel; }
    @Override public FluidTankInfo[] getTankInfo(ForgeDirection from) { return new FluidTankInfo[] { tank.getInfo() }; }
}
