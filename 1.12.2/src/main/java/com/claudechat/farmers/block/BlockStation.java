package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.Util;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockStation extends BlockMachine {
    public BlockStation() { super(Material.field_151573_f, -1); }
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileStation(); }

    @Override
    public boolean func_180639_a(World w, BlockPos pos, IBlockState s, EntityPlayer p, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (w.field_72995_K || hand != EnumHand.MAIN_HAND) return true;
        TileEntity te = w.func_175625_s(pos);
        if (te instanceof TileStation) {
            TileStation t = (TileStation) te;
            msg(p, "§e給油・充電スタンド§7  RF: §c" + Util.fmt(t.energy) + "§7 / " + Util.fmt(Farmers.STATION[0])
                    + "  バイオ燃料: §6" + Util.fmt(t.tank.getFluidAmount()) + "§7 / " + Util.fmt(t.tank.getCapacity()) + " mB");
        }
        return true;
    }

    @Override
    public void info(List<String> l) {
        l.add("§7RF/FE（ケーブル）とバイオ燃料（パイプ）をためて、");
        l.add("§72マス以内に止めたトラクターに自動で補給する");
        l.add("§7RF " + Util.fmt(Farmers.STATION[2]) + " RF/t、バイオ燃料 " + Farmers.STATION[3] + " mB/t。右クリックで残量表示");
    }
}
