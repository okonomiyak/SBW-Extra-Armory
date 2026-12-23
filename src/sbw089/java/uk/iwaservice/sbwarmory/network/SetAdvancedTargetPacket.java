package uk.iwaservice.sbwarmory.network;

import uk.iwaservice.sbwarmory.entity.AdvancedTargetEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Sent by the advanced target settings screen; the server re-validates distance and entity type and clamps the values. */
public final class SetAdvancedTargetPacket {

    private final int entityId;
    private final float maxHealth;
    private final float armor;
    private final float toughness;

    public SetAdvancedTargetPacket(int entityId, float maxHealth, float armor, float toughness) {
        this.entityId = entityId;
        this.maxHealth = maxHealth;
        this.armor = armor;
        this.toughness = toughness;
    }

    public static void encode(SetAdvancedTargetPacket p, FriendlyByteBuf buf) {
        buf.writeVarInt(p.entityId);
        buf.writeFloat(p.maxHealth);
        buf.writeFloat(p.armor);
        buf.writeFloat(p.toughness);
    }

    public static SetAdvancedTargetPacket decode(FriendlyByteBuf buf) {
        return new SetAdvancedTargetPacket(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    public static void handle(SetAdvancedTargetPacket p, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            var player = ctx.getSender();
            if (player != null && player.level().getEntity(p.entityId) instanceof AdvancedTargetEntity target
                    && player.distanceToSqr(target) <= 8 * 8) {
                target.applySettings(p.maxHealth, p.armor, p.toughness);
            }
        });
        ctx.setPacketHandled(true);
    }
}
