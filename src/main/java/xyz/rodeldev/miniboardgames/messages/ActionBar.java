package xyz.rodeldev.miniboardgames.messages;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class ActionBar {
    private String message;

    public ActionBar() {
    }

    public ActionBar(String message) {
        this.message = message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return this.message;
    }

    public void send(Player player) {
        if (this.message != null) {
            String colored = ChatColor.translateAlternateColorCodes('&', this.message);
            player.sendActionBar(colored);
        }
    }
}
