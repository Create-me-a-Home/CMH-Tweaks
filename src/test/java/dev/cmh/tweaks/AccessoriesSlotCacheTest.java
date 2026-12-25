package dev.cmh.tweaks;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessoriesSlotCacheTest {
    private final Object ring = new Object();
    private final Object sword = new Object();
    private final Object fits = new Object();

    @BeforeEach
    void forgetEverything() {
        AccessoriesSlotCache.onTagsChanged();
    }

    @Test
    void remembersEachItemAndSlot() {
        AccessoriesSlotCache.remember(ring, "ring", fits, AccessoriesSlotCache.generation());
        assertEquals(fits, AccessoriesSlotCache.known(ring, "ring"));
        assertNull(AccessoriesSlotCache.known(ring, "necklace"), "another slot is asked to Accessories");
        assertNull(AccessoriesSlotCache.known(sword, "ring"), "another item is asked to Accessories");
    }

    @Test
    void newTagsForgetTheAnswers() {
        AccessoriesSlotCache.remember(ring, "ring", fits, AccessoriesSlotCache.generation());
        AccessoriesSlotCache.onTagsChanged();
        assertNull(AccessoriesSlotCache.known(ring, "ring"));
    }

    @Test
    void anAnswerWorkedOutBeforeNewTagsIsNotKept() {
        int generation = AccessoriesSlotCache.generation();
        AccessoriesSlotCache.onTagsChanged();
        AccessoriesSlotCache.remember(ring, "ring", fits, generation);
        assertNull(AccessoriesSlotCache.known(ring, "ring"));
    }

    @Test
    void onlyAccessoriesBeta49IsCached() {
        assertTrue(AccessoriesSlotCache.supports("1.0.0-beta.49+1.20.1"));
        assertFalse(AccessoriesSlotCache.supports("1.0.0-beta.50+1.20.1"));
        assertFalse(AccessoriesSlotCache.supports("1.0.0-beta.49+1.21.1"));
        assertFalse(AccessoriesSlotCache.supports(""));
    }
}
