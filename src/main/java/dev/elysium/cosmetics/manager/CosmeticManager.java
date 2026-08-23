package dev.elysium.cosmetics.manager;

import dev.elysium.cosmetics.ElysiumCosmetics;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CosmeticManager {
    private final ElysiumCosmetics plugin;
    private final Map<String, List<SkinData>> skinsByWeapon = new HashMap<>();

    public CosmeticManager(ElysiumCosmetics plugin) {
        this.plugin = plugin;
        loadSkins();
    }

    public void loadSkins() {
        skinsByWeapon.clear();
        File f = new File(plugin.getDataFolder(), "skins.yml");
        if (!f.exists()) {
            plugin.saveResource("skins.yml", false);
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(f);

        ConfigurationSection root = config.getConfigurationSection("skins");
        if (root == null) return;

        for (String weaponId : root.getKeys(false)) {
            ConfigurationSection wSection = root.getConfigurationSection(weaponId);
            if (wSection == null) continue;

            List<SkinData> weaponSkins = new ArrayList<>();
            for (String skinId : wSection.getKeys(false)) {
                ConfigurationSection sSection = wSection.getConfigurationSection(skinId);
                if (sSection == null) continue;

                String displayName = sSection.getString("display-name", skinId);
                String material = sSection.getString("material", "DIAMOND_SWORD");
                int modelData = sSection.getInt("model-data", 0);
                String permission = sSection.getString("permission", "");
                List<String> lore = sSection.getStringList("lore");

                SkinData data = new SkinData(weaponId, skinId, displayName, material, modelData, permission, lore);
                
                // Load effect overrides
                ConfigurationSection effects = sSection.getConfigurationSection("effects");
                if (effects != null) {
                    for (String skill : effects.getKeys(false)) {
                        String particle = effects.getString(skill + ".particle");
                        String sound = effects.getString(skill + ".sound");
                        if (particle != null) data.addParticleOverride(skill, particle);
                        if (sound != null) data.addSoundOverride(skill, sound);
                    }
                }

                weaponSkins.add(data);
            }
            skinsByWeapon.put(weaponId, weaponSkins);
        }
        plugin.getLogger().info("Loaded skins for " + skinsByWeapon.size() + " weapon(s).");
    }

    public List<SkinData> getSkins(String weaponId) {
        return skinsByWeapon.getOrDefault(weaponId, new ArrayList<>());
    }

    public SkinData getSkin(String weaponId, String skinId) {
        if (skinId == null || skinId.isEmpty() || skinId.equalsIgnoreCase("default")) return null;
        for (SkinData skin : getSkins(weaponId)) {
            if (skin.getSkinId().equalsIgnoreCase(skinId)) {
                return skin;
            }
        }
        return null;
    }

    public Map<String, List<SkinData>> getAllSkinsMap() {
        return skinsByWeapon;
    }
}
