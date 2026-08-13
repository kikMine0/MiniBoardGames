/*
 * Decompiled with CFR 0.152.
 */
package xyz.rodeldev.miniboardgames.command;

import java.util.Map;
import xyz.rodeldev.miniboardgames.MBG;
import xyz.rodeldev.miniboardgames.command.MBGCommand;
import xyz.rodeldev.miniboardgames.configuration.ConfigurationManager;
import xyz.rodeldev.miniboardgames.games.MBGGame;
import xyz.rodeldev.miniboardgames.menus.TimesPlayedTopMenu;
import xyz.rodeldev.miniboardgames.menus.TopMenu;
import xyz.rodeldev.miniboardgames.utils.Helper;
import xyz.rodeldev.miniboardgames.utils.Messenger;

public class CommandTop
extends MBGCommand {
    @Override
    public boolean onCommand(String[] stringArray) {
        if (stringArray.length >= 1) {
            MBGGame mBGGame;
            if (stringArray[0].equalsIgnoreCase(ConfigurationManager.getConfigNode("mbg.database.columns.timesPlayed", String.class).replace(" ", "_"))) {
                new TimesPlayedTopMenu().initialize(this.player);
                return true;
            }
            String string = "Times Played";
            String string2 = "timesPlayed";
            if (stringArray.length >= 2) {
                string = "";
                int n = 0;
                for (String string3 : stringArray) {
                    if (n >= 1) {
                        string = string + " " + string3;
                    }
                    ++n;
                }
                string = string.substring(1).replace("_", " ");
                boolean bl = false;
                for (Map.Entry<String, String> entry : MBG.getInstance().DBString.entrySet()) {
                    if (!ConfigurationManager.getConfigNode("mbg.database.columns." + entry.getKey(), String.class).equals(string)) continue;
                    string2 = entry.getKey();
                    bl = true;
                }
                if (!bl) {
                    string = "Times Played";
                }
            }
            if ((mBGGame = Helper.findGameFromDisplay(stringArray[0])) != null) {
                try {
                    TopMenu topMenu = new TopMenu();
                    topMenu.game = mBGGame;
                    topMenu.currentPage = 0;
                    topMenu.order = string2;
                    topMenu.initialize(this.player);
                }
                catch (Exception exception) {
                    exception.printStackTrace();
                }
            } else {
                Messenger.sendMessage(this.sender, Helper.format(ConfigurationManager.getConfigNode("mbg.invite.invalidgame", String.class), "{game}:" + stringArray[0]));
            }
            return true;
        }
        return false;
    }

    @Override
    public String getPermission() {
        return "top";
    }

    @Override
    public String getConfigNode() {
        return "top";
    }

    @Override
    public boolean isPlayersOnly() {
        return true;
    }
}

