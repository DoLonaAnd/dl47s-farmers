package com.claudechat.farmers.tractor;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client -> server: tractor GUI buttons. */
public class MsgTractor implements IMessage {
    public static final int TOGGLE_WORK = 0, PICK_UP = 1;
    int entity, op;

    public MsgTractor() {}
    public MsgTractor(int entity, int op) { this.entity = entity; this.op = op; }

    @Override public void toBytes(ByteBuf b) { b.writeInt(entity); b.writeByte(op); }
    @Override public void fromBytes(ByteBuf b) { entity = b.readInt(); op = b.readByte(); }

    public static class Handler implements IMessageHandler<MsgTractor, IMessage> {
        @Override
        public IMessage onMessage(final MsgTractor m, MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().field_147369_b;
            p.func_71121_q().func_152344_a(new Runnable() {
                public void run() {
                    Entity e = p.field_70170_p.func_73045_a(m.entity);
                    if (!(e instanceof EntityTractor) || p.func_70068_e(e) > 64) return;
                    EntityTractor t = (EntityTractor) e;
                    if (m.op == TOGGLE_WORK) t.work = !t.work;
                    else if (m.op == PICK_UP) { p.func_71053_j(); t.pickUp(p); }
                }
            });
            return null;
        }
    }
}
