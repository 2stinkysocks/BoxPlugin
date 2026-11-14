package me.twostinkysocks.boxplugin.manager;

import me.twostinkysocks.boxplugin.BoxPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

public class AetherEventsManager {
    private final NamespacedKey optOutKey = new NamespacedKey(BoxPlugin.instance, "noEvents");

    public boolean isOptOut(Player p){
        return p.getPersistentDataContainer().getOrDefault(optOutKey, PersistentDataType.BOOLEAN, false);
    }

    public void setParticipation(Player p){
        if (isOptOut(p)) {
            return;
        }
        p.getPersistentDataContainer().set(optOutKey, PersistentDataType.BOOLEAN, true);
    }
}
