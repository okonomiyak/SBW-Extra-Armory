package uk.iwaservice.sbwarmory.network;

import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The operator's inputs for an EOD robot, sent every tick while controlling it. */
public record ControlEodRobotPacket(int entityId, byte forward, byte turn, boolean repair, boolean exit, float yaw) {

    public static void encode(ControlEodRobotPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.entityId);
        buf.writeByte(packet.forward);
        buf.writeByte(packet.turn);
        buf.writeBoolean(packet.repair);
        buf.writeBoolean(packet.exit);
        buf.writeFloat(packet.yaw);
    }

    public static ControlEodRobotPacket decode(FriendlyByteBuf buf) {
        return new ControlEodRobotPacket(buf.readVarInt(), buf.readByte(), buf.readByte(),
                buf.readBoolean(), buf.readBoolean(), buf.readFloat());
    }

    public static void handle(ControlEodRobotPacket packet, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (!Float.isFinite(packet.yaw)) {
                return;
            }
            if (player != null && player.level().getEntity(packet.entityId) instanceof EodRobotEntity robot
                    && robot.isOperatedBy(player)) {
                if (packet.exit) {
                    robot.stopOperating();
                } else {
                    robot.setInput(Mth.clamp(packet.forward, -1, 1), Mth.clamp(packet.turn, -1, 1), packet.repair,
                            Mth.wrapDegrees(packet.yaw));
                }
            }
        });
        ctx.setPacketHandled(true);
    }
}
