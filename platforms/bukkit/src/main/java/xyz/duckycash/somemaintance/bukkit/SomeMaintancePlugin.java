package xyz.duckycash.somemaintance.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import xyz.duckycash.somemaintance.api.MaintenanceState;
import xyz.duckycash.somemaintance.core.DefaultMaintenanceService;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class SomeMaintancePlugin extends JavaPlugin implements Listener {
    private DefaultMaintenanceService maintenance = new DefaultMaintenanceService();
    private BukkitTask expiryTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadState();
        Bukkit.getPluginManager().registerEvents(this, this);
        expiryTask = Bukkit.getScheduler().runTaskTimer(this, this::checkExpiration, 20L, 20L);
        getLogger().info("SomeMaintance 27.1 enabled.");
    }

    @Override
    public void onDisable() {
        if (expiryTask != null) expiryTask.cancel();
        saveState();
    }

    private void loadState() {
        FileConfiguration config = getConfig();
        for (String value : config.getStringList("whitelist.uuids")) {
            try {
                maintenance.addToWhitelist(UUID.fromString(value));
            } catch (IllegalArgumentException ex) {
                getLogger().warning("Ignoring invalid whitelist UUID: " + value);
            }
        }
        if (config.getBoolean("maintenance.enabled")) {
            Instant end = parseInstant(config.getString("maintenance.scheduled-end", ""));
            maintenance.enable(config.getString("maintenance.reason", ""), end);
        }
    }

    private void saveState() {
        MaintenanceState state = maintenance.state();
        getConfig().set("maintenance.enabled", state.enabled());
        getConfig().set("maintenance.reason", state.reason());
        getConfig().set("maintenance.enabled-at", state.enabledAt() == null ? "" : state.enabledAt().toString());
        getConfig().set("maintenance.scheduled-end", state.scheduledEnd() == null ? "" : state.scheduledEnd().toString());
        saveConfig();
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent event) {
        if (!getConfig().getBoolean("behavior.block-new-joins", true)) return;
        Player player = event.getPlayer();
        if (maintenance.canJoin(player.getUniqueId(), player.hasPermission(permission("bypass", "somemaintance.bypass")))) return;
        event.disallow(PlayerLoginEvent.Result.KICK_OTHER,
                format(getConfig().getString("messages.kick", "&cThe server is under maintenance."), player));
    }

    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        MaintenanceState state = maintenance.state();
        if (!state.enabled() || !getConfig().getBoolean("behavior.override-motd", true)
                || !getConfig().getBoolean("motd.enabled", true)) return;
        String motd = getConfig().getString("motd.text", "&c&lMAINTENANCE &7| &f{reason}");
        event.setMotd(color(motd.replace("{reason}", state.reason())));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(permission("admin", "somemaintance.admin"))) {
            send(sender, "messages.no-permission");
            return true;
        }
        if (args.length == 0) return showHelp(sender);
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "on", "enable" -> enable(sender, args);
            case "off", "disable" -> disable(sender);
            case "status" -> status(sender);
            case "whitelist", "wl" -> whitelist(sender, args);
            case "reload" -> reload(sender);
            case "help" -> showHelp(sender);
            default -> showHelp(sender);
        }
        return true;
    }

    private void enable(CommandSender sender, String[] args) {
        String reason = args.length > 1
                ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                : getConfig().getString("maintenance.reason", "The server is under maintenance.");
        Instant end = null;
        if (args.length > 1) {
            Duration duration = parseDuration(args[1]);
            if (duration != null) {
                end = Instant.now().plus(duration);
                reason = args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : "Scheduled maintenance";
            }
        }
        maintenance.enable(reason, end);
        getConfig().set("maintenance.enabled", true);
        getConfig().set("maintenance.reason", reason);
        getConfig().set("maintenance.scheduled-end", end == null ? "" : end.toString());
        saveState();

        if (getConfig().getBoolean("behavior.kick-existing-on-enable", true)) {
            String kick = format(getConfig().getString("messages.kick", "&cThe server is under maintenance."), null);
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!online.hasPermission(permission("bypass", "somemaintance.bypass"))
                        && !maintenance.isWhitelisted(online.getUniqueId())) {
                    online.kickPlayer(kick);
                }
            }
        }
        sender.sendMessage(color(getConfig().getString("messages.enabled", "&aMaintenance enabled.").replace("{reason}", reason)));
    }

    private void disable(CommandSender sender) {
        maintenance.disable();
        saveState();
        send(sender, "messages.disabled");
    }

    private void status(CommandSender sender) {
        MaintenanceState state = maintenance.state();
        sender.sendMessage(color("&7&m--------------------------------"));
        sender.sendMessage(color("&eMaintenance: " + (state.enabled() ? "&aENABLED" : "&cDISABLED")));
        sender.sendMessage(color("&eReason: &f" + (state.reason().isBlank() ? "None" : state.reason())));
        sender.sendMessage(color("&eEnds: &f" + (state.scheduledEnd() == null ? "Not scheduled" : state.scheduledEnd())));
        sender.sendMessage(color("&eWhitelisted: &f" + getConfig().getStringList("whitelist.uuids").size()));
        sender.sendMessage(color("&7&m--------------------------------"));
    }

    private void whitelist(CommandSender sender, String[] args) {
        if (args.length < 2) {
            send(sender, "messages.whitelist-usage");
            return;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        List<String> values = new ArrayList<>(getConfig().getStringList("whitelist.uuids"));
        if (action.equals("list")) {
            sender.sendMessage(color(getConfig().getString("messages.whitelist-list-header", "&eMaintenance whitelist:").replace("{count}", String.valueOf(values.size()))));
            for (String value : values) {
                try {
                    UUID id = UUID.fromString(value);
                    OfflinePlayer offline = Bukkit.getOfflinePlayer(id);
                    sender.sendMessage(color("&7- &f" + (offline.getName() == null ? id : offline.getName())));
                } catch (IllegalArgumentException ex) {
                    getLogger().warning("Ignoring invalid whitelist UUID: " + value);
                }
            }
            return;
        }
        if (args.length < 3 || !(action.equals("add") || action.equals("remove"))) {
            send(sender, "messages.whitelist-usage");
            return;
        }
        @SuppressWarnings("deprecation")
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);
        UUID id = target.getUniqueId();
        if (action.equals("add")) {
            maintenance.addToWhitelist(id);
            if (!values.contains(id.toString())) values.add(id.toString());
            getConfig().set("whitelist.uuids", values);
            saveConfig();
            sender.sendMessage(color(getConfig().getString("messages.whitelist-added", "&aAdded {player}.").replace("{player}", args[2])));
        } else {
            maintenance.removeFromWhitelist(id);
            values.remove(id.toString());
            getConfig().set("whitelist.uuids", values);
            saveConfig();
            sender.sendMessage(color(getConfig().getString("messages.whitelist-removed", "&aRemoved {player}.").replace("{player}", args[2])));
        }
    }

    private void reload(CommandSender sender) {
        reloadConfig();
        maintenance = new DefaultMaintenanceService();
        loadState();
        send(sender, "messages.reloaded");
    }

    private void checkExpiration() {
        if (!getConfig().getBoolean("behavior.auto-expire", true)) return;
        MaintenanceState state = maintenance.state();
        if (state.enabled() && state.scheduledEnd() != null
                && !state.scheduledEnd().isAfter(Instant.now())) {
            maintenance.disable();
            saveState();
            if (getConfig().getBoolean("behavior.notify-on-expiration", true)) {
                Bukkit.broadcast(color(getConfig().getString("messages.expired", "&aMaintenance has ended.")),
                        permission("notify", "somemaintance.notify"));
            }
            getLogger().info("Scheduled maintenance expired; maintenance mode disabled.");
        }
    }

    private String format(String template, Player player) {
        MaintenanceState state = maintenance.state();
        return color(template.replace("{reason}", state.reason())
                .replace("{player}", player == null ? "" : player.getName())
                .replace("{end}", state.scheduledEnd() == null ? "" : state.scheduledEnd().toString()));
    }

    private String permission(String key, String fallback) {
        String configured = getConfig().getString("permissions." + key, fallback);
        return configured == null || configured.isBlank() ? fallback : configured;
    }

    private void send(CommandSender sender, String path) {
        sender.sendMessage(color(getConfig().getString(path, "")));
    }

    private boolean showHelp(CommandSender sender) {
        sender.sendMessage(color(getConfig().getString("messages.help-header", "&6SomeMaintance - Commands")));
        sender.sendMessage(color(getConfig().getString("messages.help-on", "&e/sm on [duration] [reason]")));
        sender.sendMessage(color(getConfig().getString("messages.help-off", "&e/sm off")));
        sender.sendMessage(color(getConfig().getString("messages.help-status", "&e/sm status")));
        sender.sendMessage(color(getConfig().getString("messages.help-whitelist", "&e/sm whitelist <add|remove|list> [player]")));
        sender.sendMessage(color(getConfig().getString("messages.help-reload", "&e/sm reload")));
        return true;
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }

    private Instant parseInstant(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Instant.parse(value);
        } catch (DateTimeParseException ex) {
            getLogger().warning("Invalid maintenance end timestamp: " + value);
            return null;
        }
    }

    private Duration parseDuration(String input) {
        if (input == null || input.length() < 2) return null;
        try {
            long amount = Long.parseLong(input.substring(0, input.length() - 1));
            if (amount <= 0) return null;
            return switch (Character.toLowerCase(input.charAt(input.length() - 1))) {
                case 's' -> Duration.ofSeconds(amount);
                case 'm' -> Duration.ofMinutes(amount);
                case 'h' -> Duration.ofHours(amount);
                case 'd' -> Duration.ofDays(amount);
                default -> null;
            };
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
