package com.claudechat.farmers.block;

import com.claudechat.farmers.GuiHandler;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class BlockButcher extends BlockMachine {
    public BlockButcher() { super(Material.field_151573_f, GuiHandler.BUTCHER); }
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileButcher(); }

    @Override
    public void info(List<String> l) {
        l.add("§7自動給餌機の上に置くと、給餌機と同じ範囲で働く");
        l.add("§7同じ種類の動物が設定数以上になると、大人を設定数だけ処理する");
        l.add("§7（子ども・名札付き・リード付き・飼いならした動物は対象外。大人は必ず2匹残す）");
        l.add("§7ドロップと経験値をためる。経験値はGUIのボタンで受け取る");
        l.add("§7ホッパーなどで中身を取り出せる");
    }
}
