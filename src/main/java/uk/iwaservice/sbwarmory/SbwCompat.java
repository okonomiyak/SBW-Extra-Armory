package uk.iwaservice.sbwarmory;



/**
 * Lets one jar run on both SuperbWarfare 0.8.9.0 and 0.8.9.1+. Compiled against 0.8.9.1+; the few
 * APIs that differ are bridged here. See build.gradle for running the dev client/server on 0.8.9.0.
 */
public final class SbwCompat {

    /**
     * 0.8.9.0 renders vehicles through GeckoLib (VehicleRenderer + VehicleModel); 0.8.9.1 switched to
     * BasicVehicleRenderer, together with the multi-model resource format (VehicleModelPojo). Detected by
     * that common-side data class rather than the version string, which can carry suffixes like "-hotfix"
     * that Maven ordering would sort below 0.8.9.1.
     */
    public static final boolean LEGACY_VEHICLE_RENDERING = !classExists("com.atsuishio.superbwarfare.resource.vehicle.VehicleModelPojo");

    /** ProjectileEntity's setGravity(float) was renamed setCustomGravity(float) in 0.8.9.1. */
    public static void disableProjectileGravity(Object projectile) {
        for (String name : new String[]{"setCustomGravity", "setGravity"}) {
            try {
                projectile.getClass().getMethod(name, float.class).invoke(projectile, 0f);
                return;
            } catch (NoSuchMethodException ignored) {
                // try the other name
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
        throw new IllegalStateException("No gravity setter on " + projectile.getClass());
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name, false, SbwCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private SbwCompat() {}
}
