package dev.elysium.cosmetics.gui;

import dev.elysium.core.gui.ElysiumGui;
import dev.elysium.core.gui.ItemBuilder;
import dev.elysium.cosmetics.ElysiumCosmetics;
import dev.elysium.cosmetics.manager.SkinData;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import java.util.List;
import java.util.Map;

public class AdminSkinGui extends ElysiumGui {

    private final ElysiumCosmetics plugin;

    public AdminSkinGui(ElysiumCosmetics plugin) {
        super("&c&lQuản Lý Skin (Admin)", 54);
        this.plugin = plugin;
    }

    @Override
    public void build(Player player) {
        // Decorate background
        ItemStack glass = new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build();
        fill(glass);

        Map<String, List<SkinData>> allSkins = plugin.getCosmeticManager().getAllSkinsMap();
        int slot = 0;

        for (Map.Entry<String, List<SkinData>> entry : allSkins.entrySet()) {
            String weaponId = entry.getKey();
            for (SkinData skin : entry.getValue()) {
                if (slot >= 54) break;

                ItemStack skinItem = new ItemBuilder(Material.NAME_TAG)
                        .name("§eThẻ Skin: " + skin.getDisplayName())
                        .lore(
                                "§7Vũ khí: §b" + weaponId,
                                "§7ID Skin: §f" + skin.getSkinId(),
                                "",
                                "§a[Click] §fđể lấy thẻ Skin này vào túi đồ."
                        )
                        .customModelData(skin.getModelData())
                        .glow()
                        .build();

                setButton(slot++, new dev.elysium.core.gui.GuiButton(skinItem, e -> {
                    e.setCancelled(true);
                    giveSkinCard(player, weaponId, skin);
                }));
            }
        }
    }

    private void giveSkinCard(Player player, String weaponId, SkinData skin) {
        ItemStack item = new ItemBuilder(Material.NAME_TAG)
                .name("§eThẻ Skin: " + skin.getDisplayName())
                .lore(
                        "§7Sử dụng (Chuột Phải) để",
                        "§7mở khóa vĩnh viễn Skin này.",
                        "",
                        "§e★ §fSkin: " + skin.getDisplayName(),
                        "§e★ §fVũ khí: §b" + weaponId
                )
                .glow()
                .build();
        
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(new NamespacedKey(plugin, "cosmetic_weapon"), PersistentDataType.STRING, weaponId);
        pdc.set(new NamespacedKey(plugin, "cosmetic_skin"), PersistentDataType.STRING, skin.getSkinId());
        item.setItemMeta(meta);
        
        player.getInventory().addItem(item);
        player.sendMessage("§a[Admin] Đã lấy thẻ Skin: " + skin.getDisplayName());
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
    }
}
