package fr.ipwhitelist;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import java.nio.file.Path;

@Plugin(
    id = "ipwhitelist",
    name = "IPWhitelist",
    version = "1.0.0",
    description = "Restreint les connexions par IP par joueur et bannit via LiteBans.",
    authors = {"YourName"}
)
public class IPWhitelistPlugin {

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private ConfigManager configManager;

    @Inject
    public IPWhitelistPlugin(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        this.configManager = new ConfigManager(dataDirectory, logger);
        configManager.loadConfig();

        server.getEventManager().register(this, new LoginListener(server, configManager, logger));

        server.getCommandManager().register(
            server.getCommandManager().metaBuilder("ipwl").aliases("ipwhitelist").build(),
            new ReloadCommand(configManager, logger)
        );

        logger.info("[IPWhitelist] Plugin charge ! {} joueur(s) protege(s).",
            configManager.getProtectedPlayers().size());
    }
}
