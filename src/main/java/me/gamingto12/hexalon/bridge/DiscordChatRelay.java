package me.gamingto12.hexalon.bridge;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;

import discord4j.common.util.Snowflake;
import discord4j.core.event.domain.message.MessageCreateEvent;
import discord4j.core.object.entity.Attachment;
import discord4j.core.object.entity.Member;
import discord4j.core.object.entity.Message;
import discord4j.core.object.entity.Role;
import discord4j.core.object.entity.User;
import discord4j.core.spec.EmbedCreateSpec;
import discord4j.core.spec.MessageCreateSpec;
import me.gamingto12.api.HexalonApi;
import me.gamingto12.api.event.DiscordMessagePreProcessEvent;
import me.gamingto12.api.event.DiscordReadyEvent;
import me.gamingto12.api.event.Subscribe;
import me.gamingto12.api.minecraft.helpers.TextUtils;
import me.gamingto12.hexalon.config.HexalonConfig;
import me.gamingto12.hexalon.config.Settings;
import me.gamingto12.hexalon.discord.Embeds;
import me.gamingto12.hexalon.discord.command.ConsoleCommandService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import reactor.core.publisher.Mono;

/**
 * Handles messages sent in Discord: relays chat-channel messages into Minecraft, runs commands
 * typed in the console channel, and answers "what is the ip" questions.
 */
public final class DiscordChatRelay
{
    private static final Pattern MEDIA_URL = Pattern.compile("https?://\\S+", Pattern.CASE_INSENSITIVE);
    private static final Pattern ASK_IP = Pattern.compile(
            "(((give *(me)?)|(wh?at'? *i?s?))( *the)?( *server)? *ip)|(ip\\?)", Pattern.CASE_INSENSITIVE);
    private static final String CONSOLE_CHANNEL = "console";

    private final Plugin plugin;
    private final Logger logger;
    private final HexalonConfig config;
    private final HexalonApi api;
    private final ConsoleCommandService consoleCommands;

    public DiscordChatRelay(Plugin plugin, HexalonConfig config, HexalonApi api, ConsoleCommandService consoleCommands)
    {
        this.plugin = plugin;
        this.logger = plugin.getSLF4JLogger();
        this.config = config;
        this.api = api;
        this.consoleCommands = consoleCommands;
    }

    @Subscribe
    public void onReady(DiscordReadyEvent event)
    {
        event.getClient().on(MessageCreateEvent.class, this::handle).subscribe();
    }

    private Mono<Void> handle(MessageCreateEvent event)
    {
        return Mono.defer(() -> route(event)).onErrorResume(error ->
        {
            logger.warn("Could not process a Discord message", error);
            return Mono.empty();
        });
    }

    private Mono<Void> route(MessageCreateEvent event)
    {
        final Message message = event.getMessage();
        if (message.getWebhookId().isPresent() || message.getAuthor().map(User::isBot).orElse(true))
            return Mono.empty(); // includes our own webhook posts, which prevents echo loops
        final Settings settings = config.settings();
        final String guildId = settings.discord().guildId();
        if (!guildId.isEmpty() && !event.getGuildId().map(Snowflake::asString).orElse("").equals(guildId))
            return Mono.empty();

        final Snowflake channel = message.getChannelId();
        if (api.channels().id(CONSOLE_CHANNEL).filter(channel::equals).isPresent())
            return handleConsoleMessage(message);

        final Optional<String> chatChannel = inboundChannel(settings, channel);
        if (chatChannel.isEmpty())
            return Mono.empty();

        if (isIgnoredChatMessage(event, settings.discord().chatFilters()))
            return Mono.empty();

        return relayToMinecraft(event, chatChannel.get()).then(Mono.defer(() -> respondToIpRequest(message)));
    }

    private boolean isIgnoredChatMessage(MessageCreateEvent event, Settings.ChatFilters filters)
    {
        final Optional<User> author = event.getMessage().getAuthor();
        if (author.isEmpty())
            return true;

        final Set<String> memberRoles = event.getMember()
                .map(Member::getRoleIds)
                .stream()
                .flatMap(Set::stream)
                .map(Snowflake::asString)
                .collect(Collectors.toSet());
        return isIgnored(author.get().getId().asString(), memberRoles, filters);
    }

    static boolean isIgnored(String userId, Set<String> memberRoleIds, Settings.ChatFilters filters)
    {
        return filters.ignoredUserIds().contains(userId)
                || memberRoleIds.stream().anyMatch(filters.ignoredRoleIds()::contains);
    }

    private Optional<String> inboundChannel(Settings settings, Snowflake channelId)
    {
        return findInboundChannel(settings.chat(), channelId, name -> api.channels().id(name));
    }

    static Optional<String> findInboundChannel(Settings.Chat chat, Snowflake channelId,
                                               Function<String, Optional<Snowflake>> channelIdLookup)
    {
        return Stream.concat(Stream.of(chat.channel()), chat.inboundChannels().stream())
                .distinct()
                .filter(name -> channelIdLookup.apply(name).filter(channelId::equals).isPresent())
                .findFirst();
    }

    private Mono<Void> handleConsoleMessage(Message message)
    {
        final String content = message.getContent();
        if (content.isBlank())
            return Mono.empty();

        final ConsoleCommandService.Validation validation = consoleCommands.validate(content);
        if (!validation.isAccepted())
            return reply(message, validation.rejection().toEmbed());

        final String command = validation.command();
        return consoleCommands.dispatch(command).flatMap(result ->
        {
            if (result.hasError())
            {
                logger.error("Failed to dispatch Discord console command '{}'", command, result.error());
                return reply(message, "The server command failed to execute.");
            }
            return result.accepted() ? Mono.<Void>empty() : reply(message, "The server rejected that command.");
        });
    }

    private Mono<Void> relayToMinecraft(MessageCreateEvent event, String channelName)
    {
        final Message message = event.getMessage();
        final List<Attachment> attachments = message.getAttachments();
        if (message.getContent().isBlank() && attachments.isEmpty())
            return Mono.empty();

        final DiscordMessagePreProcessEvent pre = api.events().call(new DiscordMessagePreProcessEvent(message, channelName, message.getContent()));
        if (pre.isCancelled())
            return Mono.empty();
        final String content = pre.getContent();

        final String author = event.getMember().map(Member::getDisplayName)
                .orElseGet(() -> message.getAuthor().map(User::getUsername).orElse("Unknown"));

        Component body = linkifyMedia(content);
        boolean hasContent = !content.isBlank();
        for (final Attachment attachment : attachments)
        {
            if (hasContent)
                body = body.append(Component.space());
            body = body.append(Component.text("[Media]", NamedTextColor.YELLOW)
                    .clickEvent(ClickEvent.openUrl(attachment.getUrl())));
            hasContent = true;
        }

        final Component finalBody = body;
        final Component replyContext = replyContext(message, config.settings().discord().replyContext());
        final Mono<Component> role = event.getMember().map(this::topRole).orElseGet(() -> Mono.just(Component.empty()));
        return role.doOnNext(roleComponent -> broadcast(author, roleComponent, finalBody, replyContext)).then();
    }

    private Component replyContext(Message message, Settings.ReplyContext settings)
    {
        final Optional<Message> referenced = message.getReferencedMessage();
        if (referenced.isEmpty())
            return Component.empty();

        final Message reply = referenced.get();
        final String author = reply.getAuthor()
                .map(User::getUsername)
                .orElseGet(() -> reply.getData().author().username());

        return formatReplyContext(author, reply.getContent(), settings);
    }

    static Component formatReplyContext(String author, String content, Settings.ReplyContext settings)
    {
        if (!settings.enabled() || settings.format().isBlank())
            return Component.empty();
        return TextUtils.mm(settings.format(),
                Placeholder.unparsed("author", author),
                Placeholder.component("message", linkifyMedia(content)));
    }

    private void broadcast(String author, Component role, Component message, Component replyContext)
    {
        Component line = TextUtils.mm(config.settings().discord().minecraftFormat(),
                Placeholder.component("author", Component.text(author)),
                Placeholder.component("role", role),
                Placeholder.component("message", message));
        if (!replyContext.equals(Component.empty()))
            line = replyContext.append(Component.newline()).append(line);
        final Component broadcastLine = line;
        Bukkit.getScheduler().runTask(plugin, () -> Bukkit.broadcast(broadcastLine));
    }

    /** The member's highest role that is not on the ignore list, as a coloured component. */
    private Mono<Component> topRole(Member member)
    {
        final List<String> ignored = config.settings().discord().roleIgnoreList().stream()
                .map(entry -> entry.toLowerCase(Locale.ROOT))
                .toList();

        return member.getRoles()
                .filter(role -> !role.getId().equals(role.getGuildId()))
                .filter(role -> !ignored.contains(role.getName().toLowerCase(Locale.ROOT))
                        && !ignored.contains(role.getId().asString()))
                .collectList()
                .map(roles -> roles.stream()
                        .max(Comparator.comparingInt(Role::getRawPosition))
                        .map(DiscordChatRelay::roleComponent)
                        .orElse(Component.empty()))
                .onErrorReturn(Component.empty());
    }

    private static Component roleComponent(Role role)
    {
        final Component component = Component.text(role.getName());
        int rgb = role.getPrimaryColor().getRGB() & 0xFFFFFF;
        return rgb == 0 ? component : component.color(TextColor.color(rgb));
    }

    /** Replaces links with a clickable {@code [Media]} marker, as the plugin always has. */
    private static Component linkifyMedia(String content)
    {
        final Matcher matcher = MEDIA_URL.matcher(content);
        Component result = Component.empty();
        int copiedUntil = 0;

        while (matcher.find())
        {
            int linkEnd = matcher.end();
            while (linkEnd > matcher.start() && ".,!?;:)".indexOf(content.charAt(linkEnd - 1)) >= 0)
                linkEnd--;
            if (linkEnd == matcher.start())
                continue;

            result = result.append(Component.text(content.substring(copiedUntil, matcher.start())))
                    .append(Component.text("[Media]", NamedTextColor.YELLOW)
                            .clickEvent(ClickEvent.openUrl(content.substring(matcher.start(), linkEnd))));
            copiedUntil = linkEnd;
        }
        return result.append(Component.text(content.substring(copiedUntil)));
    }

    private Mono<Void> respondToIpRequest(Message message)
    {
        final Settings.Server server = config.settings().server();
        if (!server.ipResponder() || server.address().isBlank() || !ASK_IP.matcher(message.getContent()).find())
            return Mono.empty();

        return reply(message, Embeds.of("Server IP", server.address(), 0xA84300));
    }

    private Mono<Void> reply(Message message, String text)
    {
        return message.getChannel()
                .flatMap(channel -> channel.createMessage(MessageCreateSpec.builder().content(text).build()))
                .then();
    }

    private Mono<Void> reply(Message message, EmbedCreateSpec embed)
    {
        return message.getChannel()
                .flatMap(channel -> channel.createMessage(MessageCreateSpec.builder().addEmbed(embed).build()))
                .then();
    }
}
