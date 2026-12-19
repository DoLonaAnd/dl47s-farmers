package com.claudechat.farmers.block;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client -> server: a GUI button on a machine. */
public class MsgTile implements IMessage {
    public static final int FEEDER_POWER = 0, BUTCHER_POWER = 1, BUTCHER_TRIGGER_UP = 2, BUTCHER_TRIGGER_DOWN = 3,
        BUTCHER_KILL_UP = 4, BUTCHER_KILL_DOWN = 5, BUTCHER_XP = 6, BUTCHER_TRIGGER_UP10 = 7, BUTCHER_TRIGGER_DOWN10 = 8;
    int x, y, z, op;

    public MsgTile() {}
    public MsgTile(TileEntity te, int op) { BlockPos p = te.func_174877_v(); x = p.func_177958_n(); y = p.func_177956_o(); z = p.func_177952_p(); this.op = op; }

    @Override public void toBytes(ByteBuf b) { b.writeInt(x); b.writeInt(y); b.writeInt(z); b.writeByte(op); }
    @Override public void fromBytes(ByteBuf b) { x = b.readInt(); y = b.readInt(); z = b.readInt(); op = b.readByte(); }

    public static class Handler implements IMessageHandler<MsgTile, IMessage> {
        @Override
        public IMessage onMessage(final MsgTile m, MessageContext ctx) {
            final EntityPlayerMP p = ctx.getServerHandler().field_147369_b;
            p.func_71121_q().func_152344_a(new Runnable() {
                public void run() {
                    BlockPos pos = new BlockPos(m.x, m.y, m.z);
                    if (p.func_174831_c(pos) > 64) return;
                    TileEntity te = p.field_70170_p.func_175625_s(pos);
                    if (m.op == FEEDER_POWER && te instanceof TileFeeder) { ((TileFeeder) te).enabled = !((TileFeeder) te).enabled; te.func_70296_d(); }
                    else if (m.op == BUTCHER_XP && te instanceof TileButcher) ((TileButcher) te).giveXp(p);
                    else if (te instanceof TileButcher) ((TileButcher) te).change(m.op);
                }
            });
            return null;
        }
    }
}
