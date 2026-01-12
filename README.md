# EvidencePlus

Minecraft 1.20.1 (Spigot/Paper API) plugin for collecting short evidence logs and sending reports to a Discord webhook.

## Features
- `/report <player> <reason...>` sends a Discord embed with recent logs and location.
- Ring buffer per player (chat, blocks, inventory, commands).
- Optional JSONL log storage with retention/limits.
- Cooldowns, merge window, and basic filters (self-report/offline).
- Admin lookup and reload commands.

## Setup
1. Build: `./gradlew build`
2. Drop the jar into your server `plugins` folder.
3. Start the server once to generate `config.yml`.
4. Set `webhook.url` and adjust settings as needed.

## Commands
- `/report <player> <reason...>`: Send a report with evidence logs.
- `/evidence lookup <player>`: Show recent logs in chat.
- `/evidence reload`: Reload config.

## Permissions
- `evidenceplus.report`
- `evidenceplus.report.bypasscooldown`
- `evidenceplus.admin.reload`
- `evidenceplus.admin.lookup`

## Config (excerpt)
```yml
serverName: "MyServer"
webhook:
  url: "https://discord.com/api/webhooks/..."
report:
  cooldownSeconds: 60
  mergeWindowSeconds: 120
logs:
  windowSeconds: 180
  maxEntriesPerType: 60
```

## FAQ
**Q: Reports are not sent.**  
A: Check `webhook.url` and server console logs for HTTP errors.

**Q: Logs feel too long.**  
A: Reduce `logs.windowSeconds` or the `limits` section.
