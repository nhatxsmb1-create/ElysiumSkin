package dev.elysium.cosmetics.manager;

import java.util.List;

public class SkinData {
    private final String weaponId;
    private final String skinId;
    private final String displayName;
    private final String material;
    private final int modelData;
    private final String permission;
    private final List<String> lore;
    
    // Effects Overrides (skillId -> Value)
    private final java.util.Map<String, String> particleOverrides = new java.util.HashMap<>();
    private final java.util.Map<String, String> soundOverrides = new java.util.HashMap<>();

    public SkinData(String weaponId, String skinId, String displayName, String material, int modelData, String permission, List<String> lore) {
        this.weaponId = weaponId;
        this.skinId = skinId;
        this.displayName = displayName;
        this.material = material;
        this.modelData = modelData;
        this.permission = permission;
        this.lore = lore;
    }

    public void addParticleOverride(String skill, String particle) { particleOverrides.put(skill, particle); }
    public void addSoundOverride(String skill, String sound) { soundOverrides.put(skill, sound); }

    public String getParticle(String skill) { return particleOverrides.get(skill); }
    public String getSound(String skill) { return soundOverrides.get(skill); }

    public String getWeaponId() { return weaponId; }
    public String getSkinId() { return skinId; }
    public String getDisplayName() { return displayName; }
    public String getMaterial() { return material; }
    public int getModelData() { return modelData; }
    public String getPermission() { return permission; }
    public List<String> getLore() { return lore; }
}
