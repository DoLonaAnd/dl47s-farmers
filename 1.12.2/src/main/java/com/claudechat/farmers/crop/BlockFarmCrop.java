package com.claudechat.farmers.crop;

import java.util.Random;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** 8-stage crop drawn with 4 textures. Rice only grows with water nearby. */
public class BlockFarmCrop extends BlockCrops {
    final boolean needsWater;
    Item seed, crop;

    public BlockFarmCrop(boolean needsWater) { this.needsWater = needsWater; }

    @Override protected Item func_149866_i() { return seed; }
    @Override protected Item func_149865_P() { return crop; }

    /** Water within 4 blocks at the farmland level. */
    static boolean water(World w, BlockPos p) {
        for (int dx = -4; dx <= 4; dx++)
            for (int dz = -4; dz <= 4; dz++)
                for (int dy = -1; dy <= 0; dy++)
                    if (w.func_180495_p(p.func_177982_a(dx, dy, dz)).func_185904_a() == Material.field_151586_h) return true;
        return false;
    }

    @Override
    public void func_180650_b(World w, BlockPos p, IBlockState s, Random r) {
        if (needsWater && !water(w, p.func_177977_b())) { func_176475_e(w, p, s); return; }
        super.func_180650_b(w, p, s, r);
    }
}
