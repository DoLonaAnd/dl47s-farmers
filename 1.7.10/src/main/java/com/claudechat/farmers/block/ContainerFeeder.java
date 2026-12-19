package com.claudechat.farmers.block;

import com.claudechat.farmers.ContainerBase;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;

public class ContainerFeeder extends ContainerBase {
    public final TileFeeder te;

    public ContainerFeeder(InventoryPlayer pi, TileFeeder te) {
        super(te, 3);
        this.te = te;
        playerSlots(pi, 84);
    }

    @Override
    protected void addMachineSlots() {
        for (int i = 0; i < TileFeeder.SLOTS; i++) func_75146_a(new Slot(inv, i, 62 + (i % 3) * 18, 17 + (i / 3) * 18));
    }

    @Override protected int[] values() { return new int[] { te.enabled ? 1 : 0, te.lastFed, te.secondsLeft() }; }
}
