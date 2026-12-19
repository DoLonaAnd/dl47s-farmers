package com.claudechat.farmers.client;

import com.claudechat.farmers.CommonProxy;
import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.tractor.EntityTractor;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityTractor.class, new RenderTractor());
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override public boolean isLocalPlayer(Entity e) { return e != null && e == Minecraft.func_71410_x().field_71439_g; }

    /** Icons for our biofuel (only when this mod registered it). */
    @SubscribeEvent
    public void onStitch(TextureStitchEvent.Pre e) {
        if (e.map.func_130086_a() != 0 || Farmers.biofuel == null || !"biofuel".equals(Farmers.biofuel.getName())) return;
        if (Farmers.biofuel.getStillIcon() != null && !ours) return;
        ours = true;
        Farmers.biofuel.setIcons(e.map.func_94245_a(Farmers.MODID + ":biofuel_still"), e.map.func_94245_a(Farmers.MODID + ":biofuel_flow"));
    }
    private boolean ours;
}
