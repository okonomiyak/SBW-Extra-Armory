package uk.iwaservice.sbwarmory;

import com.atsuishio.superbwarfare.client.renderer.entity.GunGrenadeRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

/**
 * What the 0.8.8 jar does beyond the shared code. It has no Advanced Target: SBW 0.8.8's target entity
 * can't be extended the same way. src/sbw089 has a class of the same name.
 */
public final class SbwVersionHooks {

    static void register(DeferredRegister<EntityType<?>> entityTypes, DeferredRegister<Item> items) {}

    static void addToTab(CreativeModeTab.Output output) {}

    static void addModListeners(IEventBus modBus) {}

    static void addForgeListeners(IEventBus forgeBus) {}

    /** Registers this version's packets from {@code id} on and returns the next free id. */
    public static int registerPackets(SimpleChannel channel, int id) {
        return id;
    }

    /** Only loaded on the client. */
    static final class Client {
        static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModRegistry.SMOKE_CLUSTER_GRENADE.get(), GunGrenadeRenderer::new);
            event.registerEntityRenderer(ModRegistry.CLUSTER_GRENADE.get(), GunGrenadeRenderer::new);
            event.registerEntityRenderer(ModRegistry.CRUISE_MISSILE.get(), GunGrenadeRenderer::new);
            event.registerEntityRenderer(ModRegistry.BEAST_MISSILE.get(), GunGrenadeRenderer::new);
            ClientModEvents.LegacyVehicleRenderers.register(event);
        }
    }

    private SbwVersionHooks() {}
}
