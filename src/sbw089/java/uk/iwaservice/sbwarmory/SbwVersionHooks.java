package uk.iwaservice.sbwarmory;

import com.atsuishio.superbwarfare.api.event.LoadingJsonEvent;
import com.atsuishio.superbwarfare.client.renderer.entity.BasicVehicleRenderer;
import com.atsuishio.superbwarfare.client.renderer.entity.SpeedBoatRenderer;
import com.atsuishio.superbwarfare.client.renderer.entity.TargetRenderer;
import com.atsuishio.superbwarfare.client.renderer.projectile.BasicProjectileRenderer;
import com.atsuishio.superbwarfare.tools.OBB;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import uk.iwaservice.sbwarmory.entity.AdvancedTargetEntity;
import uk.iwaservice.sbwarmory.item.AdvancedTargetDeployerItem;
import uk.iwaservice.sbwarmory.network.SetAdvancedTargetPacket;

import java.util.Arrays;

/**
 * What the 0.8.9.x jar does beyond the shared code: the Advanced Target, the 0.8.9.1+ renderers and
 * the 0.8.9.0 data fix. src/sbw088 has a class of the same name.
 */
public final class SbwVersionHooks {

    public static RegistryObject<EntityType<AdvancedTargetEntity>> ADVANCED_TARGET;
    public static RegistryObject<Item> ADVANCED_TARGET_DEPLOYER_ITEM;

    /** OBB part "Collision" only exists from 0.8.9.1; 0.8.9.0 fails to parse the whole vehicle file on it. */
    private static final boolean HAS_COLLISION_OBB = Arrays.stream(OBB.Part.values())
            .anyMatch(p -> p.name().equals("COLLISION"));

    static void register(DeferredRegister<EntityType<?>> entityTypes, DeferredRegister<Item> items) {
        // Same size/tracking as SBW's own target.
        ADVANCED_TARGET = entityTypes.register("advanced_target",
                () -> EntityType.Builder.<AdvancedTargetEntity>of(AdvancedTargetEntity::new, MobCategory.MISC)
                        .sized(0.875f, 2.0f)
                        .setTrackingRange(64)
                        .setUpdateInterval(3)
                        .build("advanced_target"));
        ADVANCED_TARGET_DEPLOYER_ITEM = items.register("advanced_target_deployer",
                () -> new AdvancedTargetDeployerItem(new Item.Properties().stacksTo(1)));
    }

    static void addToTab(CreativeModeTab.Output output) {
        output.accept(ADVANCED_TARGET_DEPLOYER_ITEM.get());
    }

    static void addModListeners(IEventBus modBus) {
        modBus.addListener((EntityAttributeCreationEvent e) ->
                e.put(ADVANCED_TARGET.get(),
                        com.atsuishio.superbwarfare.entity.living.TargetEntity.Companion.createAttributes().build()));
    }

    static void addForgeListeners(IEventBus forgeBus) {
        forgeBus.addListener(EventPriority.LOWEST, AdvancedTargetEntity::onHurt);
        forgeBus.addListener(AdvancedTargetEntity::onDamage);
        forgeBus.addListener(SbwVersionHooks::onLoadingJson);
    }

    /** Registers this version's packets from {@code id} on and returns the next free id. */
    public static int registerPackets(SimpleChannel channel, int id) {
        channel.registerMessage(id++, SetAdvancedTargetPacket.class,
                SetAdvancedTargetPacket::encode, SetAdvancedTargetPacket::decode, SetAdvancedTargetPacket::handle);
        return id;
    }

    /** Strips our "Collision" OBB entries before 0.8.9.0 parses our vehicle data. */
    private static void onLoadingJson(LoadingJsonEvent event) {
        if (HAS_COLLISION_OBB || !event.getId().startsWith(SbwArmoryMod.MODID + ":")) return;
        JsonObject json = event.getAsGsonObject();
        if (!(json.get("OBB") instanceof JsonArray obbs)) return;

        JsonArray kept = new JsonArray();
        for (JsonElement obb : obbs) {
            JsonElement part = obb.isJsonObject() ? obb.getAsJsonObject().get("Part") : null;
            if (part == null || !part.getAsString().equals("Collision")) kept.add(obb);
        }
        json.add("OBB", kept);
        event.setJsonStr(json.toString());
        SbwArmoryMod.LOGGER.debug("Stripped Collision OBBs from {} for SuperbWarfare 0.8.9.0", event.getId());
    }

    /** Only loaded on the client. */
    static final class Client {

        @SuppressWarnings({"unchecked", "rawtypes"})
        static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModRegistry.SMOKE_CLUSTER_GRENADE.get(), BasicProjectileRenderer::new);
            event.registerEntityRenderer(ModRegistry.CLUSTER_GRENADE.get(), BasicProjectileRenderer::new);
            event.registerEntityRenderer(ModRegistry.CRUISE_MISSILE.get(), BasicProjectileRenderer::new);
            event.registerEntityRenderer(ModRegistry.BEAST_MISSILE.get(), BasicProjectileRenderer::new);
            // Same look as SBW's target.
            event.registerEntityRenderer((EntityType) ADVANCED_TARGET.get(), (EntityRendererProvider) TargetRenderer::new);
            SbwArmoryMod.LOGGER.info("Using {} SuperbWarfare vehicle renderers",
                    SbwCompat.LEGACY_VEHICLE_RENDERING ? "legacy (0.8.9.0, GeckoLib)" : "0.8.9.1+");
            if (SbwCompat.LEGACY_VEHICLE_RENDERING) {
                ClientModEvents.LegacyVehicleRenderers.register(event);
            } else {
                ModernVehicleRenderers.register(event);
            }
        }
    }

    /** SBW 0.8.9.1+. Kept in its own class so 0.8.9.0 (which lacks these renderers) never links it. */
    private static final class ModernVehicleRenderers {
        static void register(EntityRenderersEvent.RegisterRenderers event) {
            for (var car : java.util.List.of(ModRegistry.PROBOX_WAGON, ModRegistry.HIACE_VAN, ModRegistry.LUXURY_SEDAN, ModRegistry.PROBOX_MG, ModRegistry.AAV7, ModRegistry.LAV, ModRegistry.LAV_NOGUN)) {
                event.registerEntityRenderer(car.get(), BasicVehicleRenderer::new);
            }
            event.registerEntityRenderer(ModRegistry.MOTORCYCLE.get(), BasicVehicleRenderer::new);
            // SBW's speedboat renderer spins move_propeller / move_rudder by bone name; no speedboat-specific casts.
            event.registerEntityRenderer(ModRegistry.HOVERCRAFT.get(), SpeedBoatRenderer::new);
            // Speedboat behaviour plus the aft MG following its gunner (SpeedBoatRenderer is final).
            event.registerEntityRenderer(ModRegistry.ASSAULT_BOAT.get(), uk.iwaservice.sbwarmory.client.AssaultBoatRenderer::new);
        }
    }

    private SbwVersionHooks() {}
}
