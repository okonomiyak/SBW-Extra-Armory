package uk.iwaservice.sbwarmory;

import uk.iwaservice.sbwarmory.client.ActiveDefenseSystemRenderer;
import uk.iwaservice.sbwarmory.client.ComaGrenadeEntityRenderer;
import uk.iwaservice.sbwarmory.client.MushroomCloudEntityRenderer;
import uk.iwaservice.sbwarmory.client.MushroomPuffParticle;
import uk.iwaservice.sbwarmory.client.RockDebrisParticle;
import uk.iwaservice.sbwarmory.client.SpringGrenadeEntityRenderer;
import uk.iwaservice.sbwarmory.client.ThrowingKnifeEntityRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mod-bus client events: entity renderer registration (needs the mod bus, not the Forge bus). */
@Mod.EventBusSubscriber(modid = SbwArmoryMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientModEvents {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModRegistry.SPRING_GRENADE.get(), SpringGrenadeEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.COMA_GRENADE.get(), ComaGrenadeEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.FLASHBANG_GRENADE.get(), uk.iwaservice.sbwarmory.client.FlashbangGrenadeEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.STUN_GRENADE.get(), uk.iwaservice.sbwarmory.client.StunGrenadeEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.RKG_3.get(), uk.iwaservice.sbwarmory.client.Rkg3GrenadeEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.THROWING_KNIFE.get(), ThrowingKnifeEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.SRAW_MISSILE.get(), uk.iwaservice.sbwarmory.client.SrawMissileEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.MUSHROOM_CLOUD.get(), MushroomCloudEntityRenderer::new);
        event.registerEntityRenderer(ModRegistry.ACTIVE_DEFENSE_SYSTEM.get(), ActiveDefenseSystemRenderer::new);
        event.registerEntityRenderer(ModRegistry.EOD_ROBOT.get(), uk.iwaservice.sbwarmory.client.EodRobotRenderer::new);
        SbwVersionHooks.Client.registerRenderers(event);
    }

    /** SBW 0.8.8 and 0.8.9.0: GeckoLib-based VehicleRenderer. Boat fans/rudders don't animate here. */
    static final class LegacyVehicleRenderers {
        static void register(EntityRenderersEvent.RegisterRenderers event) {
            for (var car : java.util.List.of(ModRegistry.PROBOX_WAGON, ModRegistry.HIACE_VAN, ModRegistry.LUXURY_SEDAN, ModRegistry.PROBOX_MG, ModRegistry.ASSAULT_BOAT, ModRegistry.AAV7, ModRegistry.LAV, ModRegistry.LAV_NOGUN)) {
                event.registerEntityRenderer(car.get(), uk.iwaservice.sbwarmory.client.LegacyVehicleRenderer::new);
            }
            event.registerEntityRenderer(ModRegistry.MOTORCYCLE.get(), uk.iwaservice.sbwarmory.client.LegacyVehicleRenderer::new);
            event.registerEntityRenderer(ModRegistry.HOVERCRAFT.get(), uk.iwaservice.sbwarmory.client.LegacyVehicleRenderer::new);
        }
    }

    /** Below every HUD overlay, so the hotbar, health and crosshair stay readable on top of the goggle view. */
    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelowAll("night_vision", ClientForgeEvents::renderNightVisionOverlay);
    }

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModRegistry.MUSHROOM_PUFF.get(), MushroomPuffParticle.Provider::new);
        event.registerSpriteSet(ModRegistry.ROCK_DEBRIS.get(), RockDebrisParticle.Provider::new);
    }

    private ClientModEvents() {}
}
