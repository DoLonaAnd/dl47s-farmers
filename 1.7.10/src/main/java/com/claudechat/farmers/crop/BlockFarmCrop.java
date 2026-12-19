package com.claudechat.farmers.crop;

import com.claudechat.farmers.Farmers;
import java.util.Random;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** 8-stage crop drawn with 4 textures. Rice only grows with water nearby. */
public class BlockFarmCrop extends BlockCrops {
    final String name;
    final boolean needsWater;
    Item seed, crop;
    private IIcon[] icons;

    public BlockFarmCrop(String name, boolean needsWater) {
        this.name = name;
        this.needsWater = needsWater;
        func_149658_d(Farmers.MODID + ":" + name);
    }

    @Override protected Item func_149866_i() { return seed; }
    @Override protected Item func_149865_P() { return crop; }

    @Override
    public void func_149651_a(IIconRegister r) {
        icons = new IIcon[4];
        for (int i = 0; i < 4; i++) icons[i] = r.func_94245_a(Farmers.MODID + ":" + name + "_stage_" + i);
    }

    @Override
    public IIcon func_149691_a(int side, int meta) {
        if (meta < 0 || meta > 7) meta = 7;
        return icons[meta >= 7 ? 3 : meta * 3 / 7];
    }

    /** Water within 4 blocks at the farmland level. */
    static boolean water(World w, int x, int y, int z) {
        for (int dx = -4; dx <= 4; dx++)
            for (int dz = -4; dz <= 4; dz++)
                for (int dy = -1; dy <= 0; dy++)
                    if (w.func_147439_a(x + dx, y + dy, z + dz).func_149688_o() == Material.field_151586_h) return true;
        return false;
    }

    @Override
    public void func_149674_a(World w, int x, int y, int z, Random r) {
        if (needsWater && !water(w, x, y - 1, z)) return;
        super.func_149674_a(w, x, y, z, r);
    }
}
