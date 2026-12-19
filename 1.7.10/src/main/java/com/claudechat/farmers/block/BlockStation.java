package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.Util;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

public class BlockStation extends BlockMachine {
    public BlockStation() { super(Material.field_151573_f, "fuel_station", -1); }
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileStation(); }
    @Override protected String bottomTexture() { return "fuel_station_side"; }

    @Override
    public boolean func_149727_a(World w, int x, int y, int z, EntityPlayer p, int s, float hx, float hy, float hz) {
        if (w.field_72995_K) return true;
        TileEntity te = w.func_147438_o(x, y, z);
        if (te instanceof TileStation) {
            TileStation t = (TileStation) te;
            p.func_145747_a(new ChatComponentText("§e給油・充電スタンド§7  RF: §c" + Util.fmt(t.energy) + "§7 / " + Util.fmt(Farmers.STATION[0])
                    + "  バイオ燃料: §6" + Util.fmt(t.tank.getFluidAmount()) + "§7 / " + Util.fmt(t.tank.getCapacity()) + " mB"));
        }
        return true;
    }

    @Override
    public void info(List<String> l) {
        l.add("§7RF（ケーブル）とバイオ燃料（パイプ）をためて、");
        l.add("§72マス以内に止めたトラクターに自動で補給する");
        l.add("§7RF " + Util.fmt(Farmers.STATION[2]) + " RF/t、バイオ燃料 " + Farmers.STATION[3] + " mB/t。右クリックで残量表示");
    }
}
