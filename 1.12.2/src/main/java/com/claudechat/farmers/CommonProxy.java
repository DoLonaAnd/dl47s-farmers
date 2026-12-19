package com.claudechat.farmers;

import net.minecraft.entity.Entity;

public class CommonProxy {
    public void preInit() {}
    public boolean isLocalPlayer(Entity e) { return false; }
}
