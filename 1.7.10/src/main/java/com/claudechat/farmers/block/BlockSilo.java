package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.GuiHandler;
import com.claudechat.farmers.Util;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Stores lots of one kind of item. Keeps its contents when broken. */
public class BlockSilo extends BlockMachine {
    public BlockSilo() { super(Material.field_151573_f, "silo", GuiHandler.SILO); }

    @Override public TileEntity func_149915_a(World w, int meta) { return new TileSilo(); }
    @Override protected boolean dropsInventory() { return false; }
    @Override public int func_149745_a(Random r) { return 0; }

    @Override
    public boolean func_149727_a(World w, int x, int y, int z, EntityPlayer p, int s, float hx, float hy, float hz) {
        ItemStack held = p.func_71045_bC();
        TileEntity te = w.func_147438_o(x, y, z);
        if (held != null && te instanceof TileSilo && ((TileSilo) te).accepts(held)) {
            if (!w.field_72995_K) ((TileSilo) te).putFrom(p);
            return true;
        }
        return super.func_149727_a(w, x, y, z, p, s, hx, hy, hz);
    }

    @Override
    public void func_149749_a(World w, int x, int y, int z, Block b, int meta) {
        TileEntity te = w.func_147438_o(x, y, z);
        if (te instanceof TileSilo && !w.field_72995_K) {
            TileSilo t = (TileSilo) te;
            if (t.inputSlot() != null) Util.drop(w, x + 0.5, y + 0.5, z + 0.5, t.inputSlot());
            ItemStack st = new ItemStack(this);
            if (t.count > 0) {
                NBTTagCompound root = new NBTTagCompound(), c = new NBTTagCompound();
                t.writeContents(c);
                root.func_74782_a("Silo", c);
                st.func_77982_d(root);
            }
            Util.drop(w, x + 0.5, y + 0.5, z + 0.5, st);
        }
        super.func_149749_a(w, x, y, z, b, meta);
    }

    @Override
    public void func_149689_a(World w, int x, int y, int z, EntityLivingBase e, ItemStack st) {
        TileEntity te = w.func_147438_o(x, y, z);
        if (te instanceof TileSilo && st.func_77942_o() && st.func_77978_p().func_74764_b("Silo"))
            ((TileSilo) te).readContents(st.func_77978_p().func_74775_l("Silo"));
    }

    @Override
    public void info(List<String> l) {
        l.add("§71種類のアイテムを最大 " + Util.fmt(Farmers.SILO_CAPACITY) + " 個しまえる");
        l.add("§7アイテムを持って右クリック: 持ち物の同じアイテムを全部入れる");
        l.add("§7素手で右クリック: GUI（右の枠から取り出す）");
        l.add("§7ホッパー: 上・横から入れ、下から出す。壊しても中身はそのまま");
    }

    /** Tooltip of a silo item that holds something. */
    public static void contents(ItemStack st, List<String> l) {
        if (!st.func_77942_o() || !st.func_77978_p().func_74764_b("Silo")) return;
        NBTTagCompound c = st.func_77978_p().func_74775_l("Silo");
        ItemStack it = ItemStack.func_77949_a(c.func_74775_l("Item"));
        if (it != null) l.add("§e中身: " + it.func_82833_r() + " × " + Util.fmt(c.func_74762_e("Count")));
    }

    static Item self() { return Item.func_150898_a(Farmers.silo); }
}
