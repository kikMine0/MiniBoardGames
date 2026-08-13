/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.profiler;

public class PerformanceInfo {
    private long samples = 0L;
    private long sampleTotal = 0L;
    private long maxTime = 0L;

    public void addTiming(long l) {
        ++this.samples;
        this.sampleTotal += l;
        this.maxTime = Math.max(l, this.maxTime);
    }

    public long getMax() {
        return this.maxTime;
    }

    public double getAverage() {
        return (double)this.sampleTotal / (double)this.samples;
    }
}

