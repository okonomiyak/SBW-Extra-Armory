package uk.iwaservice.sbwarmory.client;

import uk.iwaservice.sbwarmory.SbwArmoryMod;
import uk.iwaservice.sbwarmory.entity.EodRobotEntity;
import uk.iwaservice.sbwarmory.entity.ExplosiveDefusal;
import uk.iwaservice.sbwarmory.item.EodRobotMonitor;
import uk.iwaservice.sbwarmory.network.ControlEodRobotPacket;
import uk.iwaservice.sbwarmory.network.ModNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client side of driving an EOD robot: camera, inputs and HUD. The server decides who is operating. */
@Mod.EventBusSubscriber(modid = SbwArmoryMod.MODID, value = Dist.CLIENT)
public final class EodRobotControl {

    private static final float START_PITCH = 15.0F;

    private static EodRobotEntity robot;
    private static LocalPlayer operator;
    private static float savedYaw;
    private static float savedPitch;
    private static CameraType savedCameraType;
    private static float lastRobotYaw;
    private static float yawStep;

    private static boolean isControlling() {
        return robot != null && Minecraft.getInstance().getCameraEntity() == robot;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        // A respawn or dimension change replaces the player object.
        if (player == null || mc.level == null || (robot != null && player != operator)) {
            stop();
            return;
        }

        EodRobotEntity found = null;
        if (robot != null || EodRobotMonitor.isLinked(player.getMainHandItem())
                || EodRobotMonitor.isLinked(player.getOffhandItem())) {
            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity instanceof EodRobotEntity candidate && candidate.getOperatorId() == player.getId()) {
                    found = candidate;
                    break;
                }
            }
        }
        if (found != robot) {
            stop();
            if (found != null) {
                start(mc, player, found);
            }
        }
        if (robot == null) {
            return;
        }

        yawStep = Mth.wrapDegrees(robot.getYRot() - lastRobotYaw);
        lastRobotYaw = robot.getYRot();
        player.setYRot(player.getYRot() + yawStep);
        player.yRotO += yawStep;
        // Vanilla stops reading movement keys for a player who isn't the camera, but keeps the last values.
        player.xxa = 0;
        player.zza = 0;
        player.setJumping(false);
        mc.options.setCameraType(CameraType.FIRST_PERSON);

        Options options = mc.options;
        boolean active = mc.screen == null;
        int forward = active ? (options.keyUp.isDown() ? 1 : 0) - (options.keyDown.isDown() ? 1 : 0) : 0;
        int turn = active ? (options.keyRight.isDown() ? 1 : 0) - (options.keyLeft.isDown() ? 1 : 0) : 0;
        ModNetworking.CHANNEL.sendToServer(new ControlEodRobotPacket(robot.getId(), (byte) forward, (byte) turn,
                active && options.keyUse.isDown(), active && options.keyShift.isDown(),
                player.getYRot()));
    }

    private static void start(Minecraft mc, LocalPlayer player, EodRobotEntity target) {
        robot = target;
        operator = player;
        savedYaw = player.getYRot();
        savedPitch = player.getXRot();
        savedCameraType = mc.options.getCameraType();
        lastRobotYaw = target.getYRot();
        yawStep = 0;
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        player.setYRot(target.getYRot());
        player.yRotO = target.getYRot();
        player.setXRot(START_PITCH);
        player.xRotO = START_PITCH;
        mc.setCameraEntity(target);
    }

    private static void stop() {
        if (robot == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        mc.options.setCameraType(savedCameraType);
        if (mc.player != null) {
            if (mc.player == operator) {
                operator.setYRot(savedYaw);
                operator.yRotO = savedYaw;
                operator.setXRot(savedPitch);
                operator.xRotO = savedPitch;
            }
            if (mc.getCameraEntity() == robot) {
                mc.setCameraEntity(mc.player);
            }
        }
        robot = null;
        operator = null;
    }

    /** Mouse look turns the camera freely; the robot's own heading is only the starting point. */
    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !isControlling()) {
            return;
        }
        float partialTick = (float) event.getPartialTick();
        // The robot's turn is added once per tick; spread it over the frames.
        event.setYaw(player.getViewYRot(partialTick) - yawStep * (1 - partialTick));
        event.setPitch(player.getViewXRot(partialTick));
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (isControlling()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (isControlling()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !isControlling()) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        Options options = mc.options;
        graphics.drawString(mc.font, Component.translatable("hud.sbwarmory.eod_robot.distance",
                Math.round(mc.player.distanceTo(robot)), (int) EodRobotEntity.MAX_CONTROL_DISTANCE), 8, 8, 0x55FF55);
        graphics.drawString(mc.font, Component.translatable("hud.sbwarmory.eod_robot.keys",
                options.keyUp.getTranslatedKeyMessage(), options.keyLeft.getTranslatedKeyMessage(),
                options.keyDown.getTranslatedKeyMessage(), options.keyRight.getTranslatedKeyMessage(),
                options.keyUse.getTranslatedKeyMessage(), options.keyShift.getTranslatedKeyMessage()), 8, 20, 0xFFFFFF);

        int progress = robot.getDefuseProgress();
        if (progress > 0) {
            graphics.drawString(mc.font, Component.translatable("hud.sbwarmory.eod_robot.defusing",
                    progress * 100 / ExplosiveDefusal.TICKS), 8, 32, 0xFFAA00);
            graphics.fill(8, 43, 108, 47, 0x80000000);
            graphics.fill(8, 43, 8 + progress * 100 / ExplosiveDefusal.TICKS, 47, 0xFFFFAA00);
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (EodRobotMonitor.isLinked(event.getItemStack())) {
            event.getToolTip().add(Component.translatable("tooltip.sbwarmory.eod_robot_monitor.linked")
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private EodRobotControl() {}
}
