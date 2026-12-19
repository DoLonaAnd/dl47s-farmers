package com.claudechat.farmers.crop;

import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Edible strawberry that also plants a strawberry bush. */
public class ItemStrawberry extends ItemFood {
    public ItemStrawberry() { super(2, 0.2F, false); }

    @Override
    public EnumActionResult func_180614_a(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        BlockPos up = pos.func_177984_a();
        ItemStack s = p.func_184586_b(hand);
        if (side != EnumFacing.UP || !p.func_175151_a(up, side, s) || !w.func_175623_d(up) || !Crops.strawberryBush.func_176196_c(w, up))
            return EnumActionResult.PASS;
        if (!w.field_72995_K) {
            w.func_175656_a(up, Crops.strawberryBush.func_176223_P());
            if (!p.field_71075_bZ.field_75098_d) s.func_190918_g(1);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public void func_77624_a(ItemStack s, World w, List<String> l, ITooltipFlag f) {
        l.add("§7草・土・耕地に右クリックで植える（苗になる）");
        l.add("§7実がなったら右クリックで摘める。株はそのまま残る");
    }
}
