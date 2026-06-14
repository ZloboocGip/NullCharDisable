package org.nooll.nullCharDisable;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class NullCharDisable extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onEnchantItem(EnchantItemEvent event) {
        Material material = event.getItem().getType();

        List<String> f = getConfig().getStringList("disabled-enchants." + material.name());
        List<String> all = getConfig().getStringList("disabled-enchants.ALL");

        event.getEnchantsToAdd().entrySet().removeIf(entry -> {
            String enchantName = entry.getKey().getKey().getKey();

            for (String blocked : f) {
                if (blocked.equalsIgnoreCase(enchantName)) {
                    return true;
                }
            }

            for (String blocked : all) {
                if (blocked.equalsIgnoreCase(enchantName)) {
                    return true;
                }
            }

            return false;
        });

        if (event.getEnchantsToAdd().isEmpty()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inventory = event.getInventory();

        ItemStack baseItem = inventory.getItem(0);
        ItemStack secondItem = inventory.getItem(1);
        ItemStack result = event.getResult();

        if (baseItem == null || result == null || baseItem.getType().isAir() || result.getType().isAir()) {
            return;
        }

        Material material = baseItem.getType();

        List<String> bit = getConfig().getStringList("disabled-enchants." + material.name());
        List<String> all = getConfig().getStringList("disabled-enchants.ALL");

        for (Map.Entry<Enchantment, Integer> entry : result.getEnchantments().entrySet()) {
            String enchantName = entry.getKey().getKey().getKey();

            for (String blocked : bit) {
                if (blocked.equalsIgnoreCase(enchantName)) {
                    event.setResult(null);
                    return;
                }
            }

            for (String blocked : all) {
                if (blocked.equalsIgnoreCase(enchantName)) {
                    event.setResult(null);
                    return;
                }
            }
        }

        if (secondItem != null && secondItem.getType() == Material.ENCHANTED_BOOK) {
            ItemMeta meta = secondItem.getItemMeta();

            if (meta instanceof EnchantmentStorageMeta storageMeta) {
                for (Map.Entry<Enchantment, Integer> entry : storageMeta.getStoredEnchants().entrySet()) {
                    String enchantName = entry.getKey().getKey().getKey();

                    for (String blocked : bit) {
                        if (blocked.equalsIgnoreCase(enchantName)) {
                            event.setResult(null);
                            return;
                        }
                    }

                    for (String blocked : all) {
                        if (blocked.equalsIgnoreCase(enchantName)) {
                            event.setResult(null);
                            return;
                        }
                    }
                }
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage("§aNullCharDisable перезагружен.");
            return true;
        }

        sender.sendMessage("§cИспользование: /nullchardisable reload");
        return true;
    }
}