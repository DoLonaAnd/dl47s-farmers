package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockScarecrow extends BlockMachine {
    private static final AxisAlignedBB BOX = new AxisAlignedBB(0.2, 0, 0.2, 0.8, 1, 0.8);

    public BlockScarecrow() { super(Material.field_151575_d, -1); }

    @Override public AxisAlignedBB func_185496_a(IBlockState s, IBlockAccess w, BlockPos p) { return BOX; }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
    @Override public BlockRenderLayer func_180664_k() { return BlockRenderLayer.CUTOUT; }
    @Override public BlockFaceShape func_193383_a(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return BlockFaceShape.UNDEFINED; }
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
