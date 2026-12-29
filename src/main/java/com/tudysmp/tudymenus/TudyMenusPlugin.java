package com.tudysmp.tudymenus;

import com.tudysmp.tudymenus.service.MessageService;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@SuppressWarnings("UnstableApiUsage")
public final class TudyMenusPlugin extends JavaPlugin implements TabExecutor, Listener {

    private static final List<String> MENU_KEYS = List.of("rules", "help", "discord", "ranks", "website");

    private MessageService messageService;
    private final Map<String, YamlConfiguration> menus = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.messageService = new MessageService(this);
        reloadMenus();

        getServer().getPluginManager().registerEvents(this, this);

        List<String> allCommands = new ArrayList<>(MENU_KEYS);
        allCommands.add("tudymenus");
        for (String cmdName : allCommands) {
            PluginCommand cmd = getCommand(cmdName);
            if (cmd != null) {
                cmd.setExecutor(this);
                cmd.setTabCompleter(this);
            }
        }

                new com.tudysmp.tudymenus.util.UpdateChecker(this).checkAsync();
getComponentLogger().info(Component.text("TudyMenus başarıyla yüklendi!", NamedTextColor.AQUA));
    }

    public void reloadMenus() {
        menus.clear();
        String locale = getConfig().getString("locale", "en").trim().toLowerCase(Locale.ROOT);
        for (String key : MENU_KEYS) {
            ensureMenuLocaleFile("en", key);
            ensureMenuLocaleFile("tr", key);
            Path path = getDataPath().resolve("locale").resolve(locale).resolve(key + ".yml");
            if (!Files.isRegularFile(path)) {
                path = getDataPath().resolve("locale").resolve("en").resolve(key + ".yml");
            }
            menus.put(key, YamlConfiguration.loadConfiguration(path.toFile()));
        }
    }

    private void ensureMenuLocaleFile(String lang, String key) {
        String resource = "locale/" + lang + "/" + key + ".yml";
        Path path = getDataPath().resolve("locale").resolve(lang).resolve(key + ".yml");
        if (!Files.isRegularFile(path)) {
            try {
                if (getResource(resource) != null) {
                    saveResource(resource, false);
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHelpOverride(PlayerCommandPreprocessEvent event) {
        String raw = event.getMessage().trim();
        String cmd = raw.split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        if (cmd.equals("/help") || cmd.equals("/yardim") || cmd.equals("/yardım")) {
            event.setMessage("/tudymenus:help");
        } else if (cmd.equals("/rules") || cmd.equals("/kurallar")) {
            event.setMessage("/tudymenus:rules");
        }
    }

    private void openMenuDialog(Player player, String key) {
        YamlConfiguration yaml = menus.get(key);
        if (yaml == null) {
            return;
        }

        Component title = messageService.parse(yaml.getString("title", "<aqua>" + key + "</aqua>"));
        Component closeLabel = messageService.parse(yaml.getString("close-button", "<gray>Kapat</gray>"));

        Component bodyComponent = Component.empty();
        List<String> lines = yaml.getStringList("lines");
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                bodyComponent = bodyComponent.append(Component.newline());
            }
            bodyComponent = bodyComponent.append(messageService.parse(lines.get(i)));
        }

        ActionButton closeButton = ActionButton.builder(closeLabel)
                .width(180)
                .action(DialogAction.customClick(
                        (view, audience) -> {
                            if (audience instanceof Player p) {
                                p.getScheduler().run(this, t -> p.closeDialog(), null);
                            }
                        },
                        ClickCallback.Options.builder().uses(1).build()
                ))
                .build();

        String url = yaml.getString("url", "");
        String linkLabelRaw = yaml.getString("link-button", "");

        Component finalBody = bodyComponent;
        Dialog dialog;
        if (url != null && !url.isBlank()) {
            Component linkLabel = messageService.parse(
                    (linkLabelRaw != null && !linkLabelRaw.isBlank()) ? linkLabelRaw : "<green>Bağlantıyı Aç</green>"
            );
            ActionButton linkButton = ActionButton.builder(linkLabel)
                    .width(200)
                    .action(DialogAction.staticAction(ClickEvent.openUrl(url.trim())))
                    .build();

            dialog = Dialog.create(builder -> builder.empty()
                    .base(DialogBase.builder(title)
                            .canCloseWithEscape(true)
                            .pause(false)
                            .afterAction(DialogBase.DialogAfterAction.NONE)
                            .body(List.of(DialogBody.plainMessage(finalBody, 320)))
                            .build())
                    .type(DialogType.multiAction(List.of(linkButton), closeButton, 1))
            );
        } else {
            dialog = Dialog.create(builder -> builder.empty()
                    .base(DialogBase.builder(title)
                            .canCloseWithEscape(true)
                            .pause(false)
                            .afterAction(DialogBase.DialogAfterAction.NONE)
                            .body(List.of(DialogBody.plainMessage(finalBody, 320)))
                            .build())
                    .type(DialogType.notice(closeButton))
            );
        }

        player.showDialog(dialog);
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        if ("tudymenus".equals(cmd)) {
            if (!sender.hasPermission("tudymenus.admin")) {
                messageService.send(sender, "no-permission");
                return true;
            }
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                messageService.reload();
                reloadMenus();
                messageService.send(sender, "reloaded");
                return true;
            }
            sender.sendMessage(messageService.parse("<aqua>Kullanım: <white>/tudymenus reload</white></aqua>"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            messageService.send(sender, "only-players");
            return true;
        }

        if (MENU_KEYS.contains(cmd)) {
            openMenuDialog(player, cmd);
            return true;
        }
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if ("tudymenus".equalsIgnoreCase(command.getName()) && args.length == 1 && sender.hasPermission("tudymenus.admin")) {
            return "reload".startsWith(args[0].toLowerCase(Locale.ROOT)) ? List.of("reload") : List.of();
        }
        return List.of();
    }
}
