# Hexalon

Hexalon is a flexible Discord ↔ Minecraft bridge for Paper servers. It connects your server and community
through configurable chat, announcements, and Discord commands, and works as a complete bridge on its own.
Other plugins can optionally extend it through the public API.

## Features

- **Two-way chat:** relay Minecraft chat to Discord and Discord chat to Minecraft, with configurable formats
  and optional player-name/skin webhook messages
- **Server announcements:** configure join, first-join, quit, death, and start/stop messages and their
  destination channel
- **Account linking:** let players verify and link their Minecraft and Discord accounts
- **Discord commands:** provide server information and optional, role-restricted console access
- **Flexible setup:** route messages among named Discord channels and customize formatting to fit your server
- **Extensible when you need it:** add integrations with the public API, or use the Minecraft helpers in
  standalone Paper plugins
- **Safe release updates:** downloaded releases are verified before being staged for restart

## Requirements

- Paper 26.2 or newer
- Java 25

## Install

1. Download `Hexalon.jar` from the [latest release](https://github.com/gamingto12/Hexalon/releases/latest) and
   place it in the server's `plugins/` folder.
2. Start the server once, then stop it to create `plugins/Hexalon/config.yml`.
3. Create and invite a Discord bot, then set its token, server ID, and chat channel ID in the config.
4. Start the server and run `/hexalon status` to check the connection.

See the [installation guide](docs/installation.md) for Discord setup and required permissions.

## Guides

- [Configuration](docs/configuration.md): chat formatting, event announcements, webhooks, and other options
- [Commands and permissions](docs/commands.md)
- [Developer API](docs/api/README.md): optional Discord integration and Minecraft helpers
- [Example addon template](examples/hexalon-addon-template/README.md): a starter for building a separate plugin
- [Releasing](docs/releasing.md): signing setup and release process

Every configuration option is also documented in [`config.yml`](src/main/resources/config.yml).

## Build and contribute

Build with JDK 25 using `./gradlew clean build` (Windows: `gradlew.bat clean build`). The plugin jar is
`build/libs/Hexalon.jar`.

Contributions are welcome; see [CONTRIBUTING.md](CONTRIBUTING.md). Report bugs and request features in the
[GitHub issue tracker](https://github.com/gamingto12/Hexalon/issues); include relevant server and plugin logs
when reporting a bug.
