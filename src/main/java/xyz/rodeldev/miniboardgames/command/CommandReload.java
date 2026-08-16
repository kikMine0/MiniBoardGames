/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.command;

import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.api.PokerDeck;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandReload
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        this.pl.getGameRegister().reloadGames();
        this.pl.getMapGamesRegister().reloadGames();
        Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("command.reload.games", String.class));
        this.pl.getConfigurationManager().loadMBGConfiguration();
        this.pl.getConfigurationManager().loadMessagesConfiguration();
        this.pl.getConfigurationManager().loadGameConfiguration();
        Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("command.reload.config", String.class));
        MBG.getInstance().reloadCommands();
        this.pl.reloadDataBase(this.sender);
        this.pl.getConfigurationManager().loadMBGConfiguration();
        this.pl.getConfigurationManager().loadMessagesConfiguration();
        this.pl.getConfigurationManager().loadGameConfiguration();
        Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("command.reload.database", String.class));
        this.pl.getGameRegister().reloadGames();
        this.pl.getMapGamesRegister().reloadGames();
        this.pl.getGameRegister().fetchGames();
        this.pl.getMapGamesRegister().fetchGames();
        PokerDeck.createCards();
        Messenger.sendMessage(this.sender, ConfigurationManager.getMessageNode("command.reload.reinit", String.class));
        Messenger.sendMessage(this.sender, this.pl.getGameRegister().getLoadedGamesString().replace("loaded", "reloaded"));
        return true;
    }

    @Override
    public String getPermission() {
        return "reload";
    }

    @Override
    public boolean isPlayersOnly() {
        return false;
    }

    @Override
    public String getConfigNode() {
        return "reload";
    }
}

