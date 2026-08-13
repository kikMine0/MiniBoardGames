/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.primitives.Ints
 *  org.bukkit.inventory.ItemStack
 */
package xyz.rodeldev.miniboardgames.utils;

import com.google.common.primitives.Ints;
import org.bukkit.inventory.ItemStack;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.utils.MaterialFallback;

public class TimerAPI {
    private long start;
    private long end;

    public TimerAPI(long l) {
        this.end = l;
    }

    public void start() {
        this.start = System.currentTimeMillis();
    }

    public long getRemaing() {
        return this.start + this.end - System.currentTimeMillis();
    }

    public boolean isFinished() {
        return this.getRemaing() <= 0L;
    }

    public void reset() {
        this.start = 0L;
        this.end = 0L;
    }

    public ItemStack getItemTimer() {
        return MaterialFallback.CLOCK.createItem(0, Ints.checkedCast((long)(this.getRemaing() / 1000L)), ConfigurationManager.getConfigNode("mbg.timer", String.class).replace("{seconds}", String.valueOf(this.getRemaing() / 1000L)));
    }
}

