package com.claudechat.farmers.block;

import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.GuiHandler;
import com.claudechat.farmers.Util;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Stores lots of one kind of item. Keeps its contents when broken. */
public class BlockSilo extends BlockMachine {
    public BlockSilo() { super(Material.field_151573_f, GuiHandler.SILO); }

    @Override public TileEntity func_149915_a(World w, int meta) { return new TileSilo(); }
    @Override protected boolean dropsInventory() { return false; }
    @Override public int func_149745_a(Random r) { return 0; }

    @Override
    public boolean func_180639_a(World w, BlockPos pos, IBlockState s, EntityPlayer p, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        ItemStack held = p.func_184586_b(hand);
        TileEntity te = w.func_175625_s(pos);
        if (!held.func_190926_b() && te instanceof TileSilo && ((TileSilo) te).accepts(held)) {
            if (!w.field_72995_K) ((TileSilo) te).putFrom(p, held);
            return true;
        }
        if (hand != EnumHand.MAIN_HAND) return false;
        return super.func_180639_a(w, pos, s, p, hand, side, hx, hy, hz);
    }

    @Override
    public void func_180663_b(World w, BlockPos pos, IBlockState s) {
        TileEntity te = w.func_175625_s(pos);
        if (te instanceof TileSilo && !w.field_72995_K) {
            TileSilo t = (TileSilo) te;
            double x = pos.func_177958_n() + 0.5, y = pos.func_177956_o() + 0.5, z = pos.func_177952_p() + 0.5;
            Util.drop(w, x, y, z, t.input);
            t.input = ItemStack.field_190927_a;
            ItemStack st = new ItemStack(this);
            if (t.count > 0) {
                NBTTagCompound root = new NBTTagCompound(), c = new NBTTagCompound();
                t.writeContents(c);
                root.func_74782_a("Silo", c);
                st.func_77982_d(root);
            }
            Util.drop(w, x, y, z, st);
        }
        super.func_180663_b(w, pos, s);
    }

    @Override
    public void func_180633_a(World w, BlockPos pos, IBlockState s, EntityLivingBase e, ItemStack st) {
        TileEntity te = w.func_175625_s(pos);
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
        ItemStack it = new ItemStack(c.func_74775_l("Item"));
        if (!it.func_190926_b()) l.add("§e中身: " + it.func_82833_r() + " × " + Util.fmt(c.func_74762_e("Count")));
    }
}
