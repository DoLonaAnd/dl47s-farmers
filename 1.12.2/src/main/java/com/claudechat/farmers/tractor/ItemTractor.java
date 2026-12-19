package com.claudechat.farmers.tractor;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.Util;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemTractor extends Item {
    public ItemTractor() { func_77625_d(1); }

    @Override
    public EnumActionResult func_180614_a(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (side != EnumFacing.UP) return EnumActionResult.PASS;
        if (w.field_72995_K) return EnumActionResult.SUCCESS;
        ItemStack s = p.func_184586_b(hand);
        EntityTractor t = new EntityTractor(w);
        t.func_70012_b(pos.func_177958_n() + 0.5, pos.func_177956_o() + 1, pos.func_177952_p() + 0.5, p.field_70177_z, 0F);
        if (!w.func_184144_a(t, t.func_174813_aQ()).isEmpty()) return EnumActionResult.FAIL;
        if (s.func_77942_o() && s.func_77978_p().func_74764_b("Tractor")) t.load(s.func_77978_p().func_74775_l("Tractor"));
        w.func_72838_d(t);
        if (!p.field_71075_bZ.field_75098_d) s.func_190918_g(1);
        return EnumActionResult.SUCCESS;
    }

    @Override
    public void func_77624_a(ItemStack s, World w, List<String> l, ITooltipFlag f) {
        l.add("§7地面に右クリックで置く");
        l.add("§7右クリックで乗る、Shiftで降りる。W/Sで前後、マウスで向きを変える");
        l.add("§7Shift＋右クリックでインベントリ（燃料・作業機・荷台）");
        if (s.func_77942_o() && s.func_77978_p().func_74764_b("Tractor")) {
            NBTTagCompound t = s.func_77978_p().func_74775_l("Tractor");
            l.add("§7燃料: §c" + Util.fmt(t.func_74762_e("Energy")) + "§7 / " + Util.fmt(Farmers.TRACTOR[0]) + " RF");
            l.add("§8（荷台の中身もそのまま入っています）");
        }
    }
}
