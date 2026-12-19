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
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileScarecrow extends TileEntity {
    private static final Set<TileScarecrow> ALL = Collections.newSetFromMap(new WeakHashMap<TileScarecrow, Boolean>());
    private boolean registered;
    private int timer;

    /** Is (x, y, z) inside the area of a scarecrow in this world? (server only) */
    public static synchronized boolean protects(World w, double x, double y, double z) {
        int r = Farmers.SCARECROW_RADIUS;
        for (TileScarecrow t : ALL) {
            if (t.field_145850_b != w || t.func_145837_r()) continue;
            if (Math.abs(x - (t.field_145851_c + 0.5)) <= r + 0.5 && Math.abs(z - (t.field_145849_e + 0.5)) <= r + 0.5 && Math.abs(y - t.field_145848_d) <= 4) return true;
        }
        return false;
    }

    private static synchronized void set(TileScarecrow t, boolean on) { if (on) ALL.add(t); else ALL.remove(t); }

    @Override public void func_145843_s() { super.func_145843_s(); set(this, false); registered = false; }
    @Override public void onChunkUnload() { set(this, false); registered = false; }

    @Override
    public void func_145845_h() {
        World w = field_145850_b;
        if (w.field_72995_K) return;
        if (!registered) { set(this, true); registered = true; }
        if (++timer < 10) return;
        timer = 0;
        int r = Farmers.SCARECROW_RADIUS;
        AxisAlignedBB box = AxisAlignedBB.func_72330_a(field_145851_c - r, field_145848_d - 4, field_145849_e - r, field_145851_c + r + 1, field_145848_d + 5, field_145849_e + r + 1);
        @SuppressWarnings("unchecked")
        List<Entity> list = w.func_72872_a(EntityLiving.class, box);
        for (Entity e : list) {
            boolean push;
            if (e instanceof IMob) push = true;
            else if (e instanceof EntityAnimal) {
                if (e instanceof EntityTameable && ((EntityTameable) e).func_70909_n()) continue;
                if (((EntityLiving) e).func_110167_bD()) continue; // on a lead
                push = inField(w, e);
            } else continue;
            if (!push) continue;
            double dx = e.field_70165_t - (field_145851_c + 0.5), dz = e.field_70161_v - (field_145849_e + 0.5);
            double d = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
            e.field_70159_w += dx / d * 0.4;
            e.field_70179_y += dz / d * 0.4;
            e.field_70160_al = true;
        }
    }

    /** Animal standing on farmland or in crops. */
    private static boolean inField(World w, Entity e) {
        int x = MathHelper.func_76128_c(e.field_70165_t), y = MathHelper.func_76128_c(e.field_70163_u), z = MathHelper.func_76128_c(e.field_70161_v);
        Block at = w.func_147439_a(x, y, z), below = w.func_147439_a(x, y - 1, z);
        return below == Blocks.field_150458_ak || at == Blocks.field_150458_ak || (at instanceof BlockBush && (below == Blocks.field_150458_ak));
    }
}
