package xyz.rodeldev.miniboardgames.messages;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class Titles110 extends AbstractTitle {
    private String title = "";
    private ChatColor titleColor = ChatColor.WHITE;
    private String subtitle = "";
    private ChatColor subtitleColor = ChatColor.WHITE;
    private int fadeInTime = -1;
    private int stayTime = -1;
    private int fadeOutTime = -1;
    private boolean ticks = false;

    public Titles110() {
    }

    public Titles110(String title) {
        this.title = title;
    }

    public Titles110(String title, String subtitle) {
        this.title = title;
        this.subtitle = subtitle;
    }

    public Titles110(Titles110 other) {
        this.title = other.getTitle();
        this.subtitle = other.getSubtitle();
        this.titleColor = other.getTitleColor();
        this.subtitleColor = other.getSubtitleColor();
        this.fadeInTime = other.getFadeInTime();
        this.fadeOutTime = other.getFadeOutTime();
        this.stayTime = other.getStayTime();
        this.ticks = other.isTicks();
    }

    public Titles110(String title, String subtitle, int fadeInTime, int stayTime, int fadeOutTime) {
        this.title = title;
        this.subtitle = subtitle;
        this.fadeInTime = fadeInTime;
        this.stayTime = stayTime;
        this.fadeOutTime = fadeOutTime;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitle() {
        return this.title;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getSubtitle() {
        return this.subtitle;
    }

    public void setTitleColor(ChatColor color) {
        this.titleColor = color;
    }

    public void setSubtitleColor(ChatColor color) {
        this.subtitleColor = color;
    }

    public void setFadeInTime(int fadeInTime) {
        this.fadeInTime = fadeInTime;
    }

    public void setFadeOutTime(int fadeOutTime) {
        this.fadeOutTime = fadeOutTime;
    }

    public void setStayTime(int stayTime) {
        this.stayTime = stayTime;
    }

    public void setTimingsToTicks() {
        this.ticks = true;
    }

    public void setTimingsToSeconds() {
        this.ticks = false;
    }

    private int toTicks(int value) {
        if (value == -1) {
            return -1;
        }
        return this.ticks ? value : value * 20;
    }

    @Override
    public void send(Player player) {
        resetTitle(player);
        String coloredTitle = this.titleColor + ChatColor.translateAlternateColorCodes('&', this.title);
        String coloredSubtitle = this.subtitle.isEmpty() ? null
                : this.subtitleColor + ChatColor.translateAlternateColorCodes('&', this.subtitle);
        player.sendTitle(coloredTitle, coloredSubtitle, toTicks(this.fadeInTime), toTicks(this.stayTime), toTicks(this.fadeOutTime));
    }

    public void updateTimes(Player player) {
        if (this.fadeInTime != -1 && this.fadeOutTime != -1 && this.stayTime != -1) {
            send(player);
        }
    }

    public void updateTitle(Player player) {
        String coloredTitle = this.titleColor + ChatColor.translateAlternateColorCodes('&', this.title);
        player.sendTitle(coloredTitle, null, toTicks(this.fadeInTime), toTicks(this.stayTime), toTicks(this.fadeOutTime));
    }

    public void updateSubtitle(Player player) {
        String coloredSubtitle = this.subtitleColor + ChatColor.translateAlternateColorCodes('&', this.subtitle);
        player.sendTitle(null, coloredSubtitle, toTicks(this.fadeInTime), toTicks(this.stayTime), toTicks(this.fadeOutTime));
    }

    public void broadcast() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.send(player);
        }
    }

    public void clearTitle(Player player) {
        player.sendTitle("", "", 0, 0, 0);
    }

    public void resetTitle(Player player) {
        player.resetTitle();
    }

    public ChatColor getTitleColor() {
        return this.titleColor;
    }

    public ChatColor getSubtitleColor() {
        return this.subtitleColor;
    }

    public int getFadeInTime() {
        return this.fadeInTime;
    }

    public int getFadeOutTime() {
        return this.fadeOutTime;
    }

    public int getStayTime() {
        return this.stayTime;
    }

    public boolean isTicks() {
        return this.ticks;
    }
}
