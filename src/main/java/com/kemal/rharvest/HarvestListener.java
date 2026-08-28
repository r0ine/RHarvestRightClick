package com.kemal.rharvest;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;

final class HarvestListener implements Listener {
    private final RHarvestPlugin plugin;

    HarvestListener(RHarvestPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        Block crop = event.getClickedBlock();
        if (crop == null
                || !player.hasPermission("rharvest.use")
                || plugin.isDisabledWorld(crop.getWorld().getName())
                || !plugin.canHarvest(crop.getType())) {
            return;
        }
        if (player.isSneaking() && plugin.getConfig().getBoolean("sneak-bypasses-harvest", true)) {
            return;
        }
        if (!(crop.getBlockData() instanceof Ageable ageable) || ageable.getAge() < ageable.getMaximumAge()) {
            return;
        }

        event.setCancelled(true);
        ItemStack tool = player.getInventory().getItemInMainHand();
        var drops = new ArrayList<>(crop.getDrops(tool, player));
        if (plugin.getConfig().getBoolean("fortune-bonus", true)) {
            HarvestDrops.applyFortune(tool, drops);
        }
        if (plugin.getConfig().getBoolean("charge-one-seed-for-replant", true)) {
            HarvestDrops.chargeReplantItem(crop.getType(), drops);
        }

        Ageable replanted = (Ageable) ageable.clone();
        replanted.setAge(0);
        crop.setBlockData(replanted, false);
        giveDrops(player, crop, drops);

        if (plugin.getConfig().getBoolean("play-sound", true)) {
            crop.getWorld().playSound(crop.getLocation(), Sound.BLOCK_CROP_BREAK, 0.8f, 1.1f);
        }
        if (plugin.getConfig().getBoolean("show-particles", true)) {
            crop.getWorld().spawnParticle(Particle.COMPOSTER, crop.getLocation().add(0.5, 0.6, 0.5), 5, 0.2, 0.2, 0.2);
        }
    }

    private void giveDrops(Player player, Block crop, Collection<ItemStack> drops) {
        for (ItemStack drop : drops) {
            var overflow = player.getInventory().addItem(drop);
            overflow.values().forEach(stack -> crop.getWorld().dropItemNaturally(crop.getLocation(), stack));
        }
    }

}
