package com.claudechat.farmers;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockGrass;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Better bone meal: grows every plant in a 5x5 area (two growth steps each). */
public class ItemFertilizer extends Item {
    public static final int RADIUS = 2, TRACTOR_USES = 8;

    public static boolean target(Block b) {
        return b instanceof IGrowable && !(b instanceof BlockGrass || b instanceof BlockTallGrass || b instanceof BlockDoublePlant);
    }

    /** One growth step like bone meal. Returns true if the plant could grow. */
    public static boolean grow(World w, BlockPos p) {
        IBlockState s = w.func_180495_p(p);
        if (!target(s.func_177230_c())) return false;
        IGrowable g = (IGrowable) s.func_177230_c();
        if (!g.func_176473_a(w, p, s, w.field_72995_K)) return false;
        if (!w.field_72995_K && g.func_180670_a(w, w.field_73012_v, p, s)) g.func_176474_b(w, w.field_73012_v, p, s);
        return true;
    }

    @Override
    public EnumActionResult func_180614_a(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        ItemStack st = p.func_184586_b(hand);
        boolean any = false;
        for (BlockPos q : BlockPos.func_177980_a(pos.func_177982_a(-RADIUS, -1, -RADIUS), pos.func_177982_a(RADIUS, 1, RADIUS))) {
            BlockPos at = q.func_185334_h();
            if (!grow(w, at)) continue;
            any = true;
            if (!w.field_72995_K) { grow(w, at); w.func_175718_b(2005, at, 0); }
        }
        if (any && !w.field_72995_K && !p.field_71075_bZ.field_75098_d) st.func_190918_g(1);
        return any ? EnumActionResult.SUCCESS : EnumActionResult.PASS;
    }

    @Override
    public void func_77624_a(ItemStack s, World w, List<String> l, ITooltipFlag f) {
        l.add("§7右クリックで周り5×5の作物を2段階ずつ育てる");
        l.add("§7肥料散布機に入れると1個で " + TRACTOR_USES + " か所に使える");
    }
}
