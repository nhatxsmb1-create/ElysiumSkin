package dev.elysium.cosmetics;

import dev.elysium.cosmetics.api.CosmeticAPI;
import dev.elysium.cosmetics.gui.WardrobeGui;
import dev.elysium.cosmetics.manager.CosmeticManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class ElysiumCosmetics extends JavaPlugin implements CommandExecutor {

    private CosmeticManager cosmeticManager;

    @Override
    public void onEnable() {
        if (getServer().getPluginManager().getPlugin("ElysiumCore") == null) {
            getLogger().severe("ElysiumCore not found! Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        cosmeticManager = new CosmeticManager(this);
        CosmeticAPI.init(this);

        getServer().getPluginManager().registerEvents(new dev.elysium.cosmetics.listener.CosmeticListener(this), this);
        getCommand("cosmetics").setExecutor(this);

        getLogger().info("ElysiumCosmetics Enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ElysiumCosmetics Disabled!");
    }

    public CosmeticManager getCosmeticManager() {
        return cosmeticManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) return true;
            
            org.bukkit.inventory.ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand.getType().isAir() || !hand.hasItemMeta()) {
                player.sendMessage("§cBạn phải cầm vũ khí trên tay để mở tủ đồ!");
                return true;
            }
            
            org.bukkit.persistence.PersistentDataContainer pdc = hand.getItemMeta().getPersistentDataContainer();
            
            // Check Weapon ID
            org.bukkit.NamespacedKey wKey = org.bukkit.NamespacedKey.fromString("elysiumweapon:elysium_weapon_id");
            String weaponId = null;
            if (wKey != null && pdc.has(wKey, org.bukkit.persistence.PersistentDataType.STRING)) {
                weaponId = pdc.get(wKey, org.bukkit.persistence.PersistentDataType.STRING);
            }
            
            if (weaponId == null) {
                player.sendMessage("§cVật phẩm trên tay không hỗ trợ Tủ Đồ Skin!");
                return true;
            }
            
            WardrobeGui gui = new WardrobeGui(this, weaponId, weaponId);
            dev.elysium.core.ElysiumCore.getInstance().getGuiManager().open(player, gui);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (sender instanceof Player && !sender.hasPermission("elysium.admin")) {
                sender.sendMessage("§cBạn không có quyền!");
                return true;
            }
            try {
                this.saveResource("skins.yml", true);
                sender.sendMessage("§e[Hệ Thống] Đã đồng bộ & cập nhật toàn bộ file YML từ lõi Source!");
            } catch (Exception ex) {}
            cosmeticManager = new dev.elysium.cosmetics.manager.CosmeticManager(this);
            sender.sendMessage("§a[Hệ Thống] Tải lại toàn bộ dữ liệu Plugin thành công!");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("admin")) {
            if (!(sender instanceof Player player)) return true;
            if (!player.hasPermission("elysium.admin")) {
                player.sendMessage("§cBạn không có quyền sử dụng lệnh này!");
                return true;
            }
            
            dev.elysium.cosmetics.gui.AdminSkinGui gui = new dev.elysium.cosmetics.gui.AdminSkinGui(this);
            dev.elysium.core.ElysiumCore.getInstance().getGuiManager().open(player, gui);
            return true;
        }

        if (args.length >= 2 && args[0].equalsIgnoreCase("open")) {
            if (sender instanceof Player && !sender.hasPermission("elysium.admin")) return true;
            
            Player target = getServer().getPlayer(args[1]);
            String weaponId = args[2];
            String weaponName = args.length > 3 ? args[3] : weaponId;
            
            if (target != null) {
                WardrobeGui gui = new WardrobeGui(this, weaponId, weaponName);
                dev.elysium.core.ElysiumCore.getInstance().getGuiManager().open(target, gui);
            }
            return true;
        }

        if (args.length >= 4 && args[0].equalsIgnoreCase("give")) {
            if (sender instanceof Player && !sender.hasPermission("elysium.admin")) return true;
            
            Player target = getServer().getPlayer(args[1]);
            String weaponId = args[2];
            String skinId = args[3];
            
            dev.elysium.cosmetics.manager.SkinData skin = cosmeticManager.getSkin(weaponId, skinId);
            if (skin == null) {
                sender.sendMessage("§cSkin không tồn tại!");
                return true;
            }
            
            if (target != null) {
                org.bukkit.inventory.ItemStack item = new dev.elysium.core.gui.ItemBuilder(org.bukkit.Material.NAME_TAG)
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
                
                org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
                org.bukkit.persistence.PersistentDataContainer pdc = meta.getPersistentDataContainer();
                pdc.set(new org.bukkit.NamespacedKey(this, "cosmetic_weapon"), org.bukkit.persistence.PersistentDataType.STRING, weaponId);
                pdc.set(new org.bukkit.NamespacedKey(this, "cosmetic_skin"), org.bukkit.persistence.PersistentDataType.STRING, skinId);
                item.setItemMeta(meta);
                
                target.getInventory().addItem(item);
                sender.sendMessage("§aĐã gửi Thẻ Skin cho " + target.getName());
            }
            return true;
        }

        if (sender instanceof Player player) {
            player.sendMessage("§cLệnh không hợp lệ hoặc bạn không có quyền.");
        }
        return true;
    }
}
