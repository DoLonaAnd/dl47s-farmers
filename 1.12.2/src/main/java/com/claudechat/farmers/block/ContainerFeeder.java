package com.claudechat.farmers.block;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerFeeder extends ContainerBase {
    public final TileFeeder te;

    public ContainerFeeder(InventoryPlayer pi, TileFeeder te) {
        super(te.inv, 3);
        this.te = te;
        for (int i = 0; i < TileFeeder.SLOTS; i++) func_75146_a(new SlotItemHandler(te.inv, i, 62 + (i % 3) * 18, 17 + (i / 3) * 18));
        playerSlots(pi, 84);
    }

    @Override protected int[] values() { return new int[] { te.enabled ? 1 : 0, te.lastFed, te.secondsLeft() }; }
    @Override public boolean usable(EntityPlayer p) { return te.usableBy(p); }
}
