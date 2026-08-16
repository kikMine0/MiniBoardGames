/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.command;

import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandList
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getMessageNode("command.list.running", String.class),
                "{running}:" + (MBG.getInstance().games.size() + MBG.getInstance().mapGames.size()),
                "{total}:" + this.pl.getAllGames().size(),
                "{games}:" + String.join((CharSequence)", ", this.pl.getAllGamesHM().keySet())));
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

