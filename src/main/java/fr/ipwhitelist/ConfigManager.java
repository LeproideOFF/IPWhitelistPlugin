package fr.ipwhitelist;

import org.slf4j.Logger;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ConfigManager {

    private final Path dataDirectory;
    private final Logger logger;
    private final Map<String, PlayerConfig> playerConfigs = new HashMap<>();
    private String kickMessage = "<red>Acces refuse ! Votre IP n'est pas autorisee pour ce compte.</red>";
    private boolean debug = false;

    public ConfigManager(Path dataDirectory, Logger logger) {
        this.dataDirectory = dataDirectory;
        this.logger = logger;
    }

    @SuppressWarnings("unchecked")
    public void loadConfig() {
        playerConfigs.clear();
        try {
            if (!Files.exists(dataDirectory)) {
                Files.createDirectories(dataDirectory);
            }
            Path configPath = dataDirectory.resolve("config.yml");
            if (!Files.exists(configPath)) {
                try (InputStream in = getClass().getResourceAsStream("/config.yml")) {
                    if (in != null) Files.copy(in, configPath);
                }
            }
            Yaml yaml = new Yaml();
            try (Reader reader = new FileReader(configPath.toFile())) {
                Map<String, Object> config = yaml.load(reader);
                if (config == null) return;

                if (config.containsKey("kick-message"))
                    kickMessage = (String) config.get("kick-message");
                if (config.containsKey("debug"))
                    debug = (boolean) config.get("debug");

                if (config.containsKey("players")) {
                    Map<String, Object> players = (Map<String, Object>) config.get("players");
                    for (Map.Entry<String, Object> entry : players.entrySet()) {
                        String playerName = entry.getKey();
                        Map<String, Object> playerData = (Map<String, Object>) entry.getValue();

                        List<String> ips = playerData.containsKey("allowed-ips")
                            ? (List<String>) playerData.get("allowed-ips")
                            : new ArrayList<>();
                        String reason = playerData.containsKey("ban-reason")
                            ? (String) playerData.get("ban-reason") : "IP non autorisee.";
                        String duration = playerData.containsKey("ban-duration")
                            ? (String) playerData.get("ban-duration") : "permanent";

                        playerConfigs.put(playerName.toLowerCase(),
                            new PlayerConfig(playerName, ips, reason, duration));
                    }
                }
            }
            logger.info("[IPWhitelist] Config rechargee. {} joueur(s) protege(s).", playerConfigs.size());
        } catch (IOException e) {
            logger.error("[IPWhitelist] Erreur config.yml : {}", e.getMessage());
        }
    }

    public Optional<PlayerConfig> getPlayerConfig(String playerName) {
        return Optional.ofNullable(playerConfigs.get(playerName.toLowerCase()));
    }

    public Set<String> getProtectedPlayers() { return playerConfigs.keySet(); }
    public String getKickMessage() { return kickMessage; }
    public boolean isDebug() { return debug; }
}
