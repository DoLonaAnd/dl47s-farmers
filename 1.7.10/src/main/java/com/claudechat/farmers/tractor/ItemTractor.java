package com.claudechat.farmers.tractor;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.Util;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ItemTractor extends Item {
    public ItemTractor() {
        func_77625_d(1);
        func_111206_d(Farmers.MODID + ":tractor");
    }

    @Override
    public boolean func_77648_a(ItemStack s, EntityPlayer p, World w, int x, int y, int z, int side, float hx, float hy, float hz) {
        if (side != 1) return false;
        if (w.field_72995_K) return true;
        EntityTractor t = new EntityTractor(w);
        t.func_70012_b(x + 0.5, y + 1, z + 0.5, p.field_70177_z, 0F);
        if (!w.func_72945_a(t, t.field_70121_D).isEmpty()) return false;
        if (s.func_77942_o() && s.func_77978_p().func_74764_b("Tractor")) t.load(s.func_77978_p().func_74775_l("Tractor"));
        w.func_72838_d(t);
        if (!p.field_71075_bZ.field_75098_d) s.field_77994_a--;
        return true;
    }

    @Override @SuppressWarnings({ "rawtypes", "unchecked" })
    public void func_77624_a(ItemStack s, EntityPlayer p, List l, boolean adv) {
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
