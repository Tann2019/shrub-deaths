package shrub.deaths;

import java.util.Locale;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Posts player death messages to Discord, worded exactly as the game says them. */
public final class ShrubDeaths extends JavaPlugin implements Listener {

    private Discord discord;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        discord = new Discord(this);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("Posting death messages to " + discord.where() + ".");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Component message = event.deathMessage();
        if (message == null || !getConfig().getBoolean("enabled", true)) {
            return;                                   // no death message to repeat, or turned off here
        }
        String line = Discord.escape(format(event.getPlayer(), plain(message)));
        getServer().getScheduler().runTaskAsynchronously(this, () -> discord.send(line));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "";
        if (sub.equals("reload")) {
            reloadConfig();
            sender.sendMessage("ShrubDeaths reloaded. Posting to " + discord.where() + ".");
            return true;
        }
        Player who = sender instanceof Player p ? p : null;
        String sample = plain(Component.translatable("death.attack.mob",
                Component.text(who != null ? who.getName() : "Steve"), Component.text("Zombie")));
        String line = who != null ? format(who, sample) : getConfig().getString("format", "💀 %message%")
                .replace("%message%", sample).replace("%player%", "Steve").replace("%world%", "the Overworld");
        if (sub.equals("preview")) {
            sender.sendMessage("Posting to " + discord.where() + ". It would say: " + line);
            return true;
        }
        if (sub.equals("test")) {
            String testLine = "🧪 " + Discord.escape("Death messages are hooked up. Example: " + line);
            getServer().getScheduler().runTaskAsynchronously(this, () -> sender.sendMessage(discord.send(testLine)));
            return true;
        }
        return false;
    }

    /** The death message in English, the way the console shows it. */
    private static String plain(Component message) {
        return PlainTextComponentSerializer.plainText().serialize(GlobalTranslator.render(message, Locale.US));
    }

    private String format(Player player, String message) {
        String world = switch (player.getWorld().getEnvironment()) {
            case NETHER -> "the Nether";
            case THE_END -> "the End";
            default -> "the Overworld";
        };
        return getConfig().getString("format", "💀 %message%")
                .replace("%message%", message).replace("%player%", player.getName()).replace("%world%", world);
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return java.util.List.of();
        return java.util.stream.Stream.of("preview", "test", "reload").filter(o -> o.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
    }
}
