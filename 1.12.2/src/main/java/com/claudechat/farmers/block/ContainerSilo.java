package com.claudechat.farmers.block;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerSilo extends ContainerBase {
    public final TileSilo te;

    public ContainerSilo(InventoryPlayer pi, TileSilo te) {
        super(te.gui, 3);
        this.te = te;
        func_75146_a(new SlotItemHandler(te.gui, 0, 44, 35) { @Override public boolean func_75214_a(ItemStack s) { return te.accepts(s); } });
        func_75146_a(new SlotOut(te.gui, 1, 116, 35));
        playerSlots(pi, 84);
    }

    @Override
    protected int[] values() {
        boolean e = te.stored.func_190926_b();
        return new int[] { te.count, e ? 0 : Item.func_150891_b(te.stored.func_77973_b()), e ? 0 : te.stored.func_77960_j() };
    }

    @Override public boolean usable(EntityPlayer p) { return te.usableBy(p); }
    @Override protected int[][] shiftTargets(ItemStack s) { return new int[][] { { 0, 1 } }; }
}
