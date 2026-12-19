package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.tractor.EntityTractor;
import java.util.List;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

/** Stores RF and biofuel and fills tractors parked next to it. */
public class TileStation extends TileEntity implements ITickable {
    public int energy;
    public final FluidTank tank = new FluidTank(Farmers.STATION[1]) {
        @Override public boolean canFillFluidType(FluidStack f) { return f != null && f.getFluid() == Farmers.biofuel; }
    };
    private int timer;

    private final IEnergyStorage power = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) {
            int n = Math.max(0, Math.min(max, Farmers.STATION[0] - energy));
            if (!sim && n > 0) { energy += n; func_70296_d(); }
            return n;
        }
        public int extractEnergy(int max, boolean sim) { return 0; }
        public int getEnergyStored() { return energy; }
        public int getMaxEnergyStored() { return Farmers.STATION[0]; }
        public boolean canExtract() { return false; }
        public boolean canReceive() { return true; }
    };

    public TileStation() { tank.setCanDrain(false); }

    @Override
    public void func_73660_a() {
        if (func_145831_w().field_72995_K || (++timer % 5) != 0) return;
        if (energy <= 0 && tank.getFluidAmount() <= 0) return;
        AxisAlignedBB box = new AxisAlignedBB(field_174879_c.func_177982_a(-2, -1, -2), field_174879_c.func_177982_a(3, 3, 3));
        List<EntityTractor> list = func_145831_w().func_72872_a(EntityTractor.class, box);
        for (EntityTractor t : list) {
            if (energy > 0) energy -= t.addEnergy(Math.min(energy, Farmers.STATION[2] * 5));
            int mb = Math.min(tank.getFluidAmount(), Farmers.STATION[3] * 5);
            if (mb > 0) {
                mb = Math.min(mb, (Farmers.TRACTOR[0] - t.energy) / Farmers.TRACTOR[3]);
                if (mb > 0) { t.addEnergy(mb * Farmers.TRACTOR[3]); tank.drainInternal(mb, true); }
            }
        }
        func_70296_d();
    }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); energy = t.func_74762_e("Energy"); tank.readFromNBT(t.func_74775_l("Tank")); }
    @Override public NBTTagCompound func_189515_b(NBTTagCompound t) { super.func_189515_b(t); t.func_74768_a("Energy", energy); t.func_74782_a("Tank", tank.writeToNBT(new NBTTagCompound())); return t; }

    @Override public boolean hasCapability(Capability<?> c, EnumFacing f) {
        return c == CapabilityEnergy.ENERGY || c == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(c, f);
    }
    @Override public <T> T getCapability(Capability<T> c, EnumFacing f) {
        if (c == CapabilityEnergy.ENERGY) return CapabilityEnergy.ENERGY.cast(power);
        if (c == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(tank);
        return super.getCapability(c, f);
    }
}
