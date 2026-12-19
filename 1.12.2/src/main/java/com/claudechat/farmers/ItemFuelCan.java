package com.claudechat.farmers;

import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStackSimple;

/** Holds 1,000 mB of biofuel (one item: empty or full). */
public class ItemFuelCan extends Item {
    public static final int CAPACITY = 1000;

    public ItemFuelCan() {
        func_77625_d(1);
        func_185043_a(new ResourceLocation(Farmers.MODID, "filled"), new IItemPropertyGetter() {
            @Override public float func_185085_a(ItemStack s, World w, EntityLivingBase e) { return amount(s) > 0 ? 1F : 0F; }
        });
    }

    public static int amount(ItemStack s) {
        IFluidHandlerItem h = FluidUtil.getFluidHandler(s);
        if (h == null) return 0;
        FluidStack f = h.drain(Integer.MAX_VALUE, false);
        return f == null ? 0 : f.amount;
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, NBTTagCompound nbt) {
        return new FluidHandlerItemStackSimple(stack, CAPACITY) {
            @Override public boolean canFillFluidType(FluidStack f) { return f != null && f.getFluid() == Farmers.biofuel; }
        };
    }

    @Override
    public void func_77624_a(ItemStack s, World w, List<String> l, ITooltipFlag f) {
        int a = amount(s);
        l.add(a > 0 ? "§6バイオ燃料 " + a + " mB" : "§8空");
        l.add("§7バイオ燃料精製機で詰め、トラクターの燃料枠に入れて使う");
    }
}
