package com.claudechat.farmers.block;

import cofh.api.energy.IEnergyHandler;
import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.tractor.EntityTractor;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/** Stores RF and biofuel and fills tractors parked next to it. */
public class TileStation extends TileEntity implements IEnergyHandler, IFluidHandler {
    public int energy;
    public final FluidTank tank = new FluidTank(Farmers.STATION[1]);
    private int timer;

    @Override
    public void func_145845_h() {
        if (field_145850_b.field_72995_K || (++timer % 5) != 0) return;
        if (energy <= 0 && tank.getFluidAmount() <= 0) return;
        AxisAlignedBB box = AxisAlignedBB.func_72330_a(field_145851_c - 2, field_145848_d - 1, field_145849_e - 2, field_145851_c + 3, field_145848_d + 3, field_145849_e + 3);
        @SuppressWarnings("unchecked")
        List<EntityTractor> list = field_145850_b.func_72872_a(EntityTractor.class, box);
        for (EntityTractor t : list) {
            if (energy > 0) energy -= t.addEnergy(Math.min(energy, Farmers.STATION[2] * 5));
            int mb = Math.min(tank.getFluidAmount(), Farmers.STATION[3] * 5);
            if (mb > 0) {
                int room = (Farmers.TRACTOR[0] - t.energy) / Farmers.TRACTOR[3];
                mb = Math.min(mb, room);
                if (mb > 0) { t.addEnergy(mb * Farmers.TRACTOR[3]); tank.drain(mb, true); }
            }
        }
        func_70296_d();
    }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); energy = t.func_74762_e("Energy"); tank.readFromNBT(t.func_74775_l("Tank")); }
    @Override public void func_145841_b(NBTTagCompound t) { super.func_145841_b(t); t.func_74768_a("Energy", energy); t.func_74782_a("Tank", tank.writeToNBT(new NBTTagCompound())); }

    // RF in
    @Override public boolean canConnectEnergy(ForgeDirection from) { return true; }
    @Override public int receiveEnergy(ForgeDirection from, int max, boolean sim) {
        int n = Math.max(0, Math.min(max, Farmers.STATION[0] - energy));
        if (!sim) energy += n;
        return n;
    }
    @Override public int extractEnergy(ForgeDirection from, int max, boolean sim) { return 0; }
    @Override public int getEnergyStored(ForgeDirection from) { return energy; }
    @Override public int getMaxEnergyStored(ForgeDirection from) { return Farmers.STATION[0]; }

    // biofuel in
    @Override public int fill(ForgeDirection from, FluidStack f, boolean doFill) { return f != null && f.getFluid() == Farmers.biofuel ? tank.fill(f, doFill) : 0; }
    @Override public FluidStack drain(ForgeDirection from, FluidStack f, boolean doDrain) { return null; }
    @Override public FluidStack drain(ForgeDirection from, int max, boolean doDrain) { return null; }
    @Override public boolean canFill(ForgeDirection from, Fluid f) { return f == Farmers.biofuel; }
    @Override public boolean canDrain(ForgeDirection from, Fluid f) { return false; }
    @Override public FluidTankInfo[] getTankInfo(ForgeDirection from) { return new FluidTankInfo[] { tank.getInfo() }; }
}
