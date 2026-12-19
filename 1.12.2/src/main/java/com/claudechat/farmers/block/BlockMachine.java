package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.InfoBlock;
import com.claudechat.farmers.Util;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

/** Machine block: optional GUI, drops its inventory when broken. */
public abstract class BlockMachine extends BlockContainer implements InfoBlock {
    protected final int gui;

    protected BlockMachine(Material m, int gui) {
        super(m);
        this.gui = gui;
        func_149711_c(2.5F);
        func_149752_b(10F);
        func_149672_a(m == Material.field_151575_d ? SoundType.field_185848_a : SoundType.field_185852_e);
    }

    @Override public EnumBlockRenderType func_149645_b(IBlockState s) { return EnumBlockRenderType.MODEL; }

    @Override
    public boolean func_180639_a(World w, BlockPos pos, IBlockState s, EntityPlayer p, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (gui < 0) return false;
        if (!w.field_72995_K) p.openGui(Farmers.instance, gui, w, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
        return true;
    }

    @Override
    public void func_180663_b(World w, BlockPos pos, IBlockState s) {
        TileEntity te = w.func_175625_s(pos);
        if (te != null && dropsInventory() && te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (h != null) Util.dropAll(w, pos, h);
        }
        super.func_180663_b(w, pos, s);
    }

    protected boolean dropsInventory() { return true; }

    protected static void msg(EntityPlayer p, String s) { p.func_145747_a(new TextComponentString(s)); }
}
