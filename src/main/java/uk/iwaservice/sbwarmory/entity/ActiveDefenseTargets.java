package uk.iwaservice.sbwarmory.entity;

import uk.iwaservice.sbwarmory.ModConfig;
import uk.iwaservice.sbwarmory.SbwArmoryMod;
import com.atsuishio.superbwarfare.entity.projectile.GunGrenadeEntity;
import com.atsuishio.superbwarfare.entity.projectile.HandGrenadeEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * What {@link ActiveDefenseSystemEntity} shoots down, from the {@code activeDefenseSystem.targets}
 * server config list. Entries are entity IDs ({@code superbwarfare:rgo_grenade}), entity type tags
 * ({@code #mod:tag}) or one of these groups, which also cover subclasses added by other addons:
 * <ul>
 *   <li>{@code @gun_grenade} - SuperbWarfare 40mm grenades ({@link GunGrenadeEntity}), minus our own
 *   guided missiles that only extend it for convenience ({@link GuidedMissile})</li>
 *   <li>{@code @hand_grenade} - SuperbWarfare hand grenades ({@link HandGrenadeEntity}) incl. ours</li>
 *   <li>{@code @lrtactical} - every LesRaisins Tactical Equipments thrown grenade, if installed</li>
 * </ul>
 * A creeper only ever counts while it is swelling toward detonation, and players are never targets.
 * The list is re-parsed whenever the config value changes, so a reload applies to placed devices too.
 */
public final class ActiveDefenseTargets {

    // Soft dependency on "LesRaisins Tactical Equipments" (me.xjqsh.lrtactical) - resolved by name,
    // not a compile/build.gradle dependency, so this mod works fine whether or not that one is
    // installed. me.xjqsh.lrtactical.entity.ThrowableItemEntity is the shared base every one of their
    // thrown grenades (frag/smoke/sticky/stun/effect-cloud) extends; their lingering gas cloud left
    // behind after detonation (SpEffectCloudEntity) extends vanilla AreaEffectCloud instead, so it's
    // correctly excluded without needing to name it.
    private static final Class<?> LRTACTICAL_THROWABLE_CLASS = resolveOptionalClass("me.xjqsh.lrtactical.entity.ThrowableItemEntity");

    private static List<? extends String> parsedFrom;
    private static Set<ResourceLocation> ids = Set.of();
    private static List<TagKey<EntityType<?>>> tags = List.of();
    private static boolean gunGrenades;
    private static boolean handGrenades;
    private static boolean lrTactical;

    private static Class<?> resolveOptionalClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    /** Config validator: an ID, a #tag, or an @group name. Unknown IDs/tags just never match. */
    public static boolean isValidEntry(Object entry) {
        if (!(entry instanceof String s) || s.isEmpty()) {
            return false;
        }
        if (s.startsWith("@")) {
            return s.length() > 1;
        }
        return ResourceLocation.tryParse(s.startsWith("#") ? s.substring(1) : s) != null;
    }

    public static boolean matches(Entity entity) {
        if (entity instanceof Player) {
            return false;
        }
        refresh();
        if (entity instanceof Creeper creeper && creeper.getSwellDir() <= 0) {
            return false; // a calm creeper standing nearby isn't a threat yet
        }
        if (gunGrenades && entity instanceof GunGrenadeEntity && !(entity instanceof GuidedMissile)) {
            return true;
        }
        if (handGrenades && entity instanceof HandGrenadeEntity) {
            return true;
        }
        if (lrTactical && LRTACTICAL_THROWABLE_CLASS != null && LRTACTICAL_THROWABLE_CLASS.isInstance(entity)) {
            return true;
        }
        if (ids.contains(EntityType.getKey(entity.getType()))) {
            return true;
        }
        for (TagKey<EntityType<?>> tag : tags) {
            if (entity.getType().is(tag)) {
                return true;
            }
        }
        return false;
    }

    private static void refresh() {
        List<? extends String> entries = ModConfig.ACTIVE_DEFENSE_TARGETS.get();
        if (entries == parsedFrom) {
            return;
        }
        Set<ResourceLocation> newIds = new HashSet<>();
        List<TagKey<EntityType<?>>> newTags = new ArrayList<>();
        boolean gun = false, hand = false, lr = false;
        for (String entry : entries) {
            switch (entry) {
                case "@gun_grenade" -> gun = true;
                case "@hand_grenade" -> hand = true;
                case "@lrtactical" -> lr = true;
                default -> {
                    if (entry.startsWith("@")) {
                        SbwArmoryMod.LOGGER.warn("Unknown active defense target group '{}' - ignored", entry);
                    } else if (entry.startsWith("#")) {
                        newTags.add(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(entry.substring(1))));
                    } else {
                        newIds.add(new ResourceLocation(entry));
                    }
                }
            }
        }
        ids = newIds;
        tags = newTags;
        gunGrenades = gun;
        handGrenades = hand;
        lrTactical = lr;
        parsedFrom = entries;
    }

    private ActiveDefenseTargets() {}
}
