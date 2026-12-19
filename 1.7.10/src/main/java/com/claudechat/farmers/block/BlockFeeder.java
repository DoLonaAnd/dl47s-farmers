package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.GuiHandler;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockFeeder extends BlockMachine {
    public BlockFeeder() { super(Material.field_151575_d, "feeder", GuiHandler.FEEDER); }
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileFeeder(); }
    @Override protected String bottomTexture() { return "feeder_side"; }

    @Override
    public void info(List<String> l) {
        int d = Farmers.FEEDER[0] * 2 + 1;
        l.add("§7中のエサで、周り " + d + "×" + d + " の大人の動物を" + Farmers.interval() + "ごとに繁殖させる");
        l.add("§72匹1組でエサをやる（相手のいない1匹にはやらない）");
        l.add("§7（小麦→牛・羊、ニンジン→豚、種→ニワトリ など）");
        l.add("§7同じ種類が " + Farmers.FEEDER[1] + " 匹以上いると止まる。ホッパーで補充できる");
        l.add("§7右クリックでGUI。電源ボタンでオン・オフ");
    }
}
