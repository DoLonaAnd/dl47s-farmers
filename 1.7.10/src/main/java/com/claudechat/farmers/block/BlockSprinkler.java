package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

public class BlockSprinkler extends BlockMachine {
    public BlockSprinkler() {
        super(Material.field_151573_f, "sprinkler", -1);
        func_149676_a(0.25F, 0F, 0.25F, 0.75F, 0.625F, 0.75F);
    }

    @Override public boolean func_149662_c() { return false; }
    @Override public boolean func_149686_d() { return false; }
    @Override protected String bottomTexture() { return "sprinkler_side"; }
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileSprinkler(); }

    @Override
    public boolean func_149727_a(World w, int x, int y, int z, EntityPlayer p, int s, float hx, float hy, float hz) {
        if (w.field_72995_K) return true;
        TileEntity te = w.func_147438_o(x, y, z);
        if (te instanceof TileSprinkler) {
            TileSprinkler t = (TileSprinkler) te;
            String src = t.nextToWater() ? "§b隣の水源（水は減りません）" : "§b内部タンク " + t.tank.getFluidAmount() + " / " + t.tank.getCapacity() + " mB";
            p.func_145747_a(new ChatComponentText("§eスプリンクラー: " + (t.active ? "§a稼働中" : "§c水がありません") + "§7  水: " + src));
        }
        return true;
    }

    /** Client: water spray while running. */
    @Override
    public void func_149734_b(World w, int x, int y, int z, Random r) {
        if (w.func_72805_g(x, y, z) != 1) return;
        for (int i = 0; i < 4; i++) {
            double a = r.nextDouble() * Math.PI * 2, v = 0.15 + r.nextDouble() * 0.2;
            w.func_72869_a("splash", x + 0.5, y + 0.7, z + 0.5, Math.cos(a) * v, 0.3, Math.sin(a) * v);
        }
    }

    @Override
    public void info(List<String> l) {
        int d = Farmers.SPRINKLER[0] * 2 + 1;
        l.add("§7周り " + d + "×" + d + " の作物の成長を早め、耕地を湿らせる");
        l.add("§7水源の隣に置くか、パイプで水を入れる（1回 " + Farmers.SPRINKLER[2] + " mB）");
        l.add("§7右クリックで状態を表示");
    }
}
