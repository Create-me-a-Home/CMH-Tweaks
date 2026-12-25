package dev.cmh.tweaks;

import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateStationMarkersTest {
    static final List<String> CALLS = new ArrayList<>();
    // A real RegistryKey needs the full Minecraft bootstrap; the parameter types already pin its place in the call.
    static final RegistryKey<World> NETHER = null;

    public static class StaticApi {
        public static boolean available() { return true; }
        public static boolean addWaypoint(BlockPos pos, String name, RegistryKey<World> dim, String group, int color) {
            CALLS.add("add " + pos.toShortString() + " " + name + " " + dim + " " + group + " " + Integer.toHexString(color));
            return true;
        }
        public static int clearGroup(String group) { CALLS.add("clear " + group); return 0; }
    }

    public static class FieldApi {
        public static final FieldApi INSTANCE = new FieldApi();
        public boolean available() { return true; }
        public boolean addWaypoint(BlockPos pos, String name, RegistryKey<World> dim, String group, int color) { CALLS.add("add " + name); return true; }
        public int clearGroup(String group) { CALLS.add("clear " + group); return 0; }
    }

    public static class GetterApi {
        private static final GetterApi INSTANCE = new GetterApi();
        public static GetterApi get() { return INSTANCE; }
        public boolean available() { return false; }
        public boolean addWaypoint(BlockPos pos, String name, RegistryKey<World> dim, String group, int color) { return true; }
        public int clearGroup(String group) { return 0; }
    }

    public static class NoInstanceApi {
        public boolean available() { return true; }
        public boolean addWaypoint(BlockPos pos, String name, RegistryKey<World> dim, String group, int color) { return true; }
        public int clearGroup(String group) { return 0; }
    }

    @Test
    void callsEmbersAtlasWhetherItsApiIsStaticOrNot() throws Exception {
        CALLS.clear();
        CreateStationMarkers.Atlas atlas = CreateStationMarkers.Atlas.resolve(StaticApi.class);
        assertTrue(atlas.available());
        atlas.clearGroup(CreateStationMarkers.GROUP);
        atlas.addWaypoint(new CreateStationMarkers.Station("Gare du Nord", new BlockPos(1, 64, -2), NETHER));
        assertEquals(List.of("clear Create stations", "add 1, 64, -2 Gare du Nord null Create stations ffd9a441"), CALLS);

        CALLS.clear();
        CreateStationMarkers.Atlas.resolve(FieldApi.class).addWaypoint(new CreateStationMarkers.Station("Port", BlockPos.ORIGIN, NETHER));
        assertEquals(List.of("add Port"), CALLS);

        assertEquals(false, CreateStationMarkers.Atlas.resolve(GetterApi.class).available());
        assertThrows(NoSuchMethodException.class, () -> CreateStationMarkers.Atlas.resolve(NoInstanceApi.class));
    }
}
