package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Accessories checks every slot each time an item's tooltip is built: is the item in the slot's tag, or in
 * accessories:any? With TCLayer, each of these tag checks compiles a pattern and lists all the item's tags, about 4 GB
 * of allocations each time EMI loads its search. The answer depends only on the item's tags, so it is kept per item and
 * slot until the server sends new tags.
 */
public final class AccessoriesSlotCache {
    private record Key(Object item, String slot) {
    }

    private static final Map<Key, Object> ANSWERS = new ConcurrentHashMap<>();
    private static volatile int generation;

    private AccessoriesSlotCache() {
    }

    /** The answer kept for this item and slot, or null when Accessories must work it out. */
    public static Object known(Object item, String slot) {
        return ANSWERS.get(new Key(item, slot));
    }

    /** Read before working an answer out, then given back to {@link #remember}. */
    public static int generation() {
        return generation;
    }

    /** Kept only when no new tags arrived while the answer was worked out. */
    public static synchronized void remember(Object item, String slot, Object answer, int workedOutInGeneration) {
        if (workedOutInGeneration == generation) {
            ANSWERS.put(new Key(item, slot), answer);
        }
    }

    public static synchronized void onTagsChanged() {
        generation++;
        ANSWERS.clear();
    }

    public static boolean supports(String version) {
        return "1.0.0-beta.49+1.20.1".equals(version);
    }

    /** Config switch on, and the Accessories version whose slot validator was read. */
    public static boolean enabled() {
        return Enabled.VALUE;
    }

    private static final class Enabled {
        static final boolean VALUE = compute();

        private static boolean compute() {
            if (!TweaksConfig.get().accessoriesSlotCache()) return false;
            String version = FabricLoader.getInstance().getModContainer("accessories")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
            if (supports(version)) return true;
            LoggerFactory.getLogger("CMH Tweaks").warn("Accessories {} is not 1.0.0-beta.49: its slot answers are not kept", version);
            return false;
        }
    }
}
