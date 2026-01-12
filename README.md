# EvidencePlus

EvidencePlus is a Paper 1.20.1+ plugin that lets players report others in-game and sends a compact evidence bundle to a Discord webhook. It captures short recent logs (chat, blocks, inventory, commands) and supports cooldowns, merge windows, and optional JSONL storage. LuckPerms is not required.

## Usage
Example:
```
/report Steve griefing my base
```

Commands:
- `/report <player> <reason...>`: Submit a report.
- `/evidence lookup <player>`: Show recent logs in chat.
- `/evidence reload`: Reload config.

## Discord payload (sent fields)
- Reporter name + UUID
- Target name + UUID
- Reason (merged if multiple within the merge window)
- Location (world + XYZ)
- Time (server timezone)
- Server name
- Quick actions (tp snippet)
- Recent logs (chat/blocks/inventory/commands depending on config)

## Permissions
- `evidenceplus.report` (default: true)
- `evidenceplus.report.bypasscooldown` (default: op)
- `evidenceplus.admin.reload` (default: op)
- `evidenceplus.admin.lookup` (default: op)

## Config highlights
```yml
serverName: "MyServer"
webhook:
  url: "https://discord.com/api/webhooks/..."
  username: "EvidencePlus"
  avatarUrl: ""
report:
  cooldownSeconds: 60
  mergeWindowSeconds: 120
  allowOfflineTarget: false
  allowSelfReport: false
  maxReasonLength: 200
logs:
  windowSeconds: 180
  maxEntriesPerType: 60
  includeReporterLogs: false
  capture:
    chat: true
    blocks: true
    inventory: false
    commands: false
limits:
  maxEmbedDescriptionChars: 3500
  maxFieldValueChars: 900
storage:
  mode: "memory"
  jsonlDir: "reports"
  retentionDays: 7
  maxFiles: 200
```

## Notes
- Designed for Paper 1.20.1+ (Bukkit API compatible).
- Webhook URL is optional; if unset, reports are accepted but not sent to Discord.
