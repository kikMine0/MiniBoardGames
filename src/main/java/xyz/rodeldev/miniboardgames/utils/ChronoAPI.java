/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.primitives.Ints
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.utils;

import com.google.common.primitives.Ints;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.utils.CronoManager;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;

public class ChronoAPI {
    private long start;
    private long stop = -1L;
    private List<Long> laps = new ArrayList<Long>();

    public void start() {
        this.start = System.currentTimeMillis();
    }

    public void stop() {
        this.stop = System.currentTimeMillis();
    }

    public void lap() {
        this.laps.add(this.getSpendedTime());
        this.start();
    }

    public List<Long> getLaps() {
        return this.laps;
    }

    public long getSpendedTime() {
        if (this.stop == -1L) {
            return System.currentTimeMillis() - this.start;
        }
        return this.stop - this.start;
    }

    public String getReadableTime() {
        CronoManager cronoManager = new CronoManager(this.getSpendedTime());
        String string = String.valueOf(cronoManager.getHours()).length() == 1 ? "0" + String.valueOf(cronoManager.getHours()) : String.valueOf(cronoManager.getHours());
        String string2 = String.valueOf(cronoManager.getMinutes()).length() == 1 ? "0" + String.valueOf(cronoManager.getMinutes()) : String.valueOf(cronoManager.getMinutes());
        String string3 = String.valueOf(cronoManager.getSeconds()).length() == 1 ? "0" + String.valueOf(cronoManager.getSeconds()) : String.valueOf(cronoManager.getSeconds());
        return string + ":" + string2 + ":" + string3;
    }

    public String getReadableTimeMinutes() {
        CronoManager cronoManager = new CronoManager(this.getSpendedTime());
        int n = cronoManager.getMinutes() + cronoManager.getHours() * 60;
        String string = String.valueOf(n).length() == 1 ? "0" + String.valueOf(n) : String.valueOf(n);
        String string2 = String.valueOf(cronoManager.getSeconds()).length() == 1 ? "0" + String.valueOf(cronoManager.getSeconds()) : String.valueOf(cronoManager.getSeconds());
        return string + ":" + string2;
    }

    public ItemStack getItem() {
        return MaterialFallback.CLOCK.createItem(0, Math.min(64, Ints.checkedCast((long)(this.getSpendedTime() / 1000L))), Helper.doubleFormat(ConfigurationManager.getConfigNode("mbg.timeplayed", String.class), "{time}::" + this.getReadableTime()));
    }

    public static String parseTime(long l) {
        CronoManager cronoManager = new CronoManager(l);
        String string = String.valueOf(cronoManager.getHours()).length() == 1 ? "0" + String.valueOf(cronoManager.getHours()) : String.valueOf(cronoManager.getHours());
        String string2 = String.valueOf(cronoManager.getMinutes()).length() == 1 ? "0" + String.valueOf(cronoManager.getMinutes()) : String.valueOf(cronoManager.getMinutes());
        String string3 = String.valueOf(cronoManager.getSeconds()).length() == 1 ? "0" + String.valueOf(cronoManager.getSeconds()) : String.valueOf(cronoManager.getSeconds());
        return string + ":" + string2 + ":" + string3;
    }
}

