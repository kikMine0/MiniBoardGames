/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.utils;

import java.util.HashMap;
import xyz.rodeldev.miniboardgames.utils.TimeParser;

public class CronoManager {
    private long timelapse;
    private long time;
    private long remaining;
    private long future;
    private long last;
    public final long seconds;
    public long remainingSeconds;

    public CronoManager(long l) {
        this.timelapse = l;
        this.seconds = (int)(l / 1000L);
        this.time = System.currentTimeMillis();
        this.future = this.time + this.timelapse;
        this.refreshRemaining();
        this.last = this.remaining;
    }

    public CronoManager(String string) {
        this.timelapse = this.timelapseStringToLong(string);
        this.seconds = (int)(this.timelapse / 1000L);
        this.time = System.currentTimeMillis();
        this.future = this.time + this.timelapse;
        this.refreshRemaining();
        this.last = this.remaining;
    }

    public HashMap<CronoDataType, Long> getTime() {
        this.refreshRemaining();
        this.last = this.remaining;
        long l = (long)Math.floor(this.remaining / 86400L);
        long l2 = (long)Math.floor(this.remaining % 86400L / 3600L);
        long l3 = (long)Math.floor(this.remaining % 86400L % 3600L / 60L);
        long l4 = (long)Math.floor(this.remaining % 86400L % 3600L % 60L);
        HashMap<CronoDataType, Long> hashMap = new HashMap<CronoDataType, Long>();
        hashMap.put(CronoDataType.DAYS, l);
        hashMap.put(CronoDataType.HOURS, l2);
        hashMap.put(CronoDataType.MINUTES, l3);
        hashMap.put(CronoDataType.SECONDS, l4);
        return hashMap;
    }

    public int getDays() {
        this.refreshRemaining();
        this.last = this.remaining;
        long l = (long)Math.floor(this.remaining / 86400L);
        return (int)l;
    }

    public int getHours() {
        this.refreshRemaining();
        this.last = this.remaining;
        long l = (long)Math.floor(this.remaining % 86400L / 3600L);
        return (int)l;
    }

    public int getMinutes() {
        this.refreshRemaining();
        this.last = this.remaining;
        long l = (long)Math.floor(this.remaining % 86400L % 3600L / 60L);
        return (int)l;
    }

    public int getSeconds() {
        this.refreshRemaining();
        this.last = this.remaining;
        long l = (long)Math.floor(this.remaining % 86400L % 3600L % 60L);
        return (int)l;
    }

    public boolean hasNext() {
        this.refreshRemaining();
        return this.remaining < this.last;
    }

    public boolean hasEnded() {
        return System.currentTimeMillis() > this.future;
    }

    private void refreshRemaining() {
        this.remainingSeconds = this.remaining = (this.future - System.currentTimeMillis()) / 1000L;
    }

    private long timelapseStringToLong(String string) {
        long l = 0L;
        l = TimeParser.parseString(string);
        return l;
    }

    public static enum CronoDataType {
        DAYS,
        HOURS,
        MINUTES,
        SECONDS;

    }
}

