package dev.cmh.tweaks;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TclayerGroupInfoTest {
    /** What TCLayer 3.8.1-beta.14 does in WrappingTrinketsUtils.filterGroupInfo. */
    private static String tclayer(String name) {
        return name.replaceAll("(trinket_group_).*-", "");
    }

    @Test
    void sameResultAsTclayerForGroupAndSlotNames() {
        List<String> names = List.of("ring", "hand/ring", "trinket_group_hand-ring", "trinket_group_chest-necklace",
                "trinket_group_offhand-glove", "trinket_group_", "trinket_group_-", "trinket_group_a-b-c",
                "trinket_group_legs-belt-trinket_group_feet-shoes", "xtrinket_group_head-hat", "head-hat",
                "TRINKET_GROUP_hand-ring", "trinket_group_hand", "", "-", "trinket_group_hand-ring\nnext-line",
                "accessories:ring", "trinkets:hand/ring", "trinket_group_hand-ring$1");
        for (String name : names) {
            assertEquals(tclayer(name), TclayerGroupInfo.filter(name), name);
        }
    }

    @Test
    void onlyTclayer381Beta14IsPatched() {
        assertTrue(TclayerGroupInfo.supports("3.8.1+beta.14"));
        assertFalse(TclayerGroupInfo.supports("3.8.1+beta.15"));
        assertFalse(TclayerGroupInfo.supports("3.8.2"));
        assertFalse(TclayerGroupInfo.supports(""));
    }
}
