package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Every 2 seconds gives a few extra growth ticks to plants around it and wets farmland. */
public class TileSprinkler extends TileEntity implements IFluidHandler {
    public final FluidTank tank = new FluidTank(4000);
    public boolean active;
    private int timer;

    public boolean nextToWater() {
        World w = field_145850_b;
        for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) {
            int x = field_145851_c + d.offsetX, y = field_145848_d + d.offsetY, z = field_145849_e + d.offsetZ;
            Block b = w.func_147439_a(x, y, z);
            if ((b == Blocks.field_150355_j || b == Blocks.field_150358_i) && w.func_72805_g(x, y, z) == 0) return true;
        }
        return false;
    }

    private boolean water(boolean free) {
        if (free) return true;
        int need = Farmers.SPRINKLER[2];
        if (need <= 0) return true;
        if (tank.getFluidAmount() < need) return false;
        tank.drain(need, true);
        return true;
    }

    @Override
    public void func_145845_h() {
        World w = field_145850_b;
        if (w.field_72995_K || ++timer < 40) return;
        timer = 0;
        boolean free = nextToWater();
        boolean on = free || tank.getFluidAmount() >= Math.max(1, Farmers.SPRINKLER[2]);
        if (on) {
            int r = Farmers.SPRINKLER[0];
            for (int k = 0; k < Farmers.SPRINKLER[1]; k++) {
                int x = field_145851_c + w.field_73012_v.nextInt(r * 2 + 1) - r, z = field_145849_e + w.field_73012_v.nextInt(r * 2 + 1) - r;
                for (int y = field_145848_d + 1; y >= field_145848_d - 2; y--) {
                    Block b = w.func_147439_a(x, y, z);
                    if (b == Blocks.field_150458_ak) {
                        if (w.func_72805_g(x, y, z) < 7) w.func_72921_c(x, y, z, 7, 2);
                        continue;
                    }
                    if (!b.func_149653_t() || b instanceof BlockGrass || !(b instanceof IPlantable || b instanceof IGrowable)) continue;
                    if (!water(free)) break;
                    b.func_149674_a(w, x, y, z, w.field_73012_v);
                    break;
                }
            }
        }
        if (on != active) {
            active = on;
            w.func_72921_c(field_145851_c, field_145848_d, field_145849_e, on ? 1 : 0, 2);
        }
    }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); tank.readFromNBT(t.func_74775_l("Tank")); }
    @Override public void func_145841_b(NBTTagCompound t) { super.func_145841_b(t); t.func_74782_a("Tank", tank.writeToNBT(new NBTTagCompound())); }

    // water in through pipes
    @Override public int fill(ForgeDirection from, FluidStack f, boolean doFill) { return f != null && f.getFluid() == FluidRegistry.WATER ? tank.fill(f, doFill) : 0; }
    @Override public FluidStack drain(ForgeDirection from, FluidStack f, boolean doDrain) { return null; }
    @Override public FluidStack drain(ForgeDirection from, int max, boolean doDrain) { return null; }
    @Override public boolean canFill(ForgeDirection from, Fluid f) { return f == FluidRegistry.WATER; }
    @Override public boolean canDrain(ForgeDirection from, Fluid f) { return false; }
    @Override public FluidTankInfo[] getTankInfo(ForgeDirection from) { return new FluidTankInfo[] { tank.getInfo() }; }
}
