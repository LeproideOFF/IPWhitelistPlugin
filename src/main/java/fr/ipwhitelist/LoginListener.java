package fr.ipwhitelist;

import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.slf4j.Logger;

import java.net.InetSocketAddress;
import java.util.Optional;

public class LoginListener {

    private final ProxyServer server;
    private final ConfigManager configManager;
    private final Logger logger;
    private final MiniMessage mm = MiniMessage.miniMessage();

    public LoginListener(ProxyServer server, ConfigManager configManager, Logger logger) {
        this.server = server;
        this.configManager = configManager;
        this.logger = logger;
    }

    @Subscribe(order = PostOrder.FIRST)
    public void onPreLogin(PreLoginEvent event) {
        String username = event.getUsername();
        Optional<PlayerConfig> configOpt = configManager.getPlayerConfig(username);
        if (configOpt.isEmpty()) return;

        PlayerConfig playerConfig = configOpt.get();
        InetSocketAddress address = event.getConnection().getRemoteAddress();
        String ip = address.getAddress().getHostAddress();

        if (configManager.isDebug())
            logger.info("[IPWhitelist] {} tente de se connecter depuis : {}", username, ip);

        if (!playerConfig.isIpAllowed(ip)) {
            logger.warn("[IPWhitelist] Connexion refusee pour {} depuis IP non autorisee : {}", username, ip);

            String banCommand = buildBanIpCommand(ip, playerConfig);
            server.getCommandManager().executeImmediatelyAsync(
                server.getConsoleCommandSource(), banCommand);

            // Utilisation de PreLoginComponentResult (Velocity 3.x)
            event.setResult(PreLoginEvent.PreLoginComponentResult.denied(
                mm.deserialize(configManager.getKickMessage())));
        } else {
            if (configManager.isDebug())
                logger.info("[IPWhitelist] IP {} autorisee pour {}.", ip, username);
        }
    }

    private String buildBanIpCommand(String ip, PlayerConfig config) {
        String reason = config.getBanReason();
        String duration = config.getBanDuration();
        if (duration == null || duration.equalsIgnoreCase("permanent") || duration.isEmpty())
            return "litebans:ban-ip " + ip + " " + reason;
        else
            return "litebans:tempban-ip " + ip + " " + duration + " " + reason;
    }
}
