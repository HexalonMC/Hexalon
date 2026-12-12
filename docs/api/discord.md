# Discord API

The Discord API is published as `me.gamingto12:hexalon-api` to
[`https://gamingto12.me/maven`](https://gamingto12.me/maven). Use `compileOnly` / `provided`: Hexalon is
already on the server, so do not shade the API into your plugin. The artifact brings Discord4J along as a
transitive dependency. Replace `1.3.0` below with the [latest release](https://github.com/gamingto12/Hexalon/releases/latest).
Only tagged releases are published. Source jars are published alongside the artifact.

## Add the dependency

### Gradle (Kotlin DSL)

```kotlin
repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://gamingto12.me/maven")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.2.build.+")
    compileOnly("me.gamingto12:hexalon-api:1.3.0")
}
```

### Gradle (Groovy DSL)

```groovy
repositories {
    mavenCentral()
    maven { url = 'https://repo.papermc.io/repository/maven-public/' }
    maven { url = 'https://gamingto12.me/maven' }
}

dependencies {
    compileOnly 'io.papermc.paper:paper-api:26.2.build.+'
    compileOnly 'me.gamingto12:hexalon-api:1.3.0'
}
```

### Maven

```xml
<repositories>
    <repository>
        <id>papermc</id>
        <url>https://repo.papermc.io/repository/maven-public/</url>
    </repository>
    <repository>
        <id>gamingto12</id>
        <url>https://gamingto12.me/maven</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>io.papermc.paper</groupId>
        <artifactId>paper-api</artifactId>
        <version>26.2.build.(number)</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>me.gamingto12</groupId>
        <artifactId>hexalon-api</artifactId>
        <version>1.3.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

## Declare the plugin dependency

To make sure Hexalon loads before your plugin, declare it in your plugin descriptor.

For `paper-plugin.yml`:

```yaml
dependencies:
  server:
    Hexalon:
      load: BEFORE
      required: true
      join-classpath: true
```

Set `required: false` for an optional integration. For `plugin.yml`, use:

```yaml
depend: [Hexalon]        # required
# or
softdepend: [Hexalon]    # optional
```

### Optional integration

If Hexalon is optional, keep references to `me.gamingto12.api` and Discord4J in a class that is only touched
after checking that Hexalon is enabled. Otherwise, a server without Hexalon can throw `NoClassDefFoundError`
while loading your plugin.

```java
if (getServer().getPluginManager().isPluginEnabled("Hexalon"))
{
    new MyDiscordIntegration(this).enable(); // the only class that imports me.gamingto12.api
}
```

## Get the API

```java
HexalonApi api = HexalonApi.get(); // throws IllegalStateException if Hexalon is not enabled
HexalonApi.isAvailable();          // safe availability check
```

| Method | Description |
| --- | --- |
| `api.events()` | Subscribe to Hexalon events. |
| `api.commands()` | Register Discord slash commands. |
| `api.channels()` | Send to named channels such as `chat`, `console`, or custom configured channels. |
| `api.webhooks()` | Post under a custom name and avatar. |
| `api.client()` | Get an optional Discord4J `GatewayDiscordClient`; empty while the bot is offline. |
| `api.isConnected()`, `api.version()` | Read the connection state and Hexalon version. |

## Events

```java
HexalonApi api = HexalonApi.get();

api.events().subscribe(this, new Object()
{
    @Subscribe(priority = ListenerPriority.HIGH, ignoreCancelled = true)
    public void onChat(GameChatMessagePreProcessEvent event)
    {
        if (event.getMessage().startsWith("!")) event.setCancelled(true);
    }

    @Subscribe
    public void onReady(DiscordReadyEvent event)
    {
        GatewayDiscordClient client = event.getClient();
        // Attach your own Discord4J handlers.
    }
});
```

| Event | Fired | Cancellable |
| --- | --- | --- |
| `DiscordReadyEvent` / `DiscordShutdownEvent` | Bot logged in / about to log out. | No |
| `GameChatMessagePreProcessEvent` | In-game chat, before it is sent to Discord. | Yes |
| `GameEventMessagePreProcessEvent` | Join, first join, quit, death, or server start/stop announcement, before sending. | Yes |
| `DiscordMessagePreProcessEvent` | Discord chat message, before it is shown in Minecraft. | Yes |

Pre-process events let you change the message (`setMessage`) or channel (`setChannel`) as well as cancel
delivery. Events run synchronously on the thread that fires them (which may be Paper's async chat thread or a
Discord4J thread). Schedule onto the server thread before touching the Bukkit API. A `@Subscribe` method must
be `public` and take exactly one event parameter. Listeners are removed automatically when your plugin is
disabled.

`DiscordReadyEvent` fires on every new connection, including a reload that changes the token. If Hexalon is
already connected when your plugin enables, you will not receive it, so check the current client as well as
listening for future connection events:

```java
api.client().ifPresent(this::attach); // already connected
// Also handle DiscordReadyEvent for later connections.
```

## Slash commands

```java
api.commands().register(this, new SlashCommand() {
    public String name() { return "hello"; }
    public String description() { return "Say hello"; }
    public Mono<Void> execute(ChatInputInteractionEvent event)
    {
        return event.reply("Hello!");
    }
});
```

Commands are pushed to Discord shortly after registration and removed when your plugin is disabled. Override
`options()` to add arguments and `adminOnly()` to restrict a command to configured admin roles. By default,
`execute` runs on the Minecraft server thread so the Bukkit API is safe to use; override
`runsOnServerThread()` to return `false` for commands that only talk to Discord. Command names must be
unique; registering a name that is already taken throws `IllegalArgumentException`.

## Channels and webhooks

```java
// Plain bot messages (mentions are suppressed, long text is truncated to 2000 characters).
api.channels().send("chat", "Hello from my plugin!").subscribe();

// Webhooks: a custom name and avatar.
api.webhooks().sendAsPlayer("chat", player, "Hi from the lobby");
api.webhooks().send("chat", new WebhookMessage("Announcer", null, "Restart in 5 minutes"));
```

Discord4J methods return `Mono`s, which do nothing until subscribed. Webhook methods return
`CompletableFuture`s that fail if delivery fails. Check `api.webhooks().isEnabled()` and fall back to
`channels().send(...)` if you need a fallback delivery path.
