/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.games.defaultgames.ata;

import java.util.List;
import xyz.rodeldev.miniboardgames.games.defaultgames.ata.ApplesToApplesCard;

public abstract class ApplesToApplesCardSet {
    public abstract List<ApplesToApplesCard> setup(List<ApplesToApplesCard> var1);

    public ApplesToApplesCard build(String string, String ... stringArray) {
        return ApplesToApplesCard.buildCard(string, stringArray);
    }
}

