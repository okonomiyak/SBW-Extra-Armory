package uk.iwaservice.sbwarmory;

import uk.iwaservice.sbwarmory.block.ConcreteBarrierBlock;
import uk.iwaservice.sbwarmory.entity.ClusterGrenadeEntity;
import uk.iwaservice.sbwarmory.entity.CruiseMissileEntity;
import uk.iwaservice.sbwarmory.entity.MushroomCloudEntity;
import uk.iwaservice.sbwarmory.entity.SmokeClusterGrenadeEntity;
import uk.iwaservice.sbwarmory.entity.SpringGrenadeEntity;
import uk.iwaservice.sbwarmory.entity.SrawMissileEntity;
import uk.iwaservice.sbwarmory.entity.ThrowingKnifeEntity;
import uk.iwaservice.sbwarmory.item.ClusterGrenadeItem;
import uk.iwaservice.sbwarmory.item.GrenadeCarbineItem;
import uk.iwaservice.sbwarmory.item.LaserDesignatorItem;
import uk.iwaservice.sbwarmory.item.SmokeClusterGrenadeItem;
import uk.iwaservice.sbwarmory.item.SpringGrenadeItem;
import uk.iwaservice.sbwarmory.item.SrawLauncherItem;
import uk.iwaservice.sbwarmory.item.SrawMissileItem;
import uk.iwaservice.sbwarmory.item.ThrowingKnifeItem;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SbwArmoryMod.MODID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, SbwArmoryMod.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SbwArmoryMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SbwArmoryMod.MODID);
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, SbwArmoryMod.MODID);
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, SbwArmoryMod.MODID);
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, SbwArmoryMod.MODID);

    public static final RegistryObject<MobEffect> COMA = MOB_EFFECTS.register("coma",
            uk.iwaservice.sbwarmory.effect.ComaMobEffect::new);

    public static final RegistryObject<MobEffect> FLASHBANG = MOB_EFFECTS.register("flashbang",
            uk.iwaservice.sbwarmory.effect.FlashbangMobEffect::new);

    public static final RegistryObject<Item> ICED_TEA_ITEM = ITEMS.register("iced_tea",
            () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(2)
                    .saturationMod(0.2f)
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(COMA.get(), 200, 0), 1.0F)
                    .fast()
                    .build())));

    /** Empty wok; crafted with ingredients into {@link #WOK_FRIED_RICE_ITEM} and handed back when the rice is done. */
    public static final RegistryObject<Item> WOK_ITEM = ITEMS.register("wok",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> WOK_FRIED_RICE_ITEM = ITEMS.register("wok_fried_rice",
            () -> new uk.iwaservice.sbwarmory.item.WokFriedRiceItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> FRIED_RICE_ITEM = ITEMS.register("fried_rice",
            () -> new uk.iwaservice.sbwarmory.item.FriedRiceItem(new Item.Properties().stacksTo(16).food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(10)
                    .saturationMod(0.8f)
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 600, 0), 1.0F)
                    .build())));

    public static final RegistryObject<SimpleParticleType> MUSHROOM_PUFF = PARTICLE_TYPES.register("mushroom_puff",
            () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> ROCK_DEBRIS = PARTICLE_TYPES.register("rock_debris",
            () -> new SimpleParticleType(false));

    public static final RegistryObject<SoundEvent> AIR_RAID_SIREN = SOUND_EVENTS.register("air_raid_siren",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(SbwArmoryMod.MODID, "air_raid_siren")));

    // Points at SuperbWarfare's own "senpai" mob voice line (superbwarfare:yarimasune) via our own
    // sounds.json entry - SBW never registered it as a standalone SoundEvent (only as one of three
    // random picks inside their own "idle" sound), so we register our own event for it here.
    public static final RegistryObject<SoundEvent> YARIMASUNE = SOUND_EVENTS.register("yarimasune",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(SbwArmoryMod.MODID, "yarimasune")));

    /** Not shown in the tab's item list - only used as the tab's own icon texture. */
    public static final RegistryObject<Item> TAB_ICON_ITEM = ITEMS.register("tab_icon", () -> new Item(new Item.Properties()));

    public static final RegistryObject<EntityType<SmokeClusterGrenadeEntity>> SMOKE_CLUSTER_GRENADE = ENTITY_TYPES.register(
            "smoke_cluster_grenade",
            () -> EntityType.Builder.<SmokeClusterGrenadeEntity>of(SmokeClusterGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("smoke_cluster_grenade"));

    public static final RegistryObject<Item> SMOKE_CLUSTER_GRENADE_ITEM = ITEMS.register("smoke_cluster_grenade",
            () -> new SmokeClusterGrenadeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<ClusterGrenadeEntity>> CLUSTER_GRENADE = ENTITY_TYPES.register(
            "cluster_grenade",
            () -> EntityType.Builder.<ClusterGrenadeEntity>of(ClusterGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("cluster_grenade"));

    public static final RegistryObject<Item> CLUSTER_GRENADE_ITEM = ITEMS.register("cluster_grenade",
            () -> new ClusterGrenadeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> GRENADE_CARBINE_ITEM = ITEMS.register("grenade_carbine",
            GrenadeCarbineItem::new);

    public static final RegistryObject<Item> GRENADE_CARBINE_BLUEPRINT_ITEM = ITEMS.register("grenade_carbine_blueprint",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Launcher ammo - not throwable, plain flat icon (distinct from the hand-thrown item above). */
    public static final RegistryObject<Item> CLUSTER_GRENADE_AMMO_ITEM = ITEMS.register("cluster_grenade_ammo",
            () -> new Item(new Item.Properties().stacksTo(16)));

    /** Launcher ammo - not throwable, plain flat icon (distinct from the hand-thrown item above). */
    public static final RegistryObject<Item> CLUSTER_SMOKE_AMMO_ITEM = ITEMS.register("cluster_smoke_ammo",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> THROWING_KNIFE_ITEM = ITEMS.register("throwing_knife",
            () -> new ThrowingKnifeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<ThrowingKnifeEntity>> THROWING_KNIFE = ENTITY_TYPES.register(
            "throwing_knife",
            () -> EntityType.Builder.<ThrowingKnifeEntity>of(ThrowingKnifeEntity::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("throwing_knife"));

    public static final RegistryObject<EntityType<SpringGrenadeEntity>> SPRING_GRENADE = ENTITY_TYPES.register(
            "spring_grenade",
            () -> EntityType.Builder.<SpringGrenadeEntity>of(SpringGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("spring_grenade"));

    public static final RegistryObject<Item> SPRING_GRENADE_ITEM = ITEMS.register("spring_grenade",
            () -> new SpringGrenadeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.ComaGrenadeEntity>> COMA_GRENADE = ENTITY_TYPES.register(
            "coma_grenade",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.ComaGrenadeEntity>of(
                            uk.iwaservice.sbwarmory.entity.ComaGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("coma_grenade"));

    public static final RegistryObject<Item> COMA_GRENADE_ITEM = ITEMS.register("coma_grenade",
            () -> new uk.iwaservice.sbwarmory.item.ComaGrenadeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.FlashbangGrenadeEntity>> FLASHBANG_GRENADE = ENTITY_TYPES.register(
            "flashbang_grenade",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.FlashbangGrenadeEntity>of(
                            uk.iwaservice.sbwarmory.entity.FlashbangGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("flashbang_grenade"));

    public static final RegistryObject<Item> FLASHBANG_GRENADE_ITEM = ITEMS.register("flashbang_grenade",
            () -> new uk.iwaservice.sbwarmory.item.FlashbangGrenadeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.StunGrenadeEntity>> STUN_GRENADE = ENTITY_TYPES.register(
            "stun_grenade",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.StunGrenadeEntity>of(
                            uk.iwaservice.sbwarmory.entity.StunGrenadeEntity::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("stun_grenade"));

    public static final RegistryObject<Item> STUN_GRENADE_ITEM = ITEMS.register("stun_grenade",
            () -> new uk.iwaservice.sbwarmory.item.StunGrenadeItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.Rkg3GrenadeEntity>> RKG_3 = ENTITY_TYPES.register(
            "rkg_3",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.Rkg3GrenadeEntity>of(
                            uk.iwaservice.sbwarmory.entity.Rkg3GrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
                    .clientTrackingRange(6)
                    .updateInterval(1)
                    .build("rkg_3"));

    public static final RegistryObject<Item> RKG_3_ITEM = ITEMS.register("rkg_3",
            () -> new uk.iwaservice.sbwarmory.item.Rkg3GrenadeItem(new Item.Properties().stacksTo(8)));

    public static final RegistryObject<Item> SRAW_LAUNCHER_ITEM = ITEMS.register("sraw_launcher",
            SrawLauncherItem::new);

    public static final RegistryObject<Item> SRAW_MISSILE_ITEM = ITEMS.register("sraw_missile",
            () -> new SrawMissileItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> SRAW_MISSILE_BLUEPRINT_ITEM = ITEMS.register("sraw_missile_blueprint",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<EntityType<SrawMissileEntity>> SRAW_MISSILE = ENTITY_TYPES.register(
            "sraw_missile",
            () -> EntityType.Builder.<SrawMissileEntity>of(SrawMissileEntity::new, MobCategory.MISC)
                    .sized(0.6f, 0.6f)
                    .clientTrackingRange(8)
                    .updateInterval(5)
                    .build("sraw_missile"));

    public static final RegistryObject<Item> LASER_DESIGNATOR_ITEM = ITEMS.register("laser_designator",
            () -> new LaserDesignatorItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BEAST_MISSILE_DESIGNATOR_ITEM = ITEMS.register("beast_missile_designator",
            () -> new uk.iwaservice.sbwarmory.item.BeastMissileDesignatorItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ARTILLERY_DESIGNATOR_ITEM = ITEMS.register("artillery_designator",
            () -> new uk.iwaservice.sbwarmory.item.ArtilleryDesignatorItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> NIGHT_VISION_GOGGLES_ITEM = ITEMS.register("night_vision_goggles",
            () -> new uk.iwaservice.sbwarmory.item.NightVisionGogglesItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> NIGHT_VISION_GOGGLES_RED_ITEM = ITEMS.register("night_vision_goggles_red",
            () -> new uk.iwaservice.sbwarmory.item.NightVisionGogglesRedItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> HELMET_BLUE_ITEM = ITEMS.register("helmet_blue",
            () -> new uk.iwaservice.sbwarmory.item.HelmetItem(new Item.Properties().stacksTo(1),
                    new ResourceLocation(SbwArmoryMod.MODID, "geo/armor/helmet_blue.geo.json"),
                    new ResourceLocation(SbwArmoryMod.MODID, "textures/armor/helmet_blue.png")));

    public static final RegistryObject<Item> HELMET_RED_ITEM = ITEMS.register("helmet_red",
            () -> new uk.iwaservice.sbwarmory.item.HelmetItem(new Item.Properties().stacksTo(1),
                    new ResourceLocation(SbwArmoryMod.MODID, "geo/armor/helmet_red.geo.json"),
                    new ResourceLocation(SbwArmoryMod.MODID, "textures/armor/helmet_red.png")));

    public static final RegistryObject<Block> CONCRETE_BARRIER = BLOCKS.register("concrete_barrier",
            () -> new ConcreteBarrierBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0f, 30.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Item> CONCRETE_BARRIER_ITEM = ITEMS.register("concrete_barrier",
            () -> new BlockItem(CONCRETE_BARRIER.get(), new Item.Properties()));

    public static final RegistryObject<Block> CONCRETE_BLOCK = BLOCKS.register("concrete_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(5.0f, 30.0f)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Item> CONCRETE_BLOCK_ITEM = ITEMS.register("concrete_block",
            () -> new BlockItem(CONCRETE_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<EntityType<CruiseMissileEntity>> CRUISE_MISSILE = ENTITY_TYPES.register(
            "cruise_missile",
            () -> EntityType.Builder.<CruiseMissileEntity>of(CruiseMissileEntity::new, MobCategory.MISC)
                    .sized(0.6f, 0.6f)
                    .clientTrackingRange(10)
                    .updateInterval(5)
                    .build("cruise_missile"));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.BeastMissileEntity>> BEAST_MISSILE = ENTITY_TYPES.register(
            "beast_missile",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.BeastMissileEntity>of(
                            uk.iwaservice.sbwarmory.entity.BeastMissileEntity::new, MobCategory.MISC)
                    .sized(0.6f, 0.6f)
                    .clientTrackingRange(10)
                    .updateInterval(5)
                    .build("beast_missile"));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.ActiveDefenseSystemEntity>> ACTIVE_DEFENSE_SYSTEM = ENTITY_TYPES.register(
            "active_defense_system",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.ActiveDefenseSystemEntity>of(
                            uk.iwaservice.sbwarmory.entity.ActiveDefenseSystemEntity::new, MobCategory.MISC)
                    .sized(0.75f, 0.75f)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build("active_defense_system"));

    public static final RegistryObject<Item> ACTIVE_DEFENSE_SYSTEM_ITEM = ITEMS.register("active_defense_system",
            () -> new uk.iwaservice.sbwarmory.item.ActiveDefenseSystemItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GAS_TORCH_ITEM = ITEMS.register("gas_torch",
            () -> new uk.iwaservice.sbwarmory.item.GasTorchItem(new Item.Properties().durability(1200)));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.EodRobotEntity>> EOD_ROBOT = ENTITY_TYPES.register(
            "eod_robot",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.EodRobotEntity>of(
                            uk.iwaservice.sbwarmory.entity.EodRobotEntity::new, MobCategory.MISC)
                    .sized(0.85f, 0.9f)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("eod_robot"));

    public static final RegistryObject<Item> EOD_ROBOT_ITEM = ITEMS.register("eod_robot",
            () -> new uk.iwaservice.sbwarmory.item.EodRobotItem(new Item.Properties().stacksTo(1)));

    // Same size/tracking as SBW's own target.
    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.AdvancedTargetEntity>> ADVANCED_TARGET = ENTITY_TYPES.register(
            "advanced_target",
            () -> EntityType.Builder.<uk.iwaservice.sbwarmory.entity.AdvancedTargetEntity>of(
                            uk.iwaservice.sbwarmory.entity.AdvancedTargetEntity::new, MobCategory.MISC)
                    .sized(0.875f, 2.0f)
                    .setTrackingRange(64)
                    .setUpdateInterval(3)
                    .build("advanced_target"));

    public static final RegistryObject<Item> ADVANCED_TARGET_DEPLOYER_ITEM = ITEMS.register("advanced_target_deployer",
            () -> new uk.iwaservice.sbwarmory.item.AdvancedTargetDeployerItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> INFINITE_AMMO_BOX_ITEM = ITEMS.register("infinite_ammo_box",
            () -> new uk.iwaservice.sbwarmory.item.InfiniteAmmoBoxItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> VEHICLE_AMMO_BOX_ITEM = ITEMS.register("vehicle_ammo_box",
            () -> new uk.iwaservice.sbwarmory.item.VehicleAmmoBoxItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> VEHICLE_BATTERY_PACK_ITEM = ITEMS.register("vehicle_battery_pack",
            () -> new uk.iwaservice.sbwarmory.item.VehicleBatteryPackItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<EntityType<MushroomCloudEntity>> MUSHROOM_CLOUD = ENTITY_TYPES.register(
            "mushroom_cloud",
            () -> EntityType.Builder.<MushroomCloudEntity>of(MushroomCloudEntity::new, MobCategory.MISC)
                    .sized(0.1f, 0.1f)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build("mushroom_cloud"));

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.CivilianCarEntity>> PROBOX_WAGON =
            civilianCar("probox_wagon", 2.25f, 1.95f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.CivilianCarEntity>> HIACE_VAN =
            civilianCar("hiace_van", 2.25f, 2.6f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.CivilianCarEntity>> LUXURY_SEDAN =
            civilianCar("luxury_sedan", 2.5f, 2.0f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.CivilianCarEntity>> PROBOX_MG =
            civilianCar("probox_mg", 2.25f, 1.95f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.HovercraftEntity>> HOVERCRAFT =
            vehicle("hovercraft", uk.iwaservice.sbwarmory.entity.HovercraftEntity::new, 3.0f, 2.0f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.CivilianCarEntity>> ASSAULT_BOAT =
            civilianCar("assault_boat", 3.0f, 2.0f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.MotorcycleEntity>> MOTORCYCLE =
            vehicle("motorcycle", uk.iwaservice.sbwarmory.entity.MotorcycleEntity::new, 1.0f, 1.5f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.ArmoredVehicleEntity>> AAV7 =
            vehicle("aav7", uk.iwaservice.sbwarmory.entity.ArmoredVehicleEntity::new, 4.0f, 3.5f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.ArmoredVehicleEntity>> LAV =
            vehicle("lav", uk.iwaservice.sbwarmory.entity.ArmoredVehicleEntity::new, 2.75f, 2.75f);

    public static final RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.ArmoredVehicleEntity>> LAV_NOGUN =
            vehicle("lav_nogun", uk.iwaservice.sbwarmory.entity.ArmoredVehicleEntity::new, 2.75f, 2.75f);

    private static RegistryObject<EntityType<uk.iwaservice.sbwarmory.entity.CivilianCarEntity>> civilianCar(
            String id, float width, float height) {
        return vehicle(id, uk.iwaservice.sbwarmory.entity.CivilianCarEntity::new, width, height);
    }

    // Builder settings mirror SBW's own ModEntities.vehicle() helper.
    private static <T extends com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity> RegistryObject<EntityType<T>> vehicle(
            String id, EntityType.EntityFactory<T> factory, float width, float height) {
        return ENTITY_TYPES.register(id,
                () -> EntityType.Builder.of(factory, MobCategory.MISC)
                        .sized(width, height)
                        .setTrackingRange(512)
                        .setUpdateInterval(1)
                        .fireImmune()
                        .build(id));
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.sbwarmory"))
            .icon(() -> new ItemStack(TAB_ICON_ITEM.get()))
            .displayItems((params, output) -> {
                output.accept(SMOKE_CLUSTER_GRENADE_ITEM.get());
                output.accept(CLUSTER_GRENADE_ITEM.get());
                output.accept(SPRING_GRENADE_ITEM.get());
                output.accept(THROWING_KNIFE_ITEM.get());
                output.accept(GRENADE_CARBINE_ITEM.get());
                output.accept(GRENADE_CARBINE_BLUEPRINT_ITEM.get());
                output.accept(CLUSTER_GRENADE_AMMO_ITEM.get());
                output.accept(CLUSTER_SMOKE_AMMO_ITEM.get());
                output.accept(SRAW_LAUNCHER_ITEM.get());
                output.accept(SRAW_MISSILE_ITEM.get());
                output.accept(SRAW_MISSILE_BLUEPRINT_ITEM.get());
                output.accept(LASER_DESIGNATOR_ITEM.get());
                output.accept(ARTILLERY_DESIGNATOR_ITEM.get());
                output.accept(BEAST_MISSILE_DESIGNATOR_ITEM.get());
                output.accept(ACTIVE_DEFENSE_SYSTEM_ITEM.get());
                output.accept(GAS_TORCH_ITEM.get());
                output.accept(EOD_ROBOT_ITEM.get());
                output.accept(ADVANCED_TARGET_DEPLOYER_ITEM.get());
                output.accept(ICED_TEA_ITEM.get());
                output.accept(WOK_ITEM.get());
                output.accept(WOK_FRIED_RICE_ITEM.get());
                output.accept(FRIED_RICE_ITEM.get());
                output.accept(COMA_GRENADE_ITEM.get());
                output.accept(FLASHBANG_GRENADE_ITEM.get());
                output.accept(STUN_GRENADE_ITEM.get());
                output.accept(RKG_3_ITEM.get());
                output.accept(NIGHT_VISION_GOGGLES_ITEM.get());
                output.accept(NIGHT_VISION_GOGGLES_RED_ITEM.get());
                output.accept(HELMET_BLUE_ITEM.get());
                output.accept(HELMET_RED_ITEM.get());
                output.accept(CONCRETE_BARRIER_ITEM.get());
                output.accept(CONCRETE_BLOCK_ITEM.get());
                output.accept(INFINITE_AMMO_BOX_ITEM.get());
            })
            .build());

    /** Our vehicles, each as an SBW container (place it to deploy the vehicle), plus the vehicle refill items. */
    public static final RegistryObject<CreativeModeTab> VEHICLE_TAB = TABS.register("vehicles", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.sbwarmory.vehicles"))
            .icon(() -> com.atsuishio.superbwarfare.item.container.ContainerBlockItem.createInstance(PROBOX_WAGON.get()))
            .withTabsBefore(TAB.getKey())
            .displayItems((params, output) -> {
                for (var vehicle : java.util.List.of(PROBOX_WAGON, HIACE_VAN, LUXURY_SEDAN, PROBOX_MG, MOTORCYCLE, HOVERCRAFT, ASSAULT_BOAT, AAV7, LAV, LAV_NOGUN)) {
                    output.accept(com.atsuishio.superbwarfare.item.container.ContainerBlockItem.createInstance(vehicle.get()));
                }
                output.accept(VEHICLE_AMMO_BOX_ITEM.get());
                output.accept(VEHICLE_BATTERY_PACK_ITEM.get());
            })
            .build());

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        BLOCKS.register(modBus);
        ENTITY_TYPES.register(modBus);
        TABS.register(modBus);
        PARTICLE_TYPES.register(modBus);
        SOUND_EVENTS.register(modBus);
        MOB_EFFECTS.register(modBus);
    }

    private ModRegistry() {}
}
