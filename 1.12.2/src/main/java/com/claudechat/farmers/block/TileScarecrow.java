package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TileScarecrow extends TileEntity implements ITickable {
    private static final Set<TileScarecrow> ALL = Collections.newSetFromMap(new WeakHashMap<TileScarecrow, Boolean>());
    private boolean registered;
    private int timer;

    public static synchronized boolean protects(World w, double x, double y, double z) {
        int r = Farmers.SCARECROW_RADIUS;
        for (TileScarecrow t : ALL) {
            if (t.func_145831_w() != w || t.func_145837_r()) continue;
            BlockPos p = t.field_174879_c;
            if (Math.abs(x - (p.func_177958_n() + 0.5)) <= r + 0.5 && Math.abs(z - (p.func_177952_p() + 0.5)) <= r + 0.5 && Math.abs(y - p.func_177956_o()) <= 4) return true;
        }
        return false;
    }

    private static synchronized void set(TileScarecrow t, boolean on) { if (on) ALL.add(t); else ALL.remove(t); }

    @Override public void func_145843_s() { super.func_145843_s(); set(this, false); registered = false; }
    @Override public void onChunkUnload() { set(this, false); registered = false; }

    @Override
    public void func_73660_a() {
        World w = func_145831_w();
        if (w.field_72995_K) return;
        if (!registered) { set(this, true); registered = true; }
        if (++timer < 10) return;
        timer = 0;
        int r = Farmers.SCARECROW_RADIUS;
        BlockPos p = field_174879_c;
        AxisAlignedBB box = new AxisAlignedBB(p.func_177958_n() - r, p.func_177956_o() - 4, p.func_177952_p() - r, p.func_177958_n() + r + 1, p.func_177956_o() + 5, p.func_177952_p() + r + 1);
        List<EntityLiving> list = w.func_72872_a(EntityLiving.class, box);
        for (EntityLiving e : list) {
            boolean push;
            if (e instanceof IMob) push = true;
            else if (e instanceof EntityAnimal) {
                if (e instanceof EntityTameable && ((EntityTameable) e).func_70909_n()) continue;
                if (e.func_110167_bD()) continue;
                push = inField(w, e);
            } else continue;
            if (!push) continue;
            double dx = e.field_70165_t - (p.func_177958_n() + 0.5), dz = e.field_70161_v - (p.func_177952_p() + 0.5);
            double d = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
            e.field_70159_w += dx / d * 0.4;
            e.field_70179_y += dz / d * 0.4;
            e.field_70160_al = true;
        }
    }

    private static boolean inField(World w, Entity e) {
        BlockPos p = new BlockPos(e.field_70165_t, e.field_70163_u, e.field_70161_v);
        Block at = w.func_180495_p(p).func_177230_c(), below = w.func_180495_p(p.func_177977_b()).func_177230_c();
        return below == Blocks.field_150458_ak || at == Blocks.field_150458_ak || (at instanceof BlockBush && below == Blocks.field_150458_ak);
    }
}
