package com.claudechat.farmers.block;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;

public class ContainerRefinery extends ContainerBase {
    public final TileRefinery te;

    public ContainerRefinery(InventoryPlayer pi, TileRefinery te) {
        super(te, 2);
        this.te = te;
        playerSlots(pi, 84);
    }

    @Override
    protected void addMachineSlots() {
        func_75146_a(new SlotValid(inv, TileRefinery.IN, 26, 35));
        func_75146_a(new SlotValid(inv, TileRefinery.CAN_IN, 116, 17));
        func_75146_a(new SlotOut(inv, TileRefinery.CAN_OUT, 116, 53));
    }

    @Override protected int[] values() { return new int[] { te.tank.getFluidAmount(), te.progress }; }

    @Override
    protected int[][] shiftTargets(ItemStack s) {
        if (FluidContainerRegistry.isEmptyContainer(s)) return new int[][] { { 1, 2 } };
        return new int[][] { { 0, 1 } };
    }
}
