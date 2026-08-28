package com.kemal.rharvest;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

final class HarvestDrops {
    private static final Map<Material, Material> REPLANT_ITEMS = replantItems();

    private HarvestDrops() {
    }

    static void chargeReplantItem(Material crop, List<ItemStack> drops) {
        if (replantItem(crop) == null) {
            return;
        }

        for (int index = 0; index < drops.size(); index++) {
            ItemStack drop = drops.get(index);
            int remaining = remainingAmount(crop, drop.getType(), drop.getAmount());
            if (remaining == drop.getAmount()) {
                continue;
            }
            if (remaining == 0) {
                drops.remove(index);
            } else {
                drop.setAmount(remaining);
            }
            return;
        }
    }

    static Material replantItem(Material crop) {
        return REPLANT_ITEMS.get(crop);
    }

    static int remainingAmount(Material crop, Material drop, int amount) {
        return drop == replantItem(crop) ? Math.max(0, amount - 1) : amount;
    }

    static void applyFortune(ItemStack tool, List<ItemStack> drops) {
        int level = tool.getEnchantmentLevel(Enchantment.FORTUNE);
        if (level <= 0) {
            return;
        }
        var rng = ThreadLocalRandom.current();
        for (ItemStack drop : drops) {
            int bonus = rng.nextInt(level + 1);
            if (bonus > 0) {
                drop.setAmount(drop.getAmount() + bonus);
            }
        }
    }

    private static Map<Material, Material> replantItems() {
        var seeds = new EnumMap<Material, Material>(Material.class);
        seeds.put(Material.WHEAT, Material.WHEAT_SEEDS);
        seeds.put(Material.CARROTS, Material.CARROT);
        seeds.put(Material.POTATOES, Material.POTATO);
        seeds.put(Material.BEETROOTS, Material.BEETROOT_SEEDS);
        seeds.put(Material.NETHER_WART, Material.NETHER_WART);
        seeds.put(Material.COCOA, Material.COCOA_BEANS);
        seeds.put(Material.SWEET_BERRY_BUSH, Material.SWEET_BERRIES);
        return Map.copyOf(seeds);
    }
}
