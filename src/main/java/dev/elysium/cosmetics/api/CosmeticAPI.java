package dev.elysium.cosmetics.api;

import dev.elysium.core.api.CoreAPI;
import dev.elysium.core.player.ElysiumPlayer;
import dev.elysium.cosmetics.ElysiumCosmetics;
import dev.elysium.cosmetics.manager.SkinData;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class CosmeticAPI {
    
    private static ElysiumCosmetics plugin;
    
    public static void init(ElysiumCosmetics instance) {
        plugin = instance;
    }

    /** Lấy ModelData của skin đang được trang bị cho vũ khí này. Trả về -1 nếu không có skin. */
    public static int getSkinModel(Player player, String weaponId) {
        if (plugin == null) return -1;
        String activeSkinId = getActiveSkinId(player, weaponId);
        if (activeSkinId == null || activeSkinId.isEmpty() || activeSkinId.equalsIgnoreCase("default")) {
            return -1;
        }

        SkinData skinData = plugin.getCosmeticManager().getSkin(weaponId, activeSkinId);
        if (skinData != null) {
            return skinData.getModelData();
        }
        return -1;
    }

    /** Lấy Material của skin đang được trang bị. Trả về null nếu không có skin. */
    public static String getSkinMaterial(Player player, String weaponId) {
        if (plugin == null) return null;
        String activeSkinId = getActiveSkinId(player, weaponId);
        if (activeSkinId == null || activeSkinId.isEmpty() || activeSkinId.equalsIgnoreCase("default")) {
            return null;
        }

        SkinData skinData = plugin.getCosmeticManager().getSkin(weaponId, activeSkinId);
        if (skinData != null) {
            return skinData.getMaterial();
        }
        return null;
    }

    public static String getSkinParticle(Player player, String weaponId, String skillId) {
        if (plugin == null) return null;
        String activeSkinId = getActiveSkinId(player, weaponId);
        SkinData data = plugin.getCosmeticManager().getSkin(weaponId, activeSkinId);
        return data != null ? data.getParticle(skillId) : null;
    }

    public static String getSkinSound(Player player, String weaponId, String skillId) {
        if (plugin == null) return null;
        String activeSkinId = getActiveSkinId(player, weaponId);
        SkinData data = plugin.getCosmeticManager().getSkin(weaponId, activeSkinId);
        return data != null ? data.getSound(skillId) : null;
    }

    /** Đặt Skin cho vũ khí và lưu vào Data của Core */
    public static void setActiveSkin(Player player, String weaponId, String skinId) {
        ElysiumPlayer ep = CoreAPI.getPlayer(player);
        if (ep == null) return;

        Map<String, String> skinMap = parseSkinData(ep.getSkin());
        if (skinId == null || skinId.equalsIgnoreCase("default")) {
            skinMap.remove(weaponId);
        } else {
            skinMap.put(weaponId, skinId);
        }

        ep.setSkin(serializeSkinData(skinMap));
    }

    /** Lấy Skin ID đang active */
    public static String getActiveSkinId(Player player, String weaponId) {
        ElysiumPlayer ep = CoreAPI.getPlayer(player);
        if (ep == null) return null;
        
        Map<String, String> skinMap = parseSkinData(ep.getSkin());
        return skinMap.getOrDefault(weaponId, "default");
    }

    // "FLORENTINO_SWORD:tinh_he,KATANA:samurai"
    private static Map<String, String> parseSkinData(String data) {
        Map<String, String> map = new HashMap<>();
        if (data == null || data.isEmpty()) return map;

        String[] parts = data.split(",");
        for (String part : parts) {
            String[] kv = part.split(":");
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }

    private static String serializeSkinData(Map<String, String> map) {
        if (map.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (sb.length() > 0) sb.append(",");
            sb.append(entry.getKey()).append(":").append(entry.getValue());
        }
        return sb.toString();
    }
}
