# Developer API

Hexalon publishes two APIs for plugin developers:

- The [Discord API](discord.md) lets plugins use Hexalon's Discord connection, events, slash commands,
  channels, and webhooks. Hexalon must be installed on the server.
- The [Minecraft helpers](minecraft-helpers.md) provide reusable Paper command and listener base classes.
  They can be used without Hexalon at runtime when shaded and relocated into your plugin.

The public packages are under `me.gamingto12.api`. Classes under `me.gamingto12.hexalon` are internal and
may change without notice.

For a complete starter project, see the [Hexalon addon template](../../examples/hexalon-addon-template/README.md).
