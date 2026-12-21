# Configuration

Hexalon's settings are in [`config.yml`](../src/main/resources/config.yml). That file documents every
option. Run `/hexalon reload` after editing it; only a changed bot token causes a reconnect.

## Common options

| Option | Description |
| --- | --- |
| `discord.channels.<name>-id` | Named Discord channels. `chat-id` is used by the chat bridge; `console-id` is optional for console mirroring and commands. Other plugins can use additional named channels through the API. |
| `discord.adminRoleIds` | Discord role IDs allowed to use admin slash commands such as `/console`. |
| `discord.format` | How Discord messages appear in Minecraft. Supports `<role>`, `<author>`, and `<message>`. |
| `discord.chat-role-ignore-list` | Role names or IDs omitted from Discord chat messages shown in Minecraft. |
| `discord.chat-filter.ignored-user-ids` | Discord user IDs whose chat is not relayed into Minecraft. |
| `discord.chat-filter.ignored-role-ids` | Discord role IDs whose members' chat is not relayed into Minecraft. |
| `discord.reply-context.*` | Whether Discord replies show the referenced author's message above the relayed chat, and its MiniMessage format. |
| `discord.console.enabled` | Whether commands can be run from Discord. |
| `discord.console.disallowed-commands` | Commands that are refused when console access is enabled. |
| `link.enabled`, `link.code-minutes` | Whether account linking is enabled and how long a link code stays valid. |
| `chat.channel` | Named Discord channel used for Minecraft chat sent to Discord, and for inbound chat when no inbound channels are configured. |
| `chat.inbound-channels` | Additional named Discord channels relayed into Minecraft. Empty uses `chat.channel`. |
| `chat.use-display-name` | Whether to use a player's full display name or account name. |
| `chat.escape-markdown` | Whether player text is escaped so it cannot format Discord messages. |
| `chat.format` | Message format used when webhooks are disabled or unavailable. Supports `{player}`, `{username}`, `{displayname}`, and `{message}`. |
| `game-events.*` | Enable or disable each announcement and customize its channel and format. Each event's optional `channel` overrides the shared `game-events.channel`. |
| `server.address`, `server.ip-responder` | Address sent in the server IP response and whether that response is enabled. |
| `updater.enabled`, `updater.jar-url` | Whether to check for release updates and the preferred download URL. |

Text displayed in Minecraft uses [MiniMessage](https://docs.advntr.dev/minimessage/format.html). Text sent
to Discord uses Discord Markdown. Each format's supported placeholders are documented beside the option in
`config.yml`.

## Chat routing and filters

Minecraft chat continues to go to `chat.channel`. Discord messages can be accepted from that same channel
and any additional named channels listed in `chat.inbound-channels`:

```yaml
chat:
  channel: chat
  inbound-channels:
    - staff-chat

game-events:
  channel: events
  death:
    channel: moderation
```

Each channel name must have a corresponding ID under `discord.channels` (for example, `staff-chat-id` and
`moderation-id`). If `chat.inbound-channels` is empty, the bridge listens only to `chat.channel`, preserving
the default behavior. Per-event channel values are optional and fall back to `game-events.channel`.

To keep selected users or roles out of Minecraft chat, list their Discord IDs under
`discord.chat-filter.ignored-user-ids` or `discord.chat-filter.ignored-role-ids`. Bot and webhook messages
continue to be ignored to prevent loops. Messages that are replies in Discord show the referenced author's
message above the relayed line when `discord.reply-context.enabled` is true. The format supports
`{author}` and `{message}`; the message placeholder preserves clickable URLs.

## Webhook chat

By default, chat is sent by the bot (for example, `**Steve** » hello`). Webhook chat makes each message appear
under the player's name, with their skin head as the avatar:

```yaml
chat:
  use-display-name: false
  webhook:
    enabled: true
    url: ""
    username-format: "{name}"
    avatar-url: "https://mc-heads.net/avatar/{uuid}/128"
```

- With `url` blank, the bot needs **Manage Webhooks** in the chat channel and creates a webhook named by
  `chat.webhook.name`. To avoid granting that permission, create a webhook yourself in Channel settings →
  Integrations → Webhooks, then paste its URL into `url`.
- If the webhook is unavailable, the message falls back to a normal bot message using `chat.format`.
- Mentions are suppressed so players cannot ping `@everyone` through the bridge.
- Webhook names rejected by Discord (for example, names containing "discord" or "clyde") are adjusted
  automatically.

`username-format` supports `{name}`, `{username}`, and `{displayname}`. The avatar URL supports `{uuid}` and
`{name}`. `chat.use-display-name` controls whether `{name}` uses the full display name or account name.

## Updates

The updater offers tagged releases only. A downloaded jar is staged in `plugins/update/` for the next restart
only after its Ed25519 signature verifies and its version matches the advertised release. Until a signing
key is configured for releases, updates are announced but not downloaded. Set `updater.enabled: false` to
disable update checks.
