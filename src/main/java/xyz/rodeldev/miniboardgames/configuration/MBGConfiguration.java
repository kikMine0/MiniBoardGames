/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.file.FileConfiguration
 */
package xyz.rodeldev.miniboardgames.configuration;

import java.util.HashMap;
import org.bukkit.configuration.file.FileConfiguration;

public class MBGConfiguration {
    private HashMap<String, Object> nodes = new HashMap();

    public MBGConfiguration(FileConfiguration fileConfiguration) {
        this.setNodes(fileConfiguration);
    }

    public void setNodes(FileConfiguration fileConfiguration) {
        this.nodes.clear();
        for (String string : fileConfiguration.getKeys(true)) {
            this.nodes.put(string, fileConfiguration.get(string));
        }
    }

    public void setNode(String string, Object object) {
        this.nodes.put(string, object);
    }

    public <E> E getNode(String string, Class<E> clazz) {
        return this.nodes.containsKey(string) ? (E)clazz.cast(this.nodes.get(string)) : null;
    }
}

