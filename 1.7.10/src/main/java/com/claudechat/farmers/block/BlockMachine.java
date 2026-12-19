package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.InfoBlock;
import com.claudechat.farmers.Util;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** Simple machine block: top / side / bottom textures, optional GUI, drops its inventory when broken. */
public abstract class BlockMachine extends BlockContainer implements InfoBlock {
    private final String tex;
    private final int gui;
    private IIcon top, side, bottom;

    protected BlockMachine(Material m, String tex, int gui) {
        super(m);
        this.tex = tex;
        this.gui = gui;
        func_149711_c(2.5F);
        func_149752_b(10F);
        func_149672_a(m == Material.field_151575_d ? Block.field_149766_f : Block.field_149777_j);
    }

    @Override
    public void func_149651_a(IIconRegister r) {
        top = r.func_94245_a(Farmers.MODID + ":" + tex + "_top");
        side = r.func_94245_a(Farmers.MODID + ":" + tex + "_side");
        bottom = r.func_94245_a(Farmers.MODID + ":" + bottomTexture());
        field_149761_L = side;
    }

    protected String bottomTexture() { return tex + "_top"; }

    @Override public IIcon func_149691_a(int s, int meta) { return s == 1 ? top : s == 0 ? bottom : side; }

    @Override
    public boolean func_149727_a(World w, int x, int y, int z, EntityPlayer p, int s, float hx, float hy, float hz) {
        if (gui < 0) return false;
        if (!w.field_72995_K) p.openGui(Farmers.instance, gui, w, x, y, z);
        return true;
    }

    @Override
    public void func_149749_a(World w, int x, int y, int z, Block b, int meta) {
        TileEntity te = w.func_147438_o(x, y, z);
        if (te instanceof IInventory && dropsInventory()) Util.dropAll(w, x, y, z, (IInventory) te);
        super.func_149749_a(w, x, y, z, b, meta);
    }

    protected boolean dropsInventory() { return true; }
}
