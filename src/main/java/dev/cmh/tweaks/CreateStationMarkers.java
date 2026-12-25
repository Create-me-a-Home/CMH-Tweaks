package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;

/**
 * Create stations as Ember's Atlas markers, in the "Create stations" group. Create draws its train map only on
 * Xaero's World Map, JourneyMap and FTB Chunks, and Ember's Atlas has no API to draw tracks or trains: its client
 * API adds markers, so the stations at least show on the map, the minimap and as waypoints.
 * <p>
 * Every few seconds the stations of the client's copy of Create's track network are compared with the last ones
 * sent. When they change, and after joining a world, the group is cleared and filled again, so renamed and removed
 * stations do not linger. The markers are the player's own: they stay if this mod is removed.
 */
public final class CreateStationMarkers {
    static final String GROUP = "Create stations";
    private static final int COLOR = 0xFFD9A441; // brass
    private static final int INTERVAL_TICKS = 100;
    private static final Logger LOGGER = LoggerFactory.getLogger("CMH Tweaks");
    private static final boolean ENABLED =
            FabricLoader.getInstance().isModLoaded("create") && FabricLoader.getInstance().isModLoaded("embersatlas");

    record Station(String name, BlockPos pos, RegistryKey<World> dimension) {
    }

    private static Atlas atlas;
    private static boolean failed;
    private static ClientWorld world;
    private static Set<Station> sent;
    private static int countdown;

    private CreateStationMarkers() {
    }

    public static void tick(MinecraftClient client) {
        if (!ENABLED || failed) return;
        if (client.world != world) {
            world = client.world;
            sent = null;
            countdown = 0;
        }
        if (world == null || --countdown > 0) return;
        countdown = INTERVAL_TICKS;
        try {
            if (atlas == null) atlas = Atlas.resolve(Class.forName("dev.tysontheember.embersatlas.api.AtlasClientApi"));
            if (!atlas.available()) return;
            Set<Station> stations = CreateStations.read();
            if (stations.equals(sent)) return;
            atlas.clearGroup(GROUP);
            for (Station station : stations) atlas.addWaypoint(station);
            sent = stations;
        } catch (Throwable e) {
            failed = true; // one warning, then no more tries until the game restarts
            LOGGER.warn("Create stations are not shown on Ember's Atlas: {}", e.toString());
        }
    }

    /**
     * Ember's Atlas client API, called through reflection as its documentation does for Ember's Questing. The
     * documentation does not say whether its methods are static, so both forms are accepted.
     */
    record Atlas(@Nullable Object target, Method availableCall, Method addCall, Method clearCall) {
        static Atlas resolve(Class<?> api) throws ReflectiveOperationException {
            Method available = api.getMethod("available");
            Method add = api.getMethod("addWaypoint", BlockPos.class, String.class, RegistryKey.class, String.class, int.class);
            Method clear = api.getMethod("clearGroup", String.class);
            return new Atlas(Modifier.isStatic(available.getModifiers()) ? null : instance(api), available, add, clear);
        }

        private static Object instance(Class<?> api) throws ReflectiveOperationException {
            for (Method method : api.getMethods()) {
                if (Modifier.isStatic(method.getModifiers()) && method.getParameterCount() == 0 && api.isAssignableFrom(method.getReturnType())) {
                    return method.invoke(null);
                }
            }
            for (Field field : api.getFields()) {
                if (Modifier.isStatic(field.getModifiers()) && api.isAssignableFrom(field.getType())) return field.get(null);
            }
            throw new NoSuchMethodException("no AtlasClientApi instance");
        }

        boolean available() throws ReflectiveOperationException {
            return (boolean) availableCall.invoke(target);
        }

        void addWaypoint(Station station) throws ReflectiveOperationException {
            addCall.invoke(target, station.pos(), station.name(), station.dimension(), GROUP, COLOR);
        }

        void clearGroup(String group) throws ReflectiveOperationException {
            clearCall.invoke(target, group);
        }
    }
}
