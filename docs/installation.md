# Installation

## Requirements

- Paper 26.2 or newer
- Java 25

## Create and invite a Discord bot

1. Create an application in the [Discord Developer Portal](https://discord.com/developers/applications).
2. Under **Bot**, copy the token and enable the **Message Content Intent**.
3. Under **OAuth2 → URL Generator**, select the `bot` and `applications.commands` scopes and invite the bot
   to your Discord server.
4. Give the bot **View Channel**, **Send Messages**, and **Embed Links** in the channels Hexalon uses. For
   automatic webhook chat, also give it **Manage Webhooks** in the chat channel. Alternatively, configure an
   existing webhook URL; see [configuration](configuration.md#webhook-chat).

## Install and configure Hexalon

1. Download `Hexalon.jar` from the [latest release](https://github.com/gamingto12/Hexalon/releases/latest)
   and put it in your server's `plugins/` folder.
2. Start the server once so `plugins/Hexalon/config.yml` is created, then stop it.
3. Enable Discord's **Developer Mode** (User Settings → Advanced). Right-click your server and channels and
   choose **Copy ID**.
4. Set `discord.token`, `discord.guild-id`, and `discord.channels.chat-id` in
   `plugins/Hexalon/config.yml`.
5. Start the server, or run `/hexalon reload` if it is already running. Use `/hexalon status` to check
   whether the bot connected.

See the [configuration guide](configuration.md) for the available options and formatting.
