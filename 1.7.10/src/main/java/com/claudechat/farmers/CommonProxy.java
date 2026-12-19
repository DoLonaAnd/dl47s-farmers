package com.claudechat.farmers;

import net.minecraft.entity.Entity;

public class CommonProxy {
    public void preInit() {}
    public void init() {}
    /** True when this entity is the player on this client (client prediction for the tractor). */
    public boolean isLocalPlayer(Entity e) { return false; }
}
