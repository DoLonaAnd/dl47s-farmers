package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSprinkler extends BlockMachine {
    public static final PropertyBool ACTIVE = PropertyBool.func_177716_a("active");
    private static final AxisAlignedBB BOX = new AxisAlignedBB(0.25, 0, 0.25, 0.75, 0.625, 0.75);

    public BlockSprinkler() {
        super(Material.field_151573_f, -1);
        func_180632_j(field_176227_L.func_177621_b().func_177226_a(ACTIVE, Boolean.FALSE));
    }

    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] { ACTIVE }); }
    @Override public IBlockState func_176203_a(int meta) { return func_176223_P().func_177226_a(ACTIVE, meta == 1); }
    @Override public int func_176201_c(IBlockState s) { return s.func_177229_b(ACTIVE) ? 1 : 0; }
    @Override public AxisAlignedBB func_185496_a(IBlockState s, IBlockAccess w, BlockPos p) { return BOX; }
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
    @Override public BlockFaceShape func_193383_a(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return BlockFaceShape.UNDEFINED; }
    @Override public TileEntity func_149915_a(World w, int meta) { return new TileSprinkler(); }

    @Override
    public boolean func_180639_a(World w, BlockPos pos, IBlockState s, EntityPlayer p, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (w.field_72995_K) return true;
        TileEntity te = w.func_175625_s(pos);
        if (te instanceof TileSprinkler) {
            TileSprinkler t = (TileSprinkler) te;
            String src = t.nextToWater() ? "§b隣の水源（水は減りません）" : "§b内部タンク " + t.tank.getFluidAmount() + " / " + t.tank.getCapacity() + " mB";
            msg(p, "§eスプリンクラー: " + (t.active ? "§a稼働中" : "§c水がありません") + "§7  水: " + src);
        }
        return true;
    }

    @Override
    public void func_180655_c(IBlockState s, World w, BlockPos pos, Random r) {
        if (!s.func_177229_b(ACTIVE)) return;
        for (int i = 0; i < 4; i++) {
            double a = r.nextDouble() * Math.PI * 2, v = 0.15 + r.nextDouble() * 0.2;
            w.func_175688_a(EnumParticleTypes.WATER_SPLASH, pos.func_177958_n() + 0.5, pos.func_177956_o() + 0.7, pos.func_177952_p() + 0.5, Math.cos(a) * v, 0.3, Math.sin(a) * v);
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
