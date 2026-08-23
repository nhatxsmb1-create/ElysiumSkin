package dev.elysium.cosmetics.listener;

import dev.elysium.cosmetics.ElysiumCosmetics;
import dev.elysium.cosmetics.manager.SkinData;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;

public class CosmeticListener implements Listener {

    private final ElysiumCosmetics plugin;
    private final NamespacedKey weaponKey;
    private final NamespacedKey skinKey;

    public CosmeticListener(ElysiumCosmetics plugin) {
        this.plugin = plugin;
        this.weaponKey = new NamespacedKey(plugin, "cosmetic_weapon");
        this.skinKey = new NamespacedKey(plugin, "cosmetic_skin");
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (e.getItem() == null || e.getItem().getType() == Material.AIR) return;

        ItemStack item = e.getItem();
        if (!item.hasItemMeta()) return;

        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        if (pdc.has(weaponKey, PersistentDataType.STRING) && pdc.has(skinKey, PersistentDataType.STRING)) {
            e.setCancelled(true);
            
            String weaponId = pdc.get(weaponKey, PersistentDataType.STRING);
            String skinId = pdc.get(skinKey, PersistentDataType.STRING);
            Player player = e.getPlayer();

            SkinData skin = plugin.getCosmeticManager().getSkin(weaponId, skinId);
            if (skin == null) {
                player.sendMessage("§cSkin này không còn tồn tại trong hệ thống!");
                return;
            }

            if (skin.getPermission() != null && !skin.getPermission().isEmpty()) {
                if (player.hasPermission(skin.getPermission())) {
                    player.sendMessage("§cBạn đã sở hữu Skin này rồi!");
                    return;
                }
                
                // Unlock via LuckPerms (or default Bukkit permission command if preferred, but lp is standard)
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + player.getName() + " permission set " + skin.getPermission() + " true");
            }

            // Consume item
            item.setAmount(item.getAmount() - 1);
            player.sendMessage("§aBạn đã mở khóa thành công Skin: " + skin.getDisplayName());
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.5f);
        }
    }
}
