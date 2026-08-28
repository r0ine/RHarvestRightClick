package com.kemal.rharvest;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HarvestDropsTest {
    @Test
    void mapsCropToItsReplantItem() {
        assertEquals(Material.WHEAT_SEEDS, HarvestDrops.replantItem(Material.WHEAT));
        assertEquals(Material.CARROT, HarvestDrops.replantItem(Material.CARROTS));
        assertEquals(Material.COCOA_BEANS, HarvestDrops.replantItem(Material.COCOA));
    }

    @Test
    void chargesExactlyOneMatchingItem() {
        assertEquals(0, HarvestDrops.remainingAmount(Material.WHEAT, Material.WHEAT_SEEDS, 1));
        assertEquals(3, HarvestDrops.remainingAmount(Material.CARROTS, Material.CARROT, 4));
    }

    @Test
    void leavesOtherDropsAlone() {
        assertEquals(3, HarvestDrops.remainingAmount(Material.WHEAT, Material.WHEAT, 3));
        assertNull(HarvestDrops.replantItem(Material.MELON));
    }

    @Test
    void mapsSweetBerryBush() {
        assertEquals(Material.SWEET_BERRIES, HarvestDrops.replantItem(Material.SWEET_BERRY_BUSH));
    }
}
