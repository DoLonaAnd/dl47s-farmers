package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

/** Every 2 seconds gives a few extra growth ticks to plants around it and wets farmland. */
public class TileSprinkler extends TileEntity implements ITickable {
    public final FluidTank tank = new FluidTank(4000) {
        @Override public boolean canFillFluidType(FluidStack f) { return f != null && f.getFluid() == FluidRegistry.WATER; }
    };
    public boolean active;
    private int timer;

    public TileSprinkler() { tank.setCanDrain(false); }

    public boolean nextToWater() {
        World w = func_145831_w();
        for (EnumFacing f : EnumFacing.values()) {
            IBlockState s = w.func_180495_p(field_174879_c.func_177972_a(f));
            if (s.func_185904_a() == Material.field_151586_h && s.func_177230_c().func_176201_c(s) == 0) return true;
        }
        return false;
    }

    private boolean water(boolean free) {
        if (free || Farmers.SPRINKLER[2] <= 0) return true;
        if (tank.getFluidAmount() < Farmers.SPRINKLER[2]) return false;
        tank.drainInternal(Farmers.SPRINKLER[2], true);
        return true;
    }

    @Override
    public void func_73660_a() {
        World w = func_145831_w();
        if (w.field_72995_K || ++timer < 40) return;
        timer = 0;
        boolean free = nextToWater();
        boolean on = free || tank.getFluidAmount() >= Math.max(1, Farmers.SPRINKLER[2]);
        if (on) {
            int r = Farmers.SPRINKLER[0];
            for (int k = 0; k < Farmers.SPRINKLER[1]; k++) {
                int dx = w.field_73012_v.nextInt(r * 2 + 1) - r, dz = w.field_73012_v.nextInt(r * 2 + 1) - r;
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos p = field_174879_c.func_177982_a(dx, dy, dz);
                    IBlockState s = w.func_180495_p(p);
                    Block b = s.func_177230_c();
                    if (b == Blocks.field_150458_ak) {
                        if (s.func_177229_b(BlockFarmland.field_176531_a) < 7) w.func_180501_a(p, s.func_177226_a(BlockFarmland.field_176531_a, 7), 2);
                        continue;
                    }
                    if (!b.func_149653_t() || b instanceof BlockGrass || !(b instanceof IPlantable || b instanceof IGrowable)) continue;
                    if (!water(free)) break;
                    b.func_180650_b(w, p, s, w.field_73012_v);
                    break;
                }
            }
        }
        if (on != active) {
            active = on;
            IBlockState s = w.func_180495_p(field_174879_c);
            if (s.func_177230_c() instanceof BlockSprinkler) w.func_180501_a(field_174879_c, s.func_177226_a(BlockSprinkler.ACTIVE, on), 3);
        }
    }

    @Override public boolean shouldRefresh(World w, BlockPos p, IBlockState a, IBlockState b) { return a.func_177230_c() != b.func_177230_c(); }

    @Override public void func_145839_a(NBTTagCompound t) { super.func_145839_a(t); tank.readFromNBT(t.func_74775_l("Tank")); active = t.func_74767_n("Active"); }
    @Override public NBTTagCompound func_189515_b(NBTTagCompound t) { super.func_189515_b(t); t.func_74782_a("Tank", tank.writeToNBT(new NBTTagCompound())); t.func_74757_a("Active", active); return t; }

    @Override public boolean hasCapability(Capability<?> c, EnumFacing f) { return c == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(c, f); }
    @Override public <T> T getCapability(Capability<T> c, EnumFacing f) {
        return c == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY ? CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(tank) : super.getCapability(c, f);
    }
}
