package com.claudechat.farmers.client;

import com.claudechat.farmers.CommonProxy;
import com.claudechat.farmers.Farmers;
import com.claudechat.farmers.tractor.EntityTractor;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityTractor.class, new IRenderFactory<EntityTractor>() {
            public Render<? super EntityTractor> createRenderFor(RenderManager rm) { return new RenderTractor(rm); }
        });
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new AreaPreview());
    }

    @SubscribeEvent
    public void models(ModelRegistryEvent e) {
        for (Item i : Farmers.MODELS) ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }
}
