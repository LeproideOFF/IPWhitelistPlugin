package fr.ipwhitelist;

import java.util.List;

public class PlayerConfig {

    private final String playerName;
    private final List<String> allowedIps;
    private final String banReason;
    private final String banDuration;

    public PlayerConfig(String playerName, List<String> allowedIps, String banReason, String banDuration) {
        this.playerName = playerName;
        this.allowedIps = allowedIps;
        this.banReason = banReason;
        this.banDuration = banDuration;
    }

    public boolean isIpAllowed(String ip) {
        for (String allowed : allowedIps) {
            if (allowed.trim().equalsIgnoreCase(ip.trim())) {
                return true;
            }
        }
        return false;
    }

    public String getPlayerName() { return playerName; }
    public List<String> getAllowedIps() { return allowedIps; }
    public String getBanReason() { return banReason; }
    public String getBanDuration() { return banDuration; }
}
