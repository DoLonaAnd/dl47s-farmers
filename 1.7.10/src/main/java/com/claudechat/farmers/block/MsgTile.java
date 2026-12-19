package com.claudechat.farmers.block;

import com.claudechat.farmers.FarmEvents;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;

/** Client -> server: a GUI button on a machine. */
public class MsgTile implements IMessage {
    public static final int FEEDER_POWER = 0;
    int x, y, z, op;

    public MsgTile() {}
    public MsgTile(TileEntity te, int op) { x = te.field_145851_c; y = te.field_145848_d; z = te.field_145849_e; this.op = op; }

    @Override public void toBytes(ByteBuf b) { b.writeInt(x); b.writeInt(y); b.writeInt(z); b.writeByte(op); }
    @Override public void fromBytes(ByteBuf b) { x = b.readInt(); y = b.readInt(); z = b.readInt(); op = b.readByte(); }

    public static class Handler implements IMessageHandler<MsgTile, IMessage> {
        @Override
        public IMessage onMessage(final MsgTile m, MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().field_147369_b;
            FarmEvents.later(new Runnable() {
                public void run() {
                    if (p.func_70092_e(m.x + 0.5, m.y + 0.5, m.z + 0.5) > 64) return;
                    TileEntity te = p.field_70170_p.func_147438_o(m.x, m.y, m.z);
                    if (m.op == FEEDER_POWER && te instanceof TileFeeder) { ((TileFeeder) te).enabled = !((TileFeeder) te).enabled; te.func_70296_d(); }
                }
            });
            return null;
        }
    }
}
