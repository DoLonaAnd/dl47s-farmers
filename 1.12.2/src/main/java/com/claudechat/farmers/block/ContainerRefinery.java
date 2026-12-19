package com.claudechat.farmers.block;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerRefinery extends ContainerBase {
    public final TileRefinery te;

    public ContainerRefinery(InventoryPlayer pi, TileRefinery te) {
        super(te.inv, 2);
        this.te = te;
        func_75146_a(new SlotItemHandler(te.inv, TileRefinery.IN, 26, 35));
        func_75146_a(new SlotItemHandler(te.inv, TileRefinery.CAN_IN, 116, 17));
        func_75146_a(new SlotOut(te.inv, TileRefinery.CAN_OUT, 116, 53));
        playerSlots(pi, 84);
    }

    @Override protected int[] values() { return new int[] { te.tank.getFluidAmount(), te.progress }; }
    @Override public boolean usable(EntityPlayer p) { return te.usableBy(p); }

    @Override
    protected int[][] shiftTargets(ItemStack s) {
        if (TileRefinery.emptyContainer(s)) return new int[][] { { 1, 2 } };
        return new int[][] { { 0, 1 } };
    }
}
