package com.claudechat.farmers.crop;

import java.util.Random;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;

/**
 * Strawberry bush (like the sweet berry bush of later versions): 4 stages, right-click a fruiting
 * bush to pick strawberries; the bush stays and grows fruit again. Grows on grass, dirt or farmland.
 */
public class BlockStrawberry extends BlockBush implements IGrowable {
    public static final PropertyInteger AGE = PropertyInteger.func_177719_a("age", 0, 3);
    private static final AxisAlignedBB SMALL = new AxisAlignedBB(0.1875, 0, 0.1875, 0.8125, 0.5, 0.8125);
    private static final AxisAlignedBB BIG = new AxisAlignedBB(0.0625, 0, 0.0625, 0.9375, 0.8125, 0.9375);

    public BlockStrawberry() {
        func_180632_j(field_176227_L.func_177621_b().func_177226_a(AGE, 0));
        func_149675_a(true);
        func_149672_a(SoundType.field_185850_c);
    }

    @Override protected BlockStateContainer func_180661_e() { return new BlockStateContainer(this, new IProperty[] { AGE }); }
    @Override public IBlockState func_176203_a(int meta) { return func_176223_P().func_177226_a(AGE, Math.min(3, meta & 3)); }
    @Override public int func_176201_c(IBlockState s) { return s.func_177229_b(AGE); }
    @Override public AxisAlignedBB func_185496_a(IBlockState s, IBlockAccess w, BlockPos p) { return s.func_177229_b(AGE) == 0 ? SMALL : BIG; }

    @Override
    protected boolean func_185514_i(IBlockState s) {
        return s.func_177230_c() == Blocks.field_150349_c || s.func_177230_c() == Blocks.field_150346_d || s.func_177230_c() == Blocks.field_150458_ak;
    }

    @Override public EnumPlantType getPlantType(IBlockAccess w, BlockPos p) { return EnumPlantType.Plains; }

    @Override
    public void func_180650_b(World w, BlockPos p, IBlockState s, Random r) {
        super.func_180650_b(w, p, s, r);
        if (w.field_72995_K || !w.func_175667_e(p)) return;
        int age = s.func_177229_b(AGE);
        if (age < 3 && w.func_175671_l(p.func_177984_a()) >= 9 && r.nextInt(5) == 0) w.func_180501_a(p, s.func_177226_a(AGE, age + 1), 2);
    }

    /** Strawberries a bush of this age gives when picked (0 = nothing to pick). */
    public static int fruit(int age, Random r) { return age == 3 ? 2 + r.nextInt(2) : age == 2 ? 1 + r.nextInt(2) : 0; }

    @Override
    public boolean func_180639_a(World w, BlockPos p, IBlockState s, EntityPlayer pl, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        int age = s.func_177229_b(AGE);
        if (age < 2) return false;
        if (age < 3 && pl.func_184586_b(hand).func_77973_b() == net.minecraft.init.Items.field_151100_aR) return false; // let bone meal work
        if (!w.field_72995_K) {
            func_180635_a(w, p, new ItemStack(Crops.strawberry, fruit(age, w.field_73012_v)));
            SoundEvent snd = SoundEvent.field_187505_a.func_82594_a(new ResourceLocation("minecraft:entity.item.pickup"));
            if (snd != null) w.func_184133_a(null, p, snd, SoundCategory.BLOCKS, 0.8F, 0.8F + w.field_73012_v.nextFloat() * 0.4F);
            w.func_180501_a(p, s.func_177226_a(AGE, 1), 2);
        }
        return true;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess w, BlockPos p, IBlockState s, int fortune) {
        int n = fruit(s.func_177229_b(AGE), w instanceof World ? ((World) w).field_73012_v : new Random());
        drops.add(new ItemStack(Crops.strawberry, Math.max(1, n)));
    }

    @Override public ItemStack func_185473_a(World w, BlockPos p, IBlockState s) { return new ItemStack(Crops.strawberry); }

    // bone meal
    @Override public boolean func_176473_a(World w, BlockPos p, IBlockState s, boolean client) { return s.func_177229_b(AGE) < 3; }
    @Override public boolean func_180670_a(World w, Random r, BlockPos p, IBlockState s) { return true; }
    @Override public void func_176474_b(World w, Random r, BlockPos p, IBlockState s) { w.func_180501_a(p, s.func_177226_a(AGE, Math.min(3, s.func_177229_b(AGE) + 1)), 2); }
}
