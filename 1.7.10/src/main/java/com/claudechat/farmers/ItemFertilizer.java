package com.claudechat.farmers;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Better bone meal: grows every plant in a 5x5 area (two growth steps each). */
public class ItemFertilizer extends Item {
    public static final int RADIUS = 2, TRACTOR_USES = 8;

    public ItemFertilizer() { func_111206_d(Farmers.MODID + ":fertilizer"); }

    static boolean target(Block b) {
        return b instanceof IGrowable && !(b instanceof BlockGrass || b instanceof BlockTallGrass || b instanceof BlockDoublePlant);
    }

    @Override
    public boolean func_77648_a(ItemStack s, EntityPlayer p, World w, int x, int y, int z, int side, float hx, float hy, float hz) {
        boolean any = false;
        for (int dx = -RADIUS; dx <= RADIUS; dx++)
            for (int dz = -RADIUS; dz <= RADIUS; dz++)
                for (int dy = -1; dy <= 1; dy++) {
                    int bx = x + dx, by = y + dy, bz = z + dz;
                    Block b = w.func_147439_a(bx, by, bz);
                    if (!target(b)) continue;
                    IGrowable g = (IGrowable) b;
                    if (!g.func_149851_a(w, bx, by, bz, w.field_72995_K)) continue;
                    any = true;
                    if (w.field_72995_K) continue;
                    for (int k = 0; k < 2; k++) {
                        if (!(w.func_147439_a(bx, by, bz) instanceof IGrowable)) break;
                        g = (IGrowable) w.func_147439_a(bx, by, bz);
                        if (!g.func_149851_a(w, bx, by, bz, false)) break;
                        if (g.func_149852_a(w, w.field_73012_v, bx, by, bz)) g.func_149853_b(w, w.field_73012_v, bx, by, bz);
                    }
                    w.func_72926_e(2005, bx, by, bz, 0);
                }
        if (any && !w.field_72995_K && !p.field_71075_bZ.field_75098_d) s.field_77994_a--;
        return any;
    }

    @Override @SuppressWarnings({ "rawtypes", "unchecked" })
    public void func_77624_a(ItemStack s, EntityPlayer p, List l, boolean adv) {
        l.add("§7右クリックで周り5×5の作物を2段階ずつ育てる");
        l.add("§7肥料散布機に入れると1個で " + TRACTOR_USES + " か所に使える");
    }
}
