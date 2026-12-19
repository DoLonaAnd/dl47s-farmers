package com.claudechat.farmers;

import com.claudechat.farmers.block.*;
import com.claudechat.farmers.client.*;
import com.claudechat.farmers.tractor.ContainerTractor;
import com.claudechat.farmers.tractor.EntityTractor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int TRACTOR = 0, FEEDER = 1, SILO = 2, REFINERY = 3, BUTCHER = 4;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer p, World w, int x, int y, int z) {
        if (id == TRACTOR) {
            Entity e = w.func_73045_a(x);
            return e instanceof EntityTractor ? new ContainerTractor(p.field_71071_by, (EntityTractor) e) : null;
        }
        TileEntity te = w.func_175625_s(new BlockPos(x, y, z));
        if (id == FEEDER && te instanceof TileFeeder) return new ContainerFeeder(p.field_71071_by, (TileFeeder) te);
        if (id == SILO && te instanceof TileSilo) return new ContainerSilo(p.field_71071_by, (TileSilo) te);
        if (id == BUTCHER && te instanceof TileButcher) return new ContainerButcher(p.field_71071_by, (TileButcher) te);
        if (id == REFINERY && te instanceof TileRefinery) return new ContainerRefinery(p.field_71071_by, (TileRefinery) te);
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer p, World w, int x, int y, int z) {
        Object c = getServerGuiElement(id, p, w, x, y, z);
        if (c instanceof ContainerTractor) return new GuiTractor((ContainerTractor) c);
        if (c instanceof ContainerFeeder) return new GuiFeeder((ContainerFeeder) c);
        if (c instanceof ContainerSilo) return new GuiSilo((ContainerSilo) c);
        if (c instanceof ContainerButcher) return new GuiButcher((ContainerButcher) c);
        if (c instanceof ContainerRefinery) return new GuiRefinery((ContainerRefinery) c);
        return null;
    }
}
