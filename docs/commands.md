# Commands and permissions

## Minecraft commands

| Command | Who can use it | Description |
| --- | --- | --- |
| `/hexalon help` | Everyone | Lists Hexalon commands. |
| `/hexalon invite` | Everyone | Shows the configured Discord invite (`discord.invite`). |
| `/hexalon status` | `hexalon.admin` | Shows the Discord connection state. |
| `/hexalon reload` | `hexalon.admin` | Reloads `config.yml`. |
| `/hexalon broadcast <message>` | `hexalon.admin` | Sends a message to the Discord chat channel. |
| `/link` | Everyone | Starts linking your Minecraft account to Discord. |
| `/unlink` | Everyone | Removes your own Minecraft/Discord account link. |
| `/unlink <player>` | `hexalon.admin` | Removes another player's account link. |

`hexalon.admin` defaults to server operators.

## Discord slash commands

Hexalon provides `/list`, `/tps`, `/uptime`, and `/console`. When account linking is enabled, it also provides
`/link` to complete a link code and `/unlink` to remove your own link. These commands appear in the Discord
server where the bot was invited. `/console` is restricted to the role IDs in `discord.adminRoleIds`; running
commands from Discord must also be enabled in `discord.console.enabled`.

See [configuration](configuration.md) for console restrictions and other settings.
