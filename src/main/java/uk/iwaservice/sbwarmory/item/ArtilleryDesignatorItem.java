package uk.iwaservice.sbwarmory.item;

import uk.iwaservice.sbwarmory.entity.ArtilleryBarrage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Same call-in as {@link LaserDesignatorItem}, but brings down an {@link ArtilleryBarrage} instead of one missile. */
public class ArtilleryDesignatorItem extends LaserDesignatorItem {

    public ArtilleryDesignatorItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void spawnMissile(ServerPlayer player, Level level, Vec3 target) {
        if (level instanceof ServerLevel serverLevel) {
            ArtilleryBarrage.start(serverLevel, player, target);
        }
    }

    @Override
    protected String inboundMessageKey() {
        return "chat.sbwarmory.artillery_inbound";
    }
}
