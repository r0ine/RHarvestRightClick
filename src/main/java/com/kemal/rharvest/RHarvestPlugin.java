package com.kemal.rharvest;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class RHarvestPlugin extends JavaPlugin implements TabCompleter {
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private Set<Material> enabledCrops = EnumSet.noneOf(Material.class);
    private Set<String> disabledWorlds = Set.of();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadSettings();
        getServer().getPluginManager().registerEvents(new HarvestListener(this), this);
        var command = getCommand("rharvest");
        if (command == null) {
            throw new IllegalStateException("rharvest komutu plugin.yml içinde tanımlı değil");
        }
        command.setExecutor(this);
        command.setTabCompleter(this);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("rharvest.admin")) {
            tell(sender, "no-permission");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            reloadSettings();
            tell(sender, "config-reloaded", "%count%", Integer.toString(enabledCrops.size()));
            return true;
        }
        tell(sender, "usage");
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                 @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && "reload".startsWith(args[0].toLowerCase(Locale.ROOT))) {
            return List.of("reload");
        }
        return List.of();
    }

    boolean canHarvest(Material crop) {
        return enabledCrops.contains(crop);
    }

    boolean isDisabledWorld(String worldName) {
        return disabledWorlds.contains(worldName.toLowerCase(Locale.ROOT));
    }

    void tell(CommandSender recipient, String key, String... replacements) {
        String prefix = getConfig().getString("messages.prefix", "");
        String raw = getConfig().getString("messages." + key, "<red>Eksik mesaj: " + key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            raw = raw.replace(replacements[i], replacements[i + 1]);
        }
        recipient.sendMessage(miniMessage.deserialize(prefix + raw));
    }

    private void reloadSettings() {
        var crops = EnumSet.noneOf(Material.class);
        for (String configuredName : getConfig().getStringList("enabled-crops")) {
            Material material = Material.matchMaterial(configuredName);
            if (material == null || !material.isBlock()) {
                getLogger().warning("Geçersiz ürün adı atlandı: " + configuredName);
                continue;
            }
            crops.add(material);
        }
        enabledCrops = crops;
        disabledWorlds = getConfig().getStringList("disabled-worlds").stream()
                .map(name -> name.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }
}
