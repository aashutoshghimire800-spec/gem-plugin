package com.freelancer.gemplugin.manager;

import com.freelancer.gemplugin.GemPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class BindingManager {
    private final NamespacedKey ability1Key;
    private final NamespacedKey ability2Key;

    public BindingManager(GemPlugin plugin) {
        this.ability1Key = new NamespacedKey(plugin, "bind_ability1");
        this.ability2Key = new NamespacedKey(plugin, "bind_ability2");
    }

    public void setBind(Player player, int ability, String action) {
        PersistentDataContainer pdc = player.getPersistentDataContainer();
        if (ability == 1) pdc.set(ability1Key, PersistentDataType.STRING, action.toUpperCase());
        else pdc.set(ability2Key, PersistentDataType.STRING, action.toUpperCase());
    }

    public String getBind(Player player, int ability) {
        PersistentDataContainer pdc = player.getPersistentDataContainer();
        String bind = ability == 1 ? pdc.get(ability1Key, PersistentDataType.STRING) : pdc.get(ability2Key, PersistentDataType.STRING);
        
        // Default binds
        if (bind == null) {
            return ability == 1 ? "RIGHT_CLICK" : "SHIFT_RIGHT_CLICK";
        }
        return bind;
    }

    public void triggerBind(Player player, String action) {
        if (action.equalsIgnoreCase(getBind(player, 1))) {
            GemPlugin.getInstance().getAbilityManager().useAbility(player, 1);
        } else if (action.equalsIgnoreCase(getBind(player, 2))) {
            GemPlugin.getInstance().getAbilityManager().useAbility(player, 2);
        }
    }
}
