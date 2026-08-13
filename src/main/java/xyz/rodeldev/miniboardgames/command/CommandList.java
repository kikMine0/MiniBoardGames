/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.command;

import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandList
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        Messenger.sendMessage(this.sender, "(Running Games: " + (MBG.getInstance().games.size() + MBG.getInstance().mapGames.size()) + ") (" + this.pl.getAllGames().size() + ") " + String.join((CharSequence)", ", this.pl.getAllGamesHM().keySet()));
        return true;
    }

    @Override
    public String getPermission() {
        return "list";
    }

    @Override
    public boolean isPlayersOnly() {
        return false;
    }

    @Override
    public String getConfigNode() {
        return "list";
    }
}

