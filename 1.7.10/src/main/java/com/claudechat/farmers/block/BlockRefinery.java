package com.claudechat.farmers.block;

import com.claudechat.farmers.GuiHandler;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockRefinery extends BlockMachine {
    public BlockRefinery() { super(Material.field_151573_f, "refinery", GuiHandler.REFINERY); }
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileRefinery(); }

    @Override
    public void info(List<String> l) {
        l.add("§7作物・種・苗木・葉などからバイオ燃料を作る（1秒に1個）");
        l.add("§7空の燃料缶を入れると1,000 mBずつ詰める");
        l.add("§7パイプでバイオ燃料を取り出せる。ホッパーで材料を入れられる");
    }
}
