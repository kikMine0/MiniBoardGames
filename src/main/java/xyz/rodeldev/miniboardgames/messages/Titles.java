package xyz.rodeldev.miniboardgames.messages;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class Titles {
    private String title;
    private String subtitle;
    private int fadeIn = 10;
    private int stay = 70;
    private int fadeOut = 20;

    public Titles() {
        this("");
    }

    public Titles(String title) {
        this(title, "");
    }

    public Titles(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public void send(Player player) {
        String coloredTitle = ChatColor.translateAlternateColorCodes('&', this.title);
        String coloredSubtitle = ChatColor.translateAlternateColorCodes('&', this.subtitle);
        player.sendTitle(coloredTitle, coloredSubtitle, this.fadeIn, this.stay, this.fadeOut);
    }
}
