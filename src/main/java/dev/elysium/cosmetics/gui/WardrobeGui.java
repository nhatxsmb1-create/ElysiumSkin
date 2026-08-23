package dev.elysium.cosmetics.gui;

import dev.elysium.core.gui.ElysiumGui;
import dev.elysium.core.gui.ItemBuilder;
import dev.elysium.cosmetics.api.CosmeticAPI;
import dev.elysium.cosmetics.ElysiumCosmetics;
import dev.elysium.cosmetics.manager.SkinData;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class WardrobeGui extends ElysiumGui {

    private final ElysiumCosmetics plugin;
    private final String weaponId;
    private final String weaponName;

    public WardrobeGui(ElysiumCosmetics plugin, String weaponId, String weaponName) {
        super("&8✦ &0Tủ Đồ Skin &8✦", 45);
        this.plugin = plugin;
        this.weaponId = weaponId;
        this.weaponName = weaponName;
    }

    @Override
    public void build(Player player) {
        // Decorate background
        ItemStack glass = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).name(" ").build();
        fill(glass);

        String activeSkin = CosmeticAPI.getActiveSkinId(player, weaponId);
        List<SkinData> skins = plugin.getCosmeticManager().getSkins(weaponId);

        // Default Skin Slot
        int slot = 10;
        
        boolean isDefaultActive = activeSkin.equals("default");
        String defStatus = isDefaultActive ? "&a[Đang Trang Bị]" : "&e[Click để Trang Bị]";
        
        ItemBuilder defaultItemBuilder = new ItemBuilder(Material.ITEM_FRAME)
                .name("&fSkin Mặc Định")
                .lore(
                        "&7Khôi phục ngoại hình gốc",
                        "&7của " + weaponName,
                        "",
                        defStatus
                );
        if (isDefaultActive) defaultItemBuilder.glow();
        ItemStack defaultItem = defaultItemBuilder.build();
        
        setButton(slot++, new dev.elysium.core.gui.GuiButton(defaultItem, e -> {
            e.setCancelled(true);
            equipSkin(player, "default");
        }));

        // Custom Skins
        for (SkinData skin : skins) {
            if (slot == 17 || slot == 26 || slot == 35) slot++; // Skip edges
            if (slot > 34) break; // GUI full

            boolean isActive = activeSkin.equals(skin.getSkinId());
            boolean hasPerm = skin.getPermission() == null || skin.getPermission().isEmpty() || player.hasPermission(skin.getPermission());

            List<String> lore = new ArrayList<>(skin.getLore());
            lore.add("");
            if (isActive) {
                lore.add("&a[Đang Trang Bị]");
            } else if (!hasPerm) {
                lore.add("&c[Chưa Sở Hữu]");
            } else {
                lore.add("&e[Click để Trang Bị]");
            }

            ItemBuilder skinItemBuilder = new ItemBuilder(Material.DIAMOND_SWORD)
                    .name(skin.getDisplayName())
                    .lore(lore)
                    .customModelData(skin.getModelData());
            if (isActive) skinItemBuilder.glow();
            ItemStack skinItem = skinItemBuilder.build();

            setButton(slot++, new dev.elysium.core.gui.GuiButton(skinItem, e -> {
                e.setCancelled(true);
                if (!hasPerm) {
                    player.sendMessage("§cBạn chưa sở hữu Skin này!");
                    player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    return;
                }
                equipSkin(player, skin.getSkinId());
            }));
        }
        
        // Info Item
        ItemStack info = new ItemBuilder(Material.NETHER_STAR)
                .name("&eThông Tin Tủ Đồ")
                .lore(
                        "&7Vũ khí hiện tại: &f" + weaponName,
                        "&7Số lượng Skin: &f" + skins.size(),
                        "",
                        "&7Skin sẽ được tự động áp dụng",
                        "&7khi bạn cầm vũ khí này."
                ).build();
        setButton(4, new dev.elysium.core.gui.GuiButton(info, e -> e.setCancelled(true)));
    }
    
    private void equipSkin(Player player, String skinId) {
        CosmeticAPI.setActiveSkin(player, weaponId, skinId);
        player.sendMessage("§aĐã trang bị skin thành công!");
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1f, 2f);
        
        // Update Inventory immediately via Reflection (supports both Weapon and Item plugins later)
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (Bukkit.getPluginManager().isPluginEnabled("ElysiumWeapon")) {
                try {
                    org.bukkit.inventory.ItemStack hand = player.getInventory().getItemInMainHand();
                    if (hand != null && hand.hasItemMeta()) {
                        Object weaponPlugin = Bukkit.getPluginManager().getPlugin("ElysiumWeapon");
                        Object weaponManager = weaponPlugin.getClass().getMethod("getWeaponManager").invoke(weaponPlugin);
                        
                        String heldId = (String) weaponManager.getClass().getMethod("getHeldWeaponId", Player.class).invoke(weaponManager, player);
                        if (weaponId.equals(heldId)) {
                            ItemStack newItem = (ItemStack) weaponManager.getClass().getMethod("createWeaponItemForPlayer", String.class, Player.class).invoke(weaponManager, weaponId, player);
                            if (newItem != null) {
                                player.getInventory().setItemInMainHand(newItem);
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
            dev.elysium.core.ElysiumCore.getInstance().getGuiManager().open(player, new WardrobeGui(plugin, weaponId, weaponName));
        });
    }
}
