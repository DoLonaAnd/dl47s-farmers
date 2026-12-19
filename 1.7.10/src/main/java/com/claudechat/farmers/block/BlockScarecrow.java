package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockScarecrow extends BlockMachine {
    private IIcon icon;

    public BlockScarecrow() {
        super(Material.field_151575_d, "scarecrow", -1);
        func_149676_a(0.2F, 0F, 0.2F, 0.8F, 1F, 0.8F);
    }

    @Override public void func_149651_a(IIconRegister r) { icon = field_149761_L = r.func_94245_a(Farmers.MODID + ":scarecrow"); }
    @Override public IIcon func_149691_a(int s, int meta) { return icon; }
    @Override public boolean func_149662_c() { return false; }
    @Override public boolean func_149686_d() { return false; }
    @Override public int func_149645_b() { return 1; } // crossed planes, like flowers
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileScarecrow(); }

    @Override
    public void info(List<String> l) {
        int d = Farmers.SCARECROW_RADIUS * 2 + 1;
        l.add("§7周り " + d + "×" + d + "（上下4マス）で:");
        l.add("§7・耕地が踏み荒らされない");
        l.add("§7・モンスターが湧かず、近づくと追い払う");
        l.add("§7・畑に入った動物を追い出す（柵の中の家畜はそのまま）");
    }
}
