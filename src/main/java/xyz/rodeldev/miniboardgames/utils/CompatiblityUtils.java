package xyz.rodeldev.miniboardgames.utils;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;

public class CompatiblityUtils {

    public static int getMapId(ItemStack itemStack) {
        if (itemStack != null && itemStack.getType().name().contains("MAP") && itemStack.getItemMeta() instanceof MapMeta mapMeta) {
            if (mapMeta.hasMapView() && mapMeta.getMapView() != null) {
                return mapMeta.getMapView().getId();
            }
        }
        return -1;
    }

    public static void setMapId(ItemStack itemStack, int id) {
        if (itemStack != null && itemStack.getItemMeta() instanceof MapMeta mapMeta) {
            mapMeta.setMapId(id);
            itemStack.setItemMeta(mapMeta);
        }
    }
}
