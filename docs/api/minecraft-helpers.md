# Minecraft helpers API

The `me.gamingto12.api.minecraft` package provides Paper command and listener base classes that work in any
plugin, with or without a Discord connection. Hexalon's own `/hexalon` command and event listener use these
helpers.

## Commands

Extend `HexalonCommand` and annotate the class with `@CommandParameters`. `build` describes the Brigadier
argument tree; `executes(...)` adds permission checks and error handling.

```java
@CommandParameters(name = "heal", description = "Heal a player", usage = "/<command> <player>", aliases = {"h"})
public class HealCommand extends HexalonCommand<MyPlugin>
{
    @Override
    public void build(LiteralArgumentBuilder<CommandSourceStack> root)
    {
        root.then(argument("target", ArgumentTypes.player())
                .executes(executes(ctx ->
                {
                    final Player target = player(ctx, "target");
                    target.setHealth(20);
                    msg(sender(ctx), "<green>Healed <name>.",
                            Placeholder.unparsed("name", target.getName()));
                })));
    }
}
```

The default permission is `<plugin name>.command.<command name>` (for example,
`myplugin.command.heal`); set `permission` in the annotation to override it. Override `canUse(sender)` for a
command everyone may use, and guard subcommands with `requires(...)`.

Register commands during `onEnable` with a `CommandLoader`:

```java
// Find HexalonCommand classes in a package.
new CommandLoader(this, "com.example.myplugin.commands").registerOn();

// Or list commands explicitly, for example when they need constructor arguments.
new CommandLoader(this).add(new ReloadCommand(this, config)).registerOn();
```

The type parameter is your plugin's main class, so `plugin` has that type and its methods are available
directly. Use `HexalonCommand<JavaPlugin>` if you do not need a specific plugin type.

Found commands are created with a one-argument constructor taking your plugin (declared as `MyPlugin` or
`Plugin`) if they have one; otherwise, a no-argument constructor is used. A command that fails to load is
logged and skipped. `HexalonCommand` finds its plugin from its own class loader, so
`protected final MyPlugin plugin` is available without constructor code.

## Listeners

```java
public class JoinListener extends HexalonListener<MyPlugin>
{
    @EventHandler
    public void onJoin(PlayerJoinEvent event)
    {
        event.joinMessage(mmDeserialize("<green>Welcome, <name>!",
                Placeholder.unparsed("name", event.getPlayer().getName())));
    }
}

// onEnable
listeners = new ListenerLoader(this, "com.example.myplugin.listeners");
listeners.loadListeners();

// onDisable
listeners.unloadListeners();
```

A `HexalonListener` does nothing until registered, either by a `ListenerLoader` or by calling `register()`
yourself. It provides `plugin` (typed as your plugin), `mmDeserialize(...)`, and `runSync(...)` for running a
task on the server thread.

## Text utilities

`TextUtils` supports MiniMessage parsing with safe placeholders, escaping dynamic text, clickable web links, and
plain-text conversion:

```java
Component message = TextUtils.mm(
        "<green><name> joined. <docs></green>",
        TextUtils.placeholder("name", player.getName()),
        TextUtils.placeholder("docs", TextUtils.link("Read the docs", URI.create("https://example.com/docs"))));

String literal = TextUtils.escapeMiniMessage(userSuppliedText);
```

String placeholders are inserted as literal text, so user input cannot introduce MiniMessage tags. Use a
component placeholder when the inserted value should preserve its own formatting and events. `link(...)` only
accepts absolute HTTP or HTTPS URLs.

## Use helpers without Hexalon installed

The helpers are also published separately as `me.gamingto12:hexalon-minecraft-api`. This artifact has no
Discord dependency and is intended to be shaded and relocated into your plugin, so your plugin works on
servers without Hexalon. If you instead depend on `hexalon-api`, Hexalon must be installed to provide those
classes at runtime.

### Gradle (Kotlin DSL)

With the Shadow plugin:

```kotlin
repositories {
    maven("https://gamingto12.me/maven")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.2.build.+")
    implementation("me.gamingto12:hexalon-minecraft-api:1.4.0")
}

tasks.shadowJar {
    // Relocate to give your plugin a private copy and avoid clashes with other plugins.
    relocate("me.gamingto12.api.minecraft", "com.example.myplugin.libs.hexalon")
}
```

### Maven

```xml
<dependency>
    <groupId>me.gamingto12</groupId>
    <artifactId>hexalon-minecraft-api</artifactId>
    <version>1.4.0</version>
</dependency>

<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <configuration>
        <relocations>
            <relocation>
                <pattern>me.gamingto12.api.minecraft</pattern>
                <shadedPattern>com.example.myplugin.libs.hexalon</shadedPattern>
            </relocation>
        </relocations>
    </configuration>
</plugin>
```

Use `implementation` / the default `compile` scope, never `compileOnly` / `provided`: your plugin needs to
include its relocated copy. Do not declare Hexalon in `paper-plugin.yml` unless you also use its Discord API.
