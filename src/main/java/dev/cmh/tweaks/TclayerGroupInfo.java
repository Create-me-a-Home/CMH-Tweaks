package dev.cmh.tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

import java.util.regex.Pattern;

/**
 * TCLayer turns Trinkets slot group names into Accessories names with String.replaceAll, which compiles its pattern on
 * every call. It runs for every check of an accessory tag on an item, so millions of times while EMI loads its search.
 * Same pattern, compiled once: String.replaceAll is defined as exactly this.
 */
public final class TclayerGroupInfo {
    private static final Pattern GROUP_INFO = Pattern.compile("(trinket_group_).*-");

    private TclayerGroupInfo() {
    }

    public static String filter(String name) {
        return GROUP_INFO.matcher(name).replaceAll("");
    }

    public static boolean supports(String version) {
        return "3.8.1+beta.14".equals(version);
    }

    /** Config switch on, and the TCLayer version this was read from. */
    public static boolean enabled() {
        return Enabled.VALUE;
    }

    private static final class Enabled {
        static final boolean VALUE = compute();

        private static boolean compute() {
            if (!TweaksConfig.get().tclayerRegexFix()) return false;
            String version = FabricLoader.getInstance().getModContainer("tclayer")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("");
            if (supports(version)) return true;
            LoggerFactory.getLogger("CMH Tweaks").warn("TCLayer {} is not 3.8.1-beta.14: its group name filter is left alone", version);
            return false;
        }
    }
}
