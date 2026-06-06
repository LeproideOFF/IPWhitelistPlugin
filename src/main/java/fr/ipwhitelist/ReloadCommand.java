package fr.ipwhitelist;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.slf4j.Logger;

public class ReloadCommand implements SimpleCommand {

    private final ConfigManager configManager;
    private final Logger logger;

    public ReloadCommand(ConfigManager configManager, Logger logger) {
        this.configManager = configManager;
        this.logger = logger;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] args = invocation.arguments();

        if (args.length == 0 || !args[0].equalsIgnoreCase("reload")) {
            source.sendMessage(Component.text("[IPWhitelist] Usage : /ipwl reload", NamedTextColor.YELLOW));
            return;
        }
        if (!source.hasPermission("ipwhitelist.reload")) {
            source.sendMessage(Component.text("[IPWhitelist] Permission refusee.", NamedTextColor.RED));
            return;
        }
        configManager.loadConfig();
        source.sendMessage(Component.text(
            "[IPWhitelist] Config rechargee ! " + configManager.getProtectedPlayers().size() + " joueur(s) protege(s).",
            NamedTextColor.GREEN));
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return invocation.source().hasPermission("ipwhitelist.reload");
    }
}
